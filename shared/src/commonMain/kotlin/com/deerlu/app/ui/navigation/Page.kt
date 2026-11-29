package com.deerlu.app.ui.navigation

import kotlinx.serialization.Serializable
import top.yukonga.miuix.kmp.nav.core.NavKey

@Serializable
sealed class Page : NavKey {
    @Serializable data object Home : Page()

    @Serializable data class Login(
        val isAlipay: Boolean = false,
        val switchAccount: Boolean = false,
        /** 从链接进入时预填的手机号（`ilife798://accounts/add/phone/{phone}`）。 */
        val prefillPhone: String? = null,
    ) : Page()

    /** 登录方式选择页，从账号管理页的「登录其它账号」进入。 */
    @Serializable data object LoginMethod : Page()

    /** 胖乖生活登录页（独立全屏页面，样式与慧生活登录页一致）。 */
    @Serializable data object WashLogin : Page()

    /** 账户凭证登录页，直接填写设备控制与积分任务的登录信息。 */
    @Serializable data class TokenLogin(
        val initialAppToken: String = "",
        val initialToken: String = "",
    ) : Page()

    /** 我的卡包：云卡绑定、挂失与激活。 */
    @Serializable data object CardBag : Page()

    /** 扫码绑定云卡，结果交给 [com.deerlu.app.data.viewmodel.CardController.bindCardFromRaw]。 */
    @Serializable data object CardScan : Page()

    @Serializable data object Score : Page()

    @Serializable data object Account : Page()

    @Serializable data object Bill : Page()

    /** 首页「今日花费」进入的二级账单页（综合/洗衣/热水）。 */
    @Serializable data object BillCombined : Page()

    @Serializable data class BillDetail(
        val billId: String,
    ) : Page()

    @Serializable data class DeviceAdd(
        val prefillId: String? = null,
    ) : Page()

    @Serializable data object DeviceScan : Page()

    @Serializable data class DeviceDetail(
        val deviceId: String,
    ) : Page()

    /** 洗衣机（胖乖生活）商品详情页，内嵌于主应用导航栈（不再起独立 Activity）。 */
    @Serializable data class WashGoods(
        val goodsId: Int,
    ) : Page()

    /** 胖乖生活账号管理页（管胖乖账号、登录其他胖乖账号、显示用户 ID）。 */
    @Serializable data object WashAccount : Page()

    /** 胖乖生活订单列表页（我的-胖乖生活-账单 直接进入）。 */
    @Serializable data object WashOrder : Page()

    /** 胖乖生活订单详情页。 */
    @Serializable data class WashOrderDetail(val orderId: String) : Page()

    @Serializable data object License : Page()
}
