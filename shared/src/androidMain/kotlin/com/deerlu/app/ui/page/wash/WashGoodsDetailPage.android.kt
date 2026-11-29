package com.deerlu.app.ui.page.wash

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.deerlu.app.fusion.WashFusion
import com.srap.wash.ui.goodsdetail.WashDetailEmbedded

@Composable
actual fun WashGoodsDetailPage(
    goodsId: Int,
    onBack: () -> Unit,
    isDark: Boolean,
    alias: String,
    note: String,
    onEditAlias: () -> Unit,
    onEditNote: () -> Unit,
) {
    // wash 模块网络/仓库初始化（幂等）
    remember(goodsId) { WashFusion.init(); goodsId }
    WashDetailEmbedded(
        goodsId = goodsId,
        onBack = onBack,
        isDark = isDark,
        alias = alias,
        note = note,
        onEditAlias = onEditAlias,
        onEditNote = onEditNote,
    )
}
