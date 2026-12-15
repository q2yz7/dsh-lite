#!/usr/bin/env bash
# 本机界面自验（不需要手表、不需要 ADB、默认不产生截图）
# 用法：./check-ui.sh            只跑界面检查并打印报告
#      ./check-ui.sh --release  顺带确认 release 包还能正常出
set -u
cd "$(dirname "$0")"

export ANDROID_HOME=${ANDROID_HOME:-/root/android-sdk}
export JAVA_HOME=${JAVA_HOME:-/usr/lib/jvm/java-17-openjdk-arm64}
export PATH="$JAVA_HOME/bin:$PATH"
GRADLE=${GRADLE:-/root/gradle-8.9/bin/gradle}
LOG=${LOG:-/tmp/watch-ui-build.log}

TASKS=":app:testDebugUnitTest"
if [ "${1:-}" = "--release" ]; then
  TASKS="$TASKS :app:assembleRelease"
  shift
fi

# 清掉上一轮残留的守护进程，避免 journal 锁互相等待
pkill -f 'GradleDaemo[n]' 2>/dev/null || true
sleep 2
rm -f app/build/reports/watch-ui/report.txt
# 删掉测试结果目录，否则 Gradle 判定 testDebugUnitTest 为 UP-TO-DATE，不重跑、不生成报告
rm -rf app/build/test-results/testDebugUnitTest

"$GRADLE" $TASKS --no-daemon --max-workers=1 -Dorg.gradle.jvmargs="-Xmx850m" "$@" >"$LOG" 2>&1
rc=$?

if [ -f app/build/reports/watch-ui/report.txt ]; then
  cat app/build/reports/watch-ui/report.txt
else
  echo "!! 没生成报告，构建输出末尾："
  tail -30 "$LOG"
fi
exit $rc
