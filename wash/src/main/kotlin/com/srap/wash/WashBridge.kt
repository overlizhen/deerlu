package com.srap.wash

import android.content.Context
import android.content.Intent
import com.srap.wash.logic.model.LatestUsedResponse
import com.srap.wash.logic.state.LoadingState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * 宿主（慧生活798）与洗衣机模块（胖乖生活）之间的桥。
 * 宿主通过这里拿洗衣机登录态、常用洗衣机列表、扫码得到的商品 id，
 * 从而在首页与同一个扫码入口里融合展示/路由两类设备。
 */
object WashBridge {

    /** 首页展示用的洗衣机摘要。 */
    data class WashMachine(
        val goodsId: Int,
        val name: String,
        val orgId: Int,
        val orgName: String,
        /** 10 = 空闲 */
        val workStatus: Int,
    ) {
        val isIdle: Boolean get() = workStatus == 10
        val statusText: String get() = if (isIdle) "空闲" else "使用中"
    }

    /** 宿主进程启动时调用一次，注入全局 Context，供 StorageUtil / 网络层使用。 */
    fun init(context: Context) {
        AppGlobal.init(context)
    }

    /** 是否已登录胖乖生活（有 token）。 */
    fun isLoggedIn(): Boolean =
        runCatching { com.srap.wash.utils.StorageUtil.Token.isNotEmpty() }.getOrDefault(false)

    /** 常用洗衣机列表（最新使用）。未登录/异常返回空。
     *  注意：需在主线程之外的协程里调用（内部是阻塞式 retrofit 回调转 flow）。 */
    suspend fun latestUsedMachines(categoryCode: String = ""): List<WashMachine> =
        runCatching {
            myApplication.networkRepo
                .getLatestUsed(categoryCode)
                .first() { it is LoadingState.Success || it is LoadingState.Error }
                .let { st ->
                    if (st is LoadingState.Success) {
                        (st.response ?: emptyList()).map {
                            WashMachine(
                                goodsId = it.goodsId,
                                name = it.goodsName,
                                orgId = it.orgId,
                                orgName = it.orgName,
                                workStatus = it.workStatus,
                            )
                        }
                    } else {
                        emptyList()
                    }
                }
        }.getOrDefault(emptyList())

    /** 原始 flow 版本（兼容旧调用）。 */
    fun latestUsed(categoryCode: String = ""): Flow<Result<List<LatestUsedResponse.Data>>> =
        myApplication.networkRepo.getLatestUsed(categoryCode).map { st ->
            when (st) {
                is LoadingState.Success -> Result.success(st.response ?: emptyList())
                is LoadingState.Error -> Result.failure(RuntimeException(st.errMsg))
            }
        }

    /** 用洗衣机二维码里的 NQT 同步换取商品 goodsId，返回 Result<goodsId>。 */
    suspend fun resolveGoodsId(nqt: String): Result<String> =
        runCatching {
            val st = myApplication.networkRepo
                .goodsScan(nqt = nqt)
                .first() { it is LoadingState.Success || it is LoadingState.Error }
            when (st) {
                is LoadingState.Success -> {
                    val id = st.response?.id
                    require(!id.isNullOrEmpty()) { "二维码无效" }
                    id
                }
                is LoadingState.Error -> throw RuntimeException(st.errMsg)
                else -> throw RuntimeException("未知错误")
            }
        }

    /** 旧回调式（保留）。 */
    fun goodsScan(nqt: String, onResult: (goodsId: String) -> Unit, onError: (String) -> Unit) {
        CoroutineScope(Dispatchers.Main).launch {
            resolveGoodsId(nqt)
                .onSuccess(onResult)
                .onFailure { onError(it.message ?: "异常") }
        }
    }

    /**
     * 统计洗衣机消费：按 `yyyy-MM-dd` 汇总每日已支付/已完成订单的实付金额。
     * orderStatus: 2=已支付、3=已完成 计入；0=待支付、1=超时 不计。
     * 未登录/异常返回空 map。
     */
    suspend fun spendingByDay(): Map<String, Double> =
        runCatching {
            val dayFmt = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
            val parseFmt = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
            val out = HashMap<String, Double>()
            var page = 0
            val pageSize = 40
            while (page < 20) {
                val st = myApplication.networkRepo
                    .getOrderList(page, pageSize)
                    .first() { it is LoadingState.Success || it is LoadingState.Error }
                if (st !is LoadingState.Success) break
                val items = st.response?.items ?: break
                if (items.isEmpty()) break
                for (order in items) {
                    if (order.orderStatus != 2 && order.orderStatus != 3) continue
                    val amount = order.payPrice.toDoubleOrNull() ?: continue
                    if (amount <= 0.0) continue
                    val day = runCatching { dayFmt.format(parseFmt.parse(order.createTime)!!) }
                        .getOrElse { order.createTime.take(10) }
                    out[day] = (out[day] ?: 0.0) + amount
                }
                val total = st.response?.total ?: 0
                if ((page + 1) * pageSize >= total) break
                page++
            }
            out
        }.getOrDefault(emptyMap())

