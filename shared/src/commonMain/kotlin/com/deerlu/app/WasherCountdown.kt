package com.deerlu.app

/** 本人运行中洗衣机的常驻通知倒计时（平台特性，仅 Android 实现）。 */
expect object WasherCountdown {
    /** 启动/更新倒计时通知；remainSeconds<=0 等价于停止。 */
    fun start(machineName: String, functionName: String, remainSeconds: Long, totalSeconds: Long, goodsId: Int)

    /** 停止倒计时通知。 */
    fun stop()
}
