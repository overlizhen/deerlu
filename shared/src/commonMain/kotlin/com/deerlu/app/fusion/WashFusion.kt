package com.deerlu.app.fusion

/**
 * 洗衣机模块（胖乖生活）在宿主中的统一接入层。
 * commonMain 只声明能力，androidMain 里经 WashBridge 实现（:wash 依赖只在 Android 侧）。
 */
data class WashMachine(
    val goodsId: Int,
    val name: String,
    val orgId: Int,
    val orgName: String,
    val workStatus: Int,
) {
    val isIdle: Boolean get() = workStatus == 10
    val statusText: String get() = if (isIdle) "空闲" else "使用中"
}

/** 胖乖生活账户摘要，供宿主「管理账户」界面使用。 */
data class WashAccount(
    val phone: String,
    val balance: String,
    val userName: String?,
    val hasVip: Boolean,
    val userId: String,
    val avatar: String = "",
)

/** 正在运行的洗衣机（本人订单，orderStatus==2）：用于常驻通知倒计时。 */
data class ActiveWasher(
    val orderNo: String,
    val machineName: String,
    val functionName: String,
    /** 剩余秒数（<=0 表示已结束/无法计算）。 */
    val remainSeconds: Long,
    /** 总时长秒数（进度条用）。 */
    val totalSeconds: Long,
)

/** 胖乖订单摘要（宿主「胖乖账单」页展示用）。 */
data class WashOrder(
    val id: String,
    val orderNo: String,
    val orderStatus: Int,
    val createTime: String,
    val payPrice: String,
    val markPrice: String,
    val machineName: String,
    val machineFunctionName: String,
    val shopName: String = "",
    val completeTime: String? = null,
    val finishTime: String? = null,
    val lineItemSummary: String = "",
)

expect object WashFusion {
    /** 进程启动时初始化洗衣机模块（注入 Context）。 */
    fun init()

    /** 是否已登录胖乖生活。 */
    fun isLoggedIn(): Boolean

    /** 拉取常用洗衣机列表（suspend，内部切到 IO）。 */
    suspend fun latestUsedMachines(): List<WashMachine>

    /** 用洗衣机二维码 NQT 换取 goodsId；成功返回 goodsId 字符串。 */
    suspend fun resolveGoodsIdFromNqt(nqt: String): String?

    /** 打开洗衣机商品详情原生页（含支付）。 */
    fun openGoodsDetail(goodsId: Int)

    /** 预取商品详情（点击洗衣机前调用，详情页秒开）。 */
    fun prefetchGoodsDetail(goodsId: Int)

    /** 打开胖乖生活整套界面（登录/订单等）。 */
    fun openWashMain()

    /** 洗衣机消费统计：按 yyyy-MM-dd 汇总的每日实付金额（已支付/已完成）。未登录返回空。 */
    suspend fun washSpendingByDay(): Map<String, Double>

    /** 分页拉取胖乖订单列表。page 从 1 开始，pageSize 默认 40。返回 (订单列表, 总数)。 */
    suspend fun orders(page: Int, pageSize: Int = 40): Pair<List<WashOrder>, Int>

    /** 拉取单笔胖乖订单详情；失败返回 null。 */
    suspend fun orderDetail(orderId: String): WashOrder?

    /** 查询本人当前正在运行的洗衣机订单（orderStatus==2）。无则返回 null。 */
    suspend fun activeWasher(): ActiveWasher?

    /** 当前登录账户信息（手机号/余额等）。未登录或异常返回 null。 */
    suspend fun accountInfo(): WashAccount?

    /** 校验本地登录态在服务端是否仍有效：true=有效，false=明确失效，null=网络失败未知。 */
    suspend fun verifyLogin(): Boolean?

    /** 退出胖乖生活登录（清除本地登录态）。 */
    fun logout()

    /** 发送短信验证码（suspend，内部切 IO）。成功返回 null，失败返回错误信息。 */
    suspend fun sendSmsCode(phone: String): String?

    /** 手机号 + 验证码登录，成功返回 token（并已写入本地登录态），失败返回 null。 */
    suspend fun verifyLogin(phone: String, code: String): String?
}