package com.deerlu.app.ui.page.wash

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.deerlu.app.fusion.WashFusion
import com.srap.wash.ui.order.WashOrderEmbedded

@Composable
actual fun WashOrderPage() {
    remember { WashFusion.init() }
    WashOrderEmbedded()
}
