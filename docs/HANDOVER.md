# 工程交接文档 — 庐小鹿 DeerLu（ilife798 × wash 合并工程）

> 交接时间：2026-11-26 · 维护者 / 作者：Lizhen
> 产物：单一 APK `com.deerlu.app`（基于 ilife798 慧生活798 宿主 + wash 胖乖生活/洗衣机模块 + 热水/洗衣融合）

## 一、项目定位

把两个独立安卓客户端合并成一个 App：

- **宿主**：`ilife798`（慧生活798，KMP / Compose Multiplatform，控件库 Miuix）
- **模块**：`wash`（胖乖生活 / Night-stars-1/wash，洗浴洗衣客户端），以 `com.android.library` 并入宿主，一起打包成一个 APK。

合并后：首页同时展示「热水（设备）」与「洗衣（洗衣机）」两类卡片；统一扫码入口；「我的」页账号栏并列慧生活账号与胖乖生活账户。

## 二、目录与模块

```
ilife798/                 # 工程根（Gradle 多模块）
├── settings.gradle.kts   # include(":androidApp") (":shared") (":wash")
├── gradle/libs.versions.toml  # 版本目录（含 wash 合并新增依赖）
├── androidApp/           # Android 壳：MainActivity + Manifest + 打包
├── shared/               # 主逻辑（KMP，commonMain/androidMain）
│   └── src/*/kotlin/com/deerlu/app/
│       ├── fusion/WashFusion{,.android}.kt          # 宿主↔wash 桥接门面
│       ├── ui/page/me/MePage.kt                     # 「我的」页（含账号栏）
│       ├── ui/page/me/SettingsSection.kt            # 设置项
│       ├── ui/component/WashAccountDialog.kt        # 胖乖账户管理弹窗
│       ├── ui/theme/AppTheme.kt                     # 全局黑灰蓝主题
│       ├── ui/navigation/MainScaffold.kt            # 主框架/底栏/路由
│       └── data/viewmodel/AppViewModel.kt           # 主 ViewModel
├── wash/                 # 胖乖生活模块（library，65 个 .kt，包名 com.srap.wash）
│   └── src/main/kotlin/com/srap/wash/
│       ├── WashBridge.kt        # wash 对外桥（登录态/常用机/扫码/花费/账户/退出）
│       ├── utils/StorageUtil.kt # Token 持久化
│       └── ui/...               # 登录/主页/订单/商品详情/扫码
```

## 三、构建与运行

环境（Windows）：

- JDK 21：`D:/Applications/Java/jdk-21`（须显式 `export JAVA_HOME`）
- Android SDK：`C:/Android/Sdk`（platforms：android-35/36/37.2、build-tools 35/36/37）
  - 坑：`compileSdk=37` 需要 `platforms/android-37`，实际装的是 `android-37.2` → 需把 `android-37.2` 目录复制为 `android-37`。
- Gradle：工程自带 `gradlew`（Gradle 9.7.1，启用 configuration cache）

构建 debug APK：

```bash
export JAVA_HOME="D:/Applications/Java/jdk-21"
cd ilife798
./gradlew :androidApp:assembleDebug --console=plain
# 产物: androidApp/build/outputs/apk/debug/ilife798-android-{arm64-v8a,armeabi-v7a,x86_64}-debug.apk
```

装机（设备 Sony SOG09 / Android 14，序列号 QV771W5VEE）：

```bash
adb -s QV771W5VEE install -r androidApp/build/outputs/apk/debug/ilife798-android-arm64-v8a-debug.apk
adb -s QV771W5VEE shell am force-stop com.github.ilife798
adb -s QV771W5VEE shell am start -n com.github.ilife798/.MainActivity
```

## 四、合并关键改造点（历史决策）

1. **以 ilife798 为宿主，wash 作为 `:wash` 库模块并入**，出单一 APK，双后端双登录。
2. **wash 去 Hilt 改手动 DI**：`MyApplication` 改懒加载单例，新增 `AppGlobal` 持有全局 Context；VM 用默认参数注入 `networkRepo`；`hiltViewModel()`→`viewModel{}`。
3. **桥接层 `WashFusion`**（commonMain expect + android actual）：宿主通过它拿登录态、常用洗衣机、扫码换 goodsId、花费统计、账户信息、退出登录；Android 实现经 `WashBridge` 调 wash。
4. **UI 只有 Miuix 一套**：曾做过 Material You 双主题（`UiStyle`/`Styled.kt` App* 自适应组件），已整套删除——`UiStyle` 枚举、`LocalUiStyle`、`rememberMaterialScheme`、Material 版页面（MaterialHomePage/MaterialTasksPage/MaterialMePage）、DynamicScheme(Monet) 全部移除，`shared/src` 内已无任何 `androidx.compose.material3` 引用。`wash` 模块自带的 Material3（GoodsDetailActivity 等原生页）保持原样。
5. **首页融合**：热水卡 + 洗衣卡（数据来自 `WashFusion.latestUsedMachines`）；花费统计并入洗衣消费。
6. **账号栏融合**：「我的」页账号区并列 慧生活账号卡 + 胖乖生活卡（手机号/昵称/余额，点击弹 `WashAccountDialog` 管理/退出）。

