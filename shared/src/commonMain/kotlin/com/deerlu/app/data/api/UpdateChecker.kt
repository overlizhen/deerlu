package com.deerlu.app.data.api

import com.deerlu.app.getAppVersion
import io.ktor.client.request.get
import io.ktor.client.request.headers
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * GitHub Release 更新检查。
 *
 * 走公开仓库 releases/latest（无需 token），读取最新 tag 与 HTML 页面地址，
 * 与本机 getAppVersion() 的版本号做逐段数值比较，判断是否有更新。
 */
object UpdateChecker {
    private const val REPO = "overlizhen/deerlu"

    data class Result(
        val latestTag: String,
        val latestVersion: String,
        val releaseUrl: String,
        val hasUpdate: Boolean,
    )

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    private val apiUrl: String = "https://api.github.com/repos/" + REPO + "/releases/latest"

    /**
     * 查询最新 Release 并与当前版本比较。
     * 网络/解析失败时返回 null，由调用方提示「检查失败」。
     */
    suspend fun check(): Result? =
        runCatching {
            val client = createHttpClient()
            try {
                val text =
                    client.get(apiUrl) {
                        headers.append("Accept", "application/vnd.github+json")
                    }.bodyAsText()
                val obj = json.parseToJsonElement(text).jsonObject
                val tag = obj["tag_name"]?.jsonPrimitive?.content ?: return@runCatching null
                val url = obj["html_url"]?.jsonPrimitive?.content ?: ""
                val latest = tag.removePrefix("v").removePrefix("V")
                val current = getAppVersion()
                Result(
                    latestTag = tag,
                    latestVersion = latest,
                    releaseUrl = url,
                    hasUpdate = isNewer(latest, current),
                )
            } finally {
                client.close()
            }
        }.getOrNull()

    /** 逐段数值比较：a 是否比 b 新。忽略前缀 v 与非数字段。 */
    private fun isNewer(a: String, b: String): Boolean {
        val pa = a.split('.', '-', '+')
        val pb = b.split('.', '-', '+')
        val n = maxOf(pa.size, pb.size)
        for (i in 0 until n) {
            val x = pa.getOrNull(i)?.toIntOrNull() ?: 0
            val y = pb.getOrNull(i)?.toIntOrNull() ?: 0
            if (x != y) return x > y
        }
        return false
    }
}
