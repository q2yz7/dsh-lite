package com.dshlite

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * 云端构建：在用户自己的仓库里触发 .github/workflows/build.yml，
 * 然后读最近的 run 状态与 artifact 下载地址。
 */
object CloudBuild {
    private const val API = "https://api.github.com"

    private fun conn(path: String, token: String, method: String = "GET", body: String? = null): HttpURLConnection {
        val c = URL(API + path).openConnection() as HttpURLConnection
        c.requestMethod = method
        c.connectTimeout = 15000
        c.readTimeout = 20000
        c.setRequestProperty("Accept", "application/vnd.github+json")
        c.setRequestProperty("Authorization", "Bearer " + token)
        if (body != null) {
            c.doOutput = true
            c.setRequestProperty("Content-Type", "application/json")
            c.outputStream.use { it.write(body.toByteArray()) }
        }
        return c
    }

    private fun text(c: HttpURLConnection): String {
        val stream = if (c.responseCode in 200..299) c.inputStream else c.errorStream
        return stream?.bufferedReader()?.readText().orEmpty()
    }

    fun dispatch(owner: String, repo: String, token: String, ref: String = "main"): String {
        if (owner.isBlank() || repo.isBlank() || token.isBlank()) return "先填 owner / repo / token"
        return runCatching {
            val c = conn("/repos/$owner/$repo/actions/workflows/build.yml/dispatches", token, "POST",
                JSONObject().put("ref", ref).toString())
            val body = text(c)
            if (c.responseCode in 200..299) "已触发构建（HTTP " + c.responseCode + "）" else "触发失败 HTTP " + c.responseCode + "：" + body.take(160)
        }.getOrElse { "网络错误：" + (it.message ?: it.javaClass.simpleName) }
    }

    fun status(owner: String, repo: String, token: String): String {
        if (owner.isBlank() || repo.isBlank() || token.isBlank()) return "先填 owner / repo / token"
        return runCatching {
            val c = conn("/repos/$owner/$repo/actions/runs?per_page=1", token)
            val body = text(c)
            if (c.responseCode !in 200..299) return@runCatching "查询失败 HTTP " + c.responseCode + "：" + body.take(160)
            val run = JSONObject(body).optJSONArray("workflow_runs")?.optJSONObject(0)
                ?: return@runCatching "还没有构建记录"
            val status = run.optString("status")
            val conclusion = run.optString("conclusion")
            val id = run.optLong("id")
            if (status != "completed") return@runCatching "第 $id 次：$status…"
            if (conclusion != "success") return@runCatching "第 $id 次：失败（$conclusion）"
            val ac = conn("/repos/$owner/$repo/actions/runs/$id/artifacts", token)
            val ab = text(ac)
            val art = JSONObject(ab).optJSONArray("artifacts")?.optJSONObject(0)
            if (art == null) "第 $id 次：成功，但没产物" else "第 $id 次：成功，产物 " + art.optString("name") + "（" + art.optLong("size_in_bytes") / 1024 + " KB）"
        }.getOrElse { "网络错误：" + (it.message ?: it.javaClass.simpleName) }
    }
}
