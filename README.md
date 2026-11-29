# 庐小鹿 DeerLu

一个干净、清爽的**智能洗衣 + 热水器**一站式客户端，把「慧生活798」和「胖乖生活」两个上游服务收进同一个 App，用 Miuix 打造类 iOS 的毛玻璃观感。

> 本项目在 ilife798（慧生活798，作者 Jursin）与 Night-stars-1/wash（胖乖生活）两个上游项目的基础上合并、改造而来，**作者：Lizhen**。上游代码版权归各自作者所有，本项目仅做整合与界面重做。

---

## ✨ 功能

- **热水器 / 洗衣机一屏管理**：两套账号体系（慧生活、胖乖）在同一个「我的」里统一登录、切换、查看。
- **刷卡 / 扫码即用**：底部「扫码」一键扫码，自动识别是洗衣机（胖乖）还是热水器设备（慧生活）并分流到对应页面。
- **扫码登录引导**：未登录时扫码会提示先登录对应账号，登录后自动回到流程。
- **账单中心**：热水（慧生活）与洗衣机（胖乖）消费合并查看，按日汇总「今日花费」。
- **桌面小组件**：常用设备一键启动、多设备滑动卡片。
- **定时任务**：积分任务后台调度（WorkManager）。
- **别名 / 备注**：给设备和洗衣机起名字、写备注，随手管理。
- **深浅色主题**：跟随系统，液态玻璃悬浮底栏。

## 📱 适用

面向九江学院紫薇园校区的热水器 / 洗衣机用户。

## 🧱 技术栈

| 层 | 选型 |
|---|---|
| UI | Compose Multiplatform 1.12 + Miuix 0.9.4（毛玻璃 / 液态玻璃） |
| 架构 | Kotlin Multiplatform（commonMain / androidMain），MVVM + Controller |
| 网络 | Ktor 3.6（OkHttp 引擎）+ kotlinx.serialization |
| 存储 | 多平台 PersistentStorage |
| 相机 / 扫码 | CameraX + ZXing |
| 后台 | WorkManager |
| 构建 | AGP 9.4 / Kotlin 2.4 / Gradle Version Catalog |

> 目前仅提供 **Android** 端。

## 🚀 构建

1. 复制 `secrets.properties.example` → `secrets.properties`，填入你自己的网关地址与签名盐（**切勿提交**）。
2. 复制 `local.properties.example` → `local.properties`，配置 `sdk.dir` 与签名信息。
3. 构建：`./gradlew :androidApp:assembleRelease`

产物位于 `androidApp/build/outputs/apk/release/`。

## 📁 结构

```
androidApp/   宿主 App（Android）
shared/       共享层：UI、数据、网络、业务（commonMain / androidMain）
wash/         胖乖生活（洗衣机）模块
docs/         文档与截图
```

## 🙏 致谢

- ilife798 —— 慧生活798 客户端（原作者 Jursin）
- Night-stars-1/wash —— 胖乖生活（洗衣机）客户端
- Miuix —— 类 iOS 的 Compose UI 库

## 📜 许可证

本项目使用 MIT License。第三方开源库遵循各自许可证，详见 App 内「开放源代码许可」。

## ⚠️ 免责声明

- 本项目为非官方第三方客户端，与慧生活798、胖乖生活服务提供方无任何关联。
- 仅供学习与研究，请仅使用你本人有权访问的账户与设备，并遵守相关服务协议。
- 因使用本应用产生的任何后果由使用者自行承担。
