#!/usr/bin/env bash
set -euo pipefail

MODE="${1:-debug}"
case "$MODE" in
  debug) TASK=":app:assembleDebug" ;;
  release) TASK=":app:assembleRelease" ;;
  compile) TASK=":app:compileReleaseKotlin" ;;
  *) echo "用法: $0 [debug|release|compile]" >&2; exit 2 ;;
esac

cd "$(dirname "$0")"
export ANDROID_HOME=/root/android-sdk
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-arm64
export PATH="$JAVA_HOME/bin:$PATH"

LOCK_FILE=/tmp/dsh-lite-build.lock
exec 9>"$LOCK_FILE"
if ! flock -w 900 9; then
  echo "等待构建锁超时（另一个构建仍在运行）" >&2
  exit 1
fi

# 不打断正在进行的其他 Gradle 构建
if pgrep -f 'org.gradle.launcher.GradleMain|GradleWrapperMain' >/dev/null 2>&1; then
  echo "检测到另一处 Gradle 构建正在运行，请等它结束再试" >&2
  exit 1
fi

# 清掉上一次留下的空闲 daemon，不与新构建抢内存
pkill -f 'org.gradle.launcher.daemon.bootstrap.GradleDaemon' >/dev/null 2>&1 || true
pkill -f 'KotlinCompileDaemon' >/dev/null 2>&1 || true
sleep 1

cleanup() {
  # 本次构建结束后清理可能残留的 Gradle/Kotlin daemon；不杀其他 Java 服务
  if ! pgrep -f 'org.gradle.launcher.GradleMain|GradleWrapperMain' >/dev/null 2>&1; then
    pkill -f 'org.gradle.launcher.daemon.bootstrap.GradleDaemon' >/dev/null 2>&1 || true
    pkill -f 'KotlinCompileDaemon' >/dev/null 2>&1 || true
  fi
}
trap cleanup EXIT INT TERM

echo "== 构建前内存 =="
free -m | awk 'NR==1 || NR==2'

RC=0
timeout --signal=TERM 1200 /root/gradle-8.9/bin/gradle "$TASK" \
  --offline --no-daemon --max-workers=1 \
  --build-cache \
  -Pkotlin.compiler.execution.strategy=in-process \
  -Dorg.gradle.jvmargs="-Xmx640m -XX:+UseSerialGC -XX:MaxMetaspaceSize=384m" || RC=$?

echo "== 构建后内存 =="
free -m | awk 'NR==1 || NR==2'

if [ "$RC" -eq 0 ]; then
  case "$MODE" in
    debug) echo "APK: $(pwd)/app/build/outputs/apk/debug/app-debug.apk" ;;
    release) echo "APK: $(pwd)/app/build/outputs/apk/release/app-release.apk" ;;
    compile) echo "编译通过" ;;
  esac
fi
exit "$RC"
