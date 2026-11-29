package com.srap.wash.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.srap.wash.ui.order.OrderScreen
import com.srap.wash.ui.washlist.WashListScreen
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Home
import top.yukonga.miuix.kmp.icon.extended.ListView

@Composable
fun MainScreen(
    navController: NavController
) {
    val savableStateHolder = rememberSaveableStateHolder()
    var selectIndex by rememberSaveable { mutableIntStateOf(0) }
    val cs = MiuixTheme.colorScheme

    Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f)) {
            savableStateHolder.SaveableStateProvider(
                key = selectIndex,
                content = {
                    when (selectIndex) {
                        0 -> WashListScreen(navController)
                        1 -> OrderScreen(navController)
                    }
                }
            )
        }
        // 底部导航：Miuix 风格胶囊，选中项品牌深青蓝
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(cs.surface)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            NavItem(selected = selectIndex == 0, label = "主页", icon = MiuixIcons.Home) { selectIndex = 0 }
            NavItem(selected = selectIndex == 1, label = "订单", icon = MiuixIcons.ListView) { selectIndex = 1 }
        }
    }
}

@Composable
private fun NavItem(
    selected: Boolean,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
) {
    val cs = MiuixTheme.colorScheme
    val tint = if (selected) cs.primary else cs.onSurfaceVariantSummary
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(24.dp))
        Text(
            text = label,
            style = MiuixTheme.textStyles.footnote1,
            color = tint,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}
