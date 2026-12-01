package com.deerlu.app.fusion

import com.deerlu.app.ApplicationContext
import com.srap.wash.WashBridge
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

actual object WashFusion {
    actual fun init() {
        runCatching { WashBridge.init(ApplicationContext.instance) }
    }

    actual fun isLoggedIn(): Boolean = runCatching { WashBridge.isLoggedIn() }.getOrDefault(false)

    actual suspend fun latestUsedMachines(): List<WashMachine> =
        withContext(Dispatchers.IO) {
            runCatching {
                WashBridge.latestUsedMachines().map {
                    WashMachine(it.goodsId, it.name, it.orgId, it.orgName, it.workStatus)
                }
            }.getOrDefault(emptyList())
        }

    actual suspend fun resolveGoodsIdFromNqt(nqt: String): String? =
        withContext(Dispatchers.IO) {
            runCatching { WashBridge.resolveGoodsId(nqt).getOrNull() }.getOrNull()
        }

    // 预取在后台线程跑，绝不阻塞主线程（否则点击会 ANR）
    private val prefetchScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    actual fun prefetchGoodsDetail(goodsId: Int) {
        prefetchScope.launch { runCatching { WashBridge.prefetchGoodsDetail(goodsId) } }
    }

    actual fun openGoodsDetail(goodsId: Int) {
        runCatching {
            val ctx = ApplicationContext.instance
            ctx.startActivity(WashBridge.goodsDetailIntent(ctx, goodsId))
        }
    }

    actual fun openWashMain() {
        runCatching {
            val ctx = ApplicationContext.instance
            ctx.startActivity(WashBridge.washMainIntent(ctx))
        }
    }

    actual suspend fun washSpendingByDay(): Map<String, Double> =
        withContext(Dispatchers.IO) {
            runCatching { WashBridge.spendingByDay() }.getOrDefault(emptyMap())
        }

    actual suspend fun orders(page: Int, pageSize: Int): Pair<List<WashOrder>, Int> =
        withContext(Dispatchers.IO) {
            runCatching {
                val (items, total) = WashBridge.orders(page, pageSize)
                items.map {
                    WashOrder(
                        id = it.id,
                        orderNo = it.orderNo,
                        orderStatus = it.orderStatus,
                        createTime = it.createTime,
                        payPrice = it.payPrice,
                        markPrice = it.markPrice,
                        machineName = it.machineName,
                        machineFunctionName = it.machineFunctionName,
                        shopName = it.shopName,
                    )
                } to total
            }.getOrDefault(emptyList<WashOrder>() to 0)
        }

    actual suspend fun orderDetail(orderId: String): WashOrder? =
        withContext(Dispatchers.IO) {
            runCatching {
                WashBridge.orderDetail(orderId)?.let {
                    WashOrder(
                        id = it.id,
                        orderNo = it.orderNo,
                        orderStatus = it.orderStatus,
                        createTime = it.createTime,
                        payPrice = it.payPrice,
                        markPrice = it.markPrice,
                        machineName = it.machineName,
                        machineFunctionName = it.machineFunctionName,
                        shopName = it.shopName,
                        completeTime = it.completeTime,
                        finishTime = it.finishTime,
                        lineItemSummary = it.lineItems.joinToString("、") { li -> li.skuName.orEmpty() },
                    )
                }
            }.getOrNull()
        }


    actual suspend fun activeWasher(): ActiveWasher? =
        withContext(Dispatchers.IO) {
            runCatching {
                if (!WashBridge.isLoggedIn()) return@runCatching null
                val (orders, _) = WashBridge.orders(1, 20)
                // 取第一笔「已支付、运行中」的订单
                val running = orders.firstOrNull { it.orderStatus == 2 } ?: return@runCatching null
                val detail = WashBridge.orderDetail(running.orderNo) ?: return@runCatching null
                val complete = detail.completeTime ?: return@runCatching null
                val fmt = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.CHINA)
                val completeMs = runCatching { fmt.parse(complete)?.time }.getOrNull() ?: return@runCatching null
                val createMs = runCatching { fmt.parse(detail.createTime)?.time }.getOrNull() ?: completeMs
                val remain = (completeMs - System.currentTimeMillis()) / 1000
                val total = ((completeMs - createMs) / 1000).coerceAtLeast(1)
                ActiveWasher(
                    orderNo = running.orderNo,
                    machineName = detail.machineName.ifEmpty { running.machineName },
                    functionName = detail.machineFunctionName.ifEmpty { running.machineFunctionName },
                    remainSeconds = remain,
                    totalSeconds = total,
                )
            }.getOrNull()
        }

    actual suspend fun accountInfo(): WashAccount? =
        withContext(Dispatchers.IO) {
            runCatching {
                WashBridge.accountInfo()?.let {
                    WashAccount(it.phone, it.balance, it.userName, it.hasVip, it.userId, it.avatar)
                }
            }.getOrNull()
        }

    actual suspend fun verifyLogin(): Boolean? =
        withContext(Dispatchers.IO) { runCatching { WashBridge.verifyLogin() }.getOrNull() }

    actual fun logout() {
        runCatching { WashBridge.logout() }
    }

    actual suspend fun sendSmsCode(phone: String): String? =
        withContext(Dispatchers.IO) {
            WashBridge.sendSmsCode(phone).exceptionOrNull()?.let { it.message ?: "发送失败" }
        }

    actual suspend fun verifyLogin(phone: String, code: String): String? =
        withContext(Dispatchers.IO) {
            WashBridge.userReg(phone = phone, verify = code).getOrNull()
        }
}