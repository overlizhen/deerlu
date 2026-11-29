package com.deerlu.app.data.api

import com.deerlu.app.isIOS

// ApplicationType
const val APP_TYPE_DEVICE = "1,1" // 普通请求的固定值

/**
 * 签名盐只从构建期密钥注入，仓库内不留明文。
 *
 * 待签名原文 = adId + 时间桶 + token 后 8 位 + uid 后 8 位 + 盐，取 md5；
 * 时间桶 = 30 * (nowMs / 30000)，即 30 秒粒度。
 *
 * ★ 盐已确认（2026-11-05 实测，签到 +5 分真实到账）：
 *   本地 secrets.properties 的 SIGN_SALT 填入你自己获取的盐值即可。
 *
 * ★ 版本号必须与 ApplicationType 严格配对，否则即使盐正确也会判验签失败：
 *   ApplicationType "1,1"（App）      → VersionCode "3.1.9"
 */
object ApiConfig {
    var baseUrl: String = ""
    var signSalt: String = ""
    var cid: String = ""

    // 调试开关：开启后 HttpClient 会把请求/响应全文打到 logcat（tag ILIFE798-API），仅 debug 包使用
    var debugLogging: Boolean = false
    const val VERSION_CODE: String = "3.1.9"

    val USER_AGENT: String = "${if (isIOS) "iOS" else "Android"}_ilife798_$VERSION_CODE"

    // 网络超时：连接 10s，单次请求 30s，读空闲 30s。
    // 服务端接口均为轻量 JSON，30s 足够；弱网下比引擎默认值更早失败，配合 withNetworkRetry 重试。
    const val CONNECT_TIMEOUT_MS: Long = 10_000
    const val REQUEST_TIMEOUT_MS: Long = 30_000
    const val SOCKET_TIMEOUT_MS: Long = 30_000

    fun init(
        gateway: String,
        salt: String,
        clientId: String,
    ) {
        baseUrl = gateway
        signSalt = salt
        cid = clientId
    }

    // 盐只来自构建期注入；缺失时为空白，签名不可用（不再静默回落到内置值）
    val salt: String
        get() = signSalt
}
