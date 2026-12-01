package com.deerlu.app

actual object WasherCountdown {
    actual fun start(machineName: String, functionName: String, remainSeconds: Long, totalSeconds: Long, goodsId: Int) {
        WasherCountdownController.start(machineName, functionName, remainSeconds, totalSeconds, goodsId)
    }

    actual fun stop() {
        WasherCountdownController.stop()
    }
}
