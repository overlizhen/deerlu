package com.deerlu.app.data.api

import android.content.Context
import com.deerlu.app.PersistentStorage
import com.deerlu.app.StorageKeys
import com.deerlu.app.data.model.Account
import com.deerlu.app.data.model.AccountEntry
import kotlinx.serialization.json.Json

/** 后台任务（定时任务等）使用的独立网络会话；与界面长连接隔离，避免拿到已关闭的空闲连接。 */
class BackgroundAccountSession {
    private val pool = okhttp3.ConnectionPool()
    private val client = createAndroidHttpClient(allowConnectionRetry = false, pool = pool)
    val api = IlifeApi(client)

    fun close() {
        client.close()
        pool.evictAll()
    }

    companion object {
        private val json = Json { ignoreUnknownKeys = true }

        /** 已登录且持有 token 的账号。 */
        fun accounts(context: Context): List<Account> = entries(context).map { it.account }.filter { it.hasAnyToken }

        /** 已登录账号条目（含缓存资料，后台通知展示昵称需要 info）。 */
        fun accountEntries(context: Context): List<AccountEntry> = entries(context).filter { it.account.hasAnyToken }

        private fun entries(context: Context): List<AccountEntry> {
            val text = PersistentStorage(context).getString(StorageKeys.ACCOUNT_LIST).orEmpty()
            return runCatching { json.decodeFromString<List<AccountEntry>>(text) }.getOrDefault(emptyList())
        }
    }
}
