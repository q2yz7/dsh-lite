package com.dshlite

import java.net.Inet4Address
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.URLDecoder
import kotlin.concurrent.thread

/**
 * 局域网一次性配对：手表起 HTTP 服务，手机浏览器打开 IP:端口 + 6 位码，
 * 提交 API Key 后立刻关闭。只监听 60 秒，不做常驻。
 */
object Pairing {
    @Volatile var running = false
        private set
    @Volatile var code: String = ""
        private set
    @Volatile var port: Int = 8765
        private set
    private var server: ServerSocket? = null
    private var attempts = 0

    fun localIp(): String = runCatching {
        NetworkInterface.getNetworkInterfaces().toList()
            .flatMap { it.inetAddresses.toList() }
            .firstOrNull { !it.isLoopbackAddress && it is Inet4Address }
            ?.hostAddress
    }.getOrNull() ?: "127.0.0.1"

    fun start(onKey: (String) -> Unit, onStatus: (String) -> Unit): Boolean {
        if (running) return true
        return runCatching {
            code = (100000 + (Math.random() * 900000).toInt()).toString()
            attempts = 0
            val ss = ServerSocket(port)
            server = ss
            running = true
            onStatus("配对准：http://" + localIp() + ":" + port + "  码 " + code)
            thread(isDaemon = true) {
                val deadline = System.currentTimeMillis() + 60_000
                try {
                    while (System.currentTimeMillis() < deadline && running) {
                        ss.soTimeout = 1000
                        val sock = runCatching { ss.accept() }.getOrNull() ?: continue
                        handle(sock, onKey, onStatus)
                    }
                } finally {
                    stop()
                }
            }
            true
        }.getOrElse {
            onStatus("启动失败：" + (it.message ?: "端口被占用"))
            false
        }
    }

    private fun handle(sock: java.net.Socket, onKey: (String) -> Unit, onStatus: (String) -> Unit) {
        runCatching {
            sock.use { s ->
                val reader = s.getInputStream().bufferedReader()
                val first = reader.readLine().orEmpty()
                val query = first.substringAfter('?', "").substringBefore(' ')
                val params = query.split('&').filter { it.contains('=') }.associate {
                    val (k, v) = it.split('=', limit = 2)
                    k to runCatching { URLDecoder.decode(v, "UTF-8") }.getOrDefault("")
                }
                val out = s.getOutputStream()
                val ok = params["code"] == code && !params["key"].isNullOrBlank()
                if (!ok && params["code"] != null) {
                    attempts++
                    if (attempts >= 5) {
                        onStatus("配对码错 5 次，已停止")
                        running = false
                    }
                }
                val body = if (ok) {
                    onKey(params["key"]!!)
                    onStatus("已收到 Key，配对结束")
                    "OK · 已保存到手表"
                } else if (params["code"] != null) {
                    "配对码不对或 Key 为空"
                } else {
                    "这是 DSH Lite 配对页，请在手机上打开带 ?code=配对码&key=你的Key 的地址"
                }
                running = false
                out.write(("HTTP/1.1 200 OK\r\nContent-Type: text/plain; charset=utf-8\r\nContent-Length: " +
                    body.toByteArray().size + "\r\nConnection: close\r\n\r\n" + body).toByteArray())
                out.flush()
            }
        }
    }

    fun stop() {
        running = false
        runCatching { server?.close() }
        server = null
    }
}
