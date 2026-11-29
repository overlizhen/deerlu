package com.deerlu.app.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 全应用统一设计规范（Design Tokens）。
 *
 * 目的：把间距、圆角、区块结构、卡片样式集中到一处，所有页面复用同一套原语，
 * 保证"视觉语言"完全一致；主题色统一由 AppTheme 的 #19526C 提供。
 *
 * 使用约定：
 * - 页面外层用 [AppSection] 包裹每个逻辑分节（自动带小标题 + 卡片）。
 * - 区块之间的纵向间距统一用 [Spacing.SectionGap]，不要再手写 14/16。
 * - 卡片内边距统一 [Spacing.CardPadding]，标题字号统一走 MiuixTheme.textStyles。
 */
object Spacing {
    /** 页面内容左右安全边距（配合 PageScrollColumn 的 12dp 后再收口）。 */
    val ScreenH = 4.dp
    /** 分节之间的纵向间距。 */
    val SectionGap = 16.dp
    /** 卡片内边距。 */
    val CardPadding = 16.dp
    /** 卡片内行与行之间的纵向间距。 */
    val RowGap = 12.dp
    /** 紧凑元素间距。 */
    val Tight = 8.dp
}

object Radius {
    /** 标准卡片圆角。 */
    val Card = 20.dp
    /** 大区块（Hero）圆角。 */
    val Hero = 26.dp
    /** 小胶囊 / 徽标圆角。 */
    val Pill = 12.dp
}

object Alpha {
    /** 卡片描边 / 弱分隔。 */
    const val Hairline = 0.07f
    /** 次要背景。 */
    const val Subtle = 0.10f
}

/**
 * 统一分节：小标题 + 一张圆角卡片。所有页面用它组织内容，保证间距与卡片观感一致。
 *
 * @param title 分节小标题（传 null 表示无标题，仅一张卡）
 * @param action 标题右侧操作区（如"添加""更多"）
 * @param content 卡片内容
 */
@Composable
fun AppSection(
    title: String? = null,
    action: @Composable (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    cardPadding: PaddingValues = PaddingValues(Spacing.CardPadding),
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (title != null) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.ScreenH),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                SmallTitle(
                    text = title,
                    insideMargin = PaddingValues(16.dp, 8.dp, 16.dp, 0.dp),
                )
                action?.invoke()
            }
        }
        MiuixCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(cardPadding),
                verticalArrangement = Arrangement.spacedBy(Spacing.RowGap),
                content = content,
            )
        }
    }
}

/** 统一的页面纵向分节容器：给每个分节之间自动留出 [Spacing.SectionGap]。 */
@Composable
fun SectionList(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Spacing.SectionGap),
        content = content,
    )
}

/** 统一的柔和描边容器（用于 Hero / 强调块），保证圆角与描边全应用一致。 */
@Composable
fun SoftPanel(
    modifier: Modifier = Modifier,
    color: Color = MiuixTheme.colorScheme.surfaceContainer,
    radius: androidx.compose.ui.unit.Dp = Radius.Hero,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(radius))
                .background(color)
                .padding(horizontal = 20.dp, vertical = 18.dp),
        content = content,
    )
}

/** 统一的纵向小间距。 */
@Composable
fun VGap(h: androidx.compose.ui.unit.Dp = Spacing.Tight) {
    Spacer(modifier = Modifier.height(h))
}
