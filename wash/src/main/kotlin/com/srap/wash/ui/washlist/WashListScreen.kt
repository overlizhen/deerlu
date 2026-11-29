package com.srap.wash.ui.washlist

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.srap.wash.logic.model.LatestUsedResponse
import com.srap.wash.utils.TimeUtil
import com.srap.wash.utils.ToastUtil
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.FloatingActionButton
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Scan
import top.yukonga.miuix.kmp.theme.MiuixTheme

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
fun WashListItem(navController: NavController, data: LatestUsedResponse.Data, messageData: TimeData?) {
    val context = LocalContext.current
    var residualTime by remember { mutableLongStateOf(0) }
    val cs = MiuixTheme.colorScheme
    val viewModel: CountdownViewModel = viewModel()

    val timeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val timeLeft = intent.getLongExtra("residualTime", 0)
            val id = intent.getIntExtra("id", 0)
            if (id != data.goodsId) return
            residualTime = timeLeft
        }
    }

    DisposableEffect(messageData) {
        val filter = IntentFilter("com.srap.wash.UPDATE_TIME")
        context.registerReceiver(timeReceiver, filter, Context.RECEIVER_EXPORTED)
        onDispose { context.unregisterReceiver(timeReceiver) }
    }

    LaunchedEffect(messageData) {
        messageData?.let {
            viewModel.startCountdown(data.goodsId, it.timeStamp, it.allTimeStamp)
        }
    }

    Card(
        onClick = {
            if (data.workStatus == 10) {
                navController.navigate("detail/${data.goodsId}")
            } else {
                ToastUtil.show("该洗衣机正在使用中...")
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = data.goodsName,
                        style = MiuixTheme.textStyles.body1,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = data.orgName,
                        style = MiuixTheme.textStyles.body2,
                        color = cs.onSurfaceVariantSummary,
                    )
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(if (data.workStatus == 10) Color(0xFF2EAD6B) else Color(0xFFDE4A3E), CircleShape)
                    )
                    Text(
                        text = if (messageData?.timeStamp != null) TimeUtil.getDateTime(residualTime) else if (data.workStatus == 10) "空闲" else "忙碌",
                        style = MiuixTheme.textStyles.body1,
                        color = cs.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            if (messageData != null) {
                LinearProgressIndicator(
                    progress = residualTime.toFloat() / messageData.allTimeStamp.toFloat(),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
fun WashList(navController: NavController, viewModel: WashListViewModel) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(viewModel.data) { item ->
            val messageData = viewModel.messageData.get<Int, TimeData>(item.goodsId)
            WashListItem(navController, item, messageData)
        }
    }
}

@Composable
fun ElectricityCard() {
    val viewModel: ElectricityViewModel = viewModel()
    val cs = MiuixTheme.colorScheme
    val data = viewModel.data
    if (data != null) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("剩余电费", style = MiuixTheme.textStyles.body2, color = cs.onSurfaceVariantSummary)
                Text("￥ ${data.remainPower}", style = MiuixTheme.textStyles.title2, color = cs.primary)
            }
        }
    }
}

@Composable
fun WashListScreen(navController: NavController) {
    val viewModel: WashListViewModel = viewModel()
    val scrollBehavior = MiuixScrollBehavior()

    LaunchedEffect(Unit) {
        val isLogin = viewModel.isLogin()
        if (!isLogin) {
            navController.navigate("login") {
                popUpTo(navController.graph.startDestinationId) { inclusive = true }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = "洗衣机列表", scrollBehavior = scrollBehavior)
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("scan/code") },
                modifier = Modifier.padding(16.dp),
            ) {
                Icon(imageVector = MiuixIcons.Scan, contentDescription = "扫描二维码")
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (viewModel.loading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    ElectricityCard()
                    WashList(navController, viewModel)
                }
            }
        }
    }
}
