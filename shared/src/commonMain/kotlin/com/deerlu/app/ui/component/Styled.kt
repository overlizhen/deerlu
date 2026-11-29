package com.deerlu.app.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.yukonga.miuix.kmp.basic.Button as MiuixButton
import top.yukonga.miuix.kmp.basic.ButtonDefaults as MiuixButtonDefaults
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.SmallTitle as MiuixSmallTitle
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.theme.MiuixTheme

// 统一使用 Miuix 组件（已移除 Material You 分支）。

@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    containerColor: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val cardModifier = if (onClick != null) modifier.fillMaxWidth().clickable(onClick = onClick) else modifier.fillMaxWidth()
    MiuixCard(modifier = cardModifier) {
        Column(modifier = Modifier.fillMaxWidth()) { content() }
    }
}

@Composable
fun AppText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle? = null,
    color: Color? = null,
    fontSize: Int? = null,
    fontWeight: FontWeight? = null,
    textAlign: androidx.compose.ui.text.style.TextAlign? = null,
    overflow: androidx.compose.ui.text.style.TextOverflow = androidx.compose.ui.text.style.TextOverflow.Clip,
    maxLines: Int = Int.MAX_VALUE,
    softWrap: Boolean = true,
    lineHeight: Int? = null,
    letterSpacing: androidx.compose.ui.unit.TextUnit? = null,
) {
    val align = textAlign ?: androidx.compose.ui.text.style.TextAlign.Start
    if (fontSize != null) {
        if (color != null) {
            MiuixText(text = text, modifier = modifier, style = style ?: MiuixTheme.textStyles.body2, color = color, fontSize = fontSize.sp, fontWeight = fontWeight, textAlign = align, overflow = overflow, maxLines = maxLines, softWrap = softWrap)
        } else {
            MiuixText(text = text, modifier = modifier, style = style ?: MiuixTheme.textStyles.body2, fontSize = fontSize.sp, fontWeight = fontWeight, textAlign = align, overflow = overflow, maxLines = maxLines, softWrap = softWrap)
        }
    } else {
        if (color != null) {
            MiuixText(text = text, modifier = modifier, style = style ?: MiuixTheme.textStyles.body2, color = color, fontWeight = fontWeight, textAlign = align, overflow = overflow, maxLines = maxLines, softWrap = softWrap)
        } else {
            MiuixText(text = text, modifier = modifier, style = style ?: MiuixTheme.textStyles.body2, fontWeight = fontWeight, textAlign = align, overflow = overflow, maxLines = maxLines, softWrap = softWrap)
        }
    }
}

@Composable
fun AppButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    destructive: Boolean = false,
    colors: androidx.compose.foundation.BorderStroke? = null,
    content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit,
) {
    MiuixButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = MiuixButtonDefaults.buttonColorsPrimary(),
        content = content,
    )
}

/** 章节小标题（Miuix SmallTitle）。 */
@Composable
fun AppSectionTitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    MiuixSmallTitle(text = text, insideMargin = PaddingValues(16.dp, 8.dp, 16.dp, 0.dp))
}

@Composable
fun AppScaffold(
    topBar: @Composable () -> Unit = {},
    modifier: Modifier = Modifier,
    bottomBar: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    top.yukonga.miuix.kmp.basic.Scaffold(
        topBar = topBar,
        modifier = modifier,
        bottomBar = bottomBar,
        content = content,
    )
}

@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "",
    singleLine: Boolean = true,
    enabled: Boolean = true,
) {
    top.yukonga.miuix.kmp.basic.TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = label,
        singleLine = singleLine,
        enabled = enabled,
    )
}

/** 通用点击行（对应 Miuix BasicComponent / ArrowPreference）。 */
@Composable
fun AppClickRow(
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    onClick: (() -> Unit)? = null,
    arrow: Boolean = false,
    startAction: (@Composable () -> Unit)? = null,
) {
    if (arrow) {
        top.yukonga.miuix.kmp.preference.ArrowPreference(
            title = title,
            summary = summary,
            onClick = onClick ?: {},
        )
    } else {
        top.yukonga.miuix.kmp.basic.BasicComponent(
            title = title,
            summary = summary,
            onClick = onClick ?: {},
            startAction = startAction,
        )
    }
}

/** 单选行（对应 Miuix RadioButtonPreference）。 */
@Composable
fun AppRadioRow(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
    startAction: (@Composable () -> Unit)? = null,
) {
    top.yukonga.miuix.kmp.preference.RadioButtonPreference(
        title = title,
        summary = summary,
        selected = selected,
        onClick = onClick,
        radioButtonLocation = top.yukonga.miuix.kmp.preference.RadioButtonLocation.End,
        enabled = enabled,
        startAction = startAction,
    )
}

@Composable
fun AppDivider(modifier: Modifier = Modifier) {
    top.yukonga.miuix.kmp.basic.HorizontalDivider(modifier = modifier)
}

/** 文字按钮（对应 Miuix TextButton）。 */
@Composable
fun AppTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    top.yukonga.miuix.kmp.basic.TextButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
    )
}