## 五、已删除 / 已移除的功能

- **应用内更新（update）整条链路**：删 `update/` 包（AppUpdate/UpdateController/AppUpdatePlatform/UpdateForegroundService 等）、`UpdateDialogs.kt`、Manifest 里 REQUEST_INSTALL_PACKAGES/UpdateForegroundService/FileProvider、以及设置页更新项与公告里的 update 动作。公告改用独立 `announcement/AnnouncementHttp` 拉取。
- **公告（announcement）**：删公告全部（AnnouncementController/Dialog/Page/Properties/AnnouncementHttp + 测试）、App.kt 广播、Page.Announcement、启动检查；设置页「公告」入口删除。
- **赞助 / 开发者启动提示**：删 SponsorDialog/SponsorSupportDialog/Sponsor util、启动次数统计、设置页「赞助支持」、版本号 5 击开发者模式切换 UI（developerMode 能力保留在 VM）。
- **Material 取色 / 更新设置 / 界面风格切换**：设置页相应项删除。
- **预测性返回开关**：改为按系统能力自动启用（Android 13+），移除设置项与手动拦截。

## 六、当前主题与外观

- 全局「黑灰蓝」：`AppTheme.kt` 用 Miuix 默认调色板，并 `overrideAccent(base, accent)` 把 `primary/secondary` 覆写为钢蓝（浅色 0xFF4A6A8A / 深色 0xFF7C93AD），其余色沿用默认。
- 扫码框固定 `SCAN_ACCENT = Color(0xFF7C93AD)`（ScannerOverlay.android.kt），不随主题上下文变纯蓝。
- 底栏四项（首页/扫码/任务/我的）视觉权重一致，扫码用 `inactive` 灰而非 onSurface 白。

## 六·补、悬浮底栏：FlClash 风格液态玻璃（AGSL RuntimeShader）

旧 Haze `GlassDock.kt` 已删除，改为自绘液态玻璃胶囊 + 可拖动镜头：

- `ui/component/LiquidGlass.kt`（expect）+ `LiquidGlass.android.kt`（`android.graphics.RuntimeShader`，API 33+，经 `top.yukonga.miuix.kmp.shader.asComposeShader` 转 ComposeShader）；不支持时走回退绘制。
- `ui/component/LiquidGlassDock.kt`：胶囊 62dp 高、圆角 31dp、左右 40dp 外边距、底部 12dp；`GLASS_AGSL` 做圆角 SDF 裁形 + 边缘亮线(`exp(-edge/1.1)`) + 折射带(`exp(-edge/uBevel)`) + 顶部镜面高光 + 中心压暗，预乘输出 `half4(col*a, a)`；着色器不可用时 `drawFallback` 画半透明描边胶囊。
- 镜头（高亮胶囊）= 独立 Box，宽 `pitch-16dp`、高 `DOCK_H-16dp`，位置只改 draw 阶段的 `translationX`（拖动不再每帧重排）；按下 scale 1.04、拖动超过 touchSlop 才贴手（`lensPos = x/pitch - 0.5` 连续值，不量化），松手 spring 吸附到最近页槽并回调 `onSelect`，跨槽触发 `TextHandleMove` 触感。
- 内容避让：`MainScaffold` 里悬浮模式下 `bottomPadding = 104.dp`（普通底栏仍 80.dp）。
- 弹窗/页面背景纯黑时玻璃折射感弱属正常（无可折射内容），亮边与镜头高光仍是主要质感来源。

## 七、已知问题 / 注意事项

1. **elecbill 未开源**：wash 原动态特性 `com.srap.elecbill.module.ElecBillModule` 作者私有，`AppModule.provideNetworkRepo()` 已反射降级为 null，相关功能不可用（不崩溃）。
2. **compileSdk 37 目录坑**：换机器需重建 `platforms/android-37`（复制 37.2）。
4. **真机调试**：屏幕常自动息屏/通知栏抢焦点，需 `KEYCODE_WAKEUP` + `wm dismiss-keyguard`；截屏 `adb exec-out screencap -p`。
5. **convert*.py**：根目录有若干一次性转换脚本（convert2/3/4/5_wash.py），为合并期辅助，非构建必需。
6. 未做 git 提交（按需）。工程当前为工作区状态。

## 八、关键文件速查

| 需求 | 文件 |
|---|---|
| 宿主↔wash 桥 | `shared/src/*/kotlin/com/deerlu/app/fusion/WashFusion*.kt`，`wash/.../WashBridge.kt` |
| 我的页/账号栏 | `shared/.../ui/page/me/MePage.kt` |
| 胖乖账户弹窗 | `shared/.../ui/component/WashAccountDialog.kt` |
| 设置项 | `shared/.../ui/page/me/SettingsSection.kt` |
| 全局主题 | `shared/.../ui/theme/AppTheme.kt` |
| 主框架/底栏/路由 | `shared/.../ui/navigation/MainScaffold.kt` |
| 液态玻璃底栏 | `shared/.../ui/component/LiquidGlassDock.kt` + `LiquidGlass.kt`/`LiquidGlass.android.kt` |
| 扫码框 | `shared/src/androidMain/.../ui/page/device/ScannerOverlay.android.kt` |
| 版本目录 | `gradle/libs.versions.toml` |

