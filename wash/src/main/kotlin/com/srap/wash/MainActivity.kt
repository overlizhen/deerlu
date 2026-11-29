package com.srap.wash

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.srap.wash.ui.AppNavigation
import com.srap.wash.ui.component.PermissionDeniedDialog
import com.srap.wash.ui.theme.LocalWashUiStyle
import com.srap.wash.ui.theme.WashUiStyle
import com.srap.wash.ui.theme.readWashUiStyle
import com.srap.wash.ui.theme.washBrandController
import top.yukonga.miuix.kmp.theme.MiuixTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        AppGlobal.init(this)
        super.onCreate(savedInstanceState)
        ActivityHolder.set(this)
        enableEdgeToEdge()
        val style = readWashUiStyle(this)

        setContent {
            CompositionLocalProvider(LocalWashUiStyle provides style) {
                // 统一为 Miuix 风格，主色品牌深青蓝 #19526C
                val isDark = isSystemInDarkTheme()
                val controller = remember(isDark) { washBrandController(isDark) }
                MiuixTheme(controller = controller) {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        PermissionDeniedDialog()
                        val navController: NavHostController = rememberNavController()
                        AppNavigation(navController)
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        ActivityHolder.clear(this)
        super.onDestroy()
    }
}