    /** 分页拉取订单列表（宿主胖乖账单用）。返回 (items, total)。 */
    suspend fun orders(page: Int, pageSize: Int = 40): Pair<List<com.srap.wash.logic.model.OrderListResponse.Item>, Int> =
        runCatching {
            myApplication.networkRepo.getOrderList(page, pageSize)
                .first { it is LoadingState.Success || it is LoadingState.Error }
                .let { st ->
                    if (st is LoadingState.Success) {
                        (st.response?.items ?: emptyList()) to (st.response?.total ?: 0)
                    } else {
                        emptyList<com.srap.wash.logic.model.OrderListResponse.Item>() to 0
                    }
                }
        }.getOrDefault(emptyList<com.srap.wash.logic.model.OrderListResponse.Item>() to 0)

    /** 单笔订单详情。 */
    suspend fun orderDetail(orderId: String): com.srap.wash.logic.model.OrderDetailResponse.Data? =
        runCatching {
            myApplication.networkRepo.getOrderDetail(orderId)
                .first { it is LoadingState.Success || it is LoadingState.Error }
                .let { st ->
                    if (st is LoadingState.Success) st.response else null
                }
        }.getOrNull()

    // ---- 打开 wash 内部界面的 Intent 工厂 ----

    /** 打开洗衣机商品详情（会带出原生支付流程）。 */
    fun goodsDetailIntent(context: Context, goodsId: Int): Intent =
        Intent(context, GoodsDetailActivity::class.java)
            .putExtra(GoodsDetailActivity.EXTRA_GOODS_ID, goodsId)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)


    /** 账户信息摘要（宿主「管理胖乖生活账户」使用）。未登录/异常返回 null。 */
    data class WashAccount(
        val phone: String,
        val balance: String,
        val userName: String?,
        val hasVip: Boolean,
        val userId: String,
        val avatar: String = "",
    )

    /** 预取商品详情写入缓存（点击洗衣机时调用，让详情页秒开）。 */
    suspend fun prefetchGoodsDetail(goodsId: Int) {
        runCatching {
            myApplication.networkRepo.getGoodsDetails(goodsId)
                .first { it is LoadingState.Success || it is LoadingState.Error }
                .let { st ->
                    if (st is LoadingState.Success) {
                        st.response?.let { com.srap.wash.logic.GoodsDetailCache.put(goodsId, it) }
                    }
                }
        }
    }

    /** 拉取当前登录账户信息；未登录或异常返回 null。需在协程/IO 中调用。 */
    suspend fun accountInfo(): WashAccount? =
        runCatching {
            myApplication.networkRepo
                .getUserInfo()
                .first() { it is LoadingState.Success || it is LoadingState.Error }
                .let { st ->
                    if (st is LoadingState.Success) {
                        st.response?.let { d ->
                            WashAccount(
                                phone = d.phone,
                                balance = d.balance,
                                userName = (d.userName as? String)?.takeIf { it.isNotBlank() },
                                hasVip = d.hasVip,
                                userId = d.id,
                                avatar = (d.headImageId as? String)?.takeIf { it.isNotBlank() } ?: "",
                            )
                        }
                    } else {
                        null
                    }
                }
        }.getOrNull()

    /** 退出胖乖生活登录（清除本地 Token）。 */
    fun logout() {
        runCatching { com.srap.wash.utils.StorageUtil.Token = "" }
    }

    /**
     * 校验本地 Token 在服务端是否仍有效。
     * true=有效；false=服务端明确未登录/失效（NOT_LOGIN，应清除本地登录态）；null=网络失败等不确定情况（保持不动）。
     */
    suspend fun verifyLogin(): Boolean? =
        runCatching {
            val resp = myApplication.networkRepo.isLoginStatus()
            when (resp.code) {
                com.srap.wash.logic.state.Code.SUCCESS -> true
                com.srap.wash.logic.state.Code.NOT_LOGIN -> false
                else -> null
            }
        }.getOrNull()

    /** 发送短信验证码。成功返回 Result.success(Unit)，失败携带错误信息。 */
    suspend fun sendSmsCode(phone: String): Result<Unit> =
        runCatching {
            myApplication.networkRepo
                .sendSmsCode(phone)
                .first() { true }
                .getOrThrow()
                .let { resp ->
                    if (resp.code == com.srap.wash.logic.state.Code.SUCCESS) {
                        Unit
                    } else {
                        throw RuntimeException(resp.msg.ifBlank { "验证码发送失败" })
                    }
                }
        }

    /** 手机号 + 验证码登录，成功返回 token 并写入本地登录态。 */
    suspend fun userReg(phone: String, verify: String): Result<String> =
        runCatching {
            myApplication.networkRepo
                .userReg(phone = phone, verify = verify)
                .first() { it is LoadingState.Success || it is LoadingState.Error }
                .let { st ->
                    when (st) {
                        is LoadingState.Success -> {
                            val token = st.response?.token
                            require(!token.isNullOrEmpty()) { "登录数据异常" }
                            com.srap.wash.utils.StorageUtil.Token = token
                            token
                        }
                        is LoadingState.Error -> throw RuntimeException(st.errMsg)
                        else -> throw RuntimeException("未知错误")
                    }
                }
        }

    /** 打开胖乖生活整套界面（登录 / 订单等工作流）。 */
    fun washMainIntent(context: Context): Intent =
        Intent().apply {
            setClassName(context, "com.srap.wash.MainActivity")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
}