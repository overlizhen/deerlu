<p align="center">
  <img src="docs/screenshots/icon-round.png" width="140" height="140" alt="庐小鹿 DeerLu" />
</p>

<h1 align="center">庐小鹿 DeerLu</h1>

一个干净、清爽的 **智能洗衣 + 热水器** 一站式客户端，把「慧生活798」与「胖乖生活」两个上游服务收进同一个 App。

> 本项目在 ilife798（慧生活798，作者 Jursin）与 Night-stars-1/wash（胖乖生活）两个上游项目的基础上合并、改造而来，**作者：Lizhen**。上游代码版权归各自作者所有，本项目仅做整合与界面重做。

<p align="center">
  <img src="docs/screenshots/1.jpg" width="31%" alt="首页" />
  <img src="docs/screenshots/2.jpg" width="31%" alt="扫码" />
  <img src="docs/screenshots/3.jpg" width="31%" alt="热水任务" />
</p>

---

## ✨ 功能

- **一屏管理两种设备**：热水器（慧生活）与洗衣机（胖乖）两套账号体系，在「我的」里统一登录、切换、查看。
- **扫码即用**：底部「扫码」一键扫码，自动识别是洗衣机还是热水器设备并分流到对应页面；未登录时会引导先登录，登录后自动回到流程。
- **账单中心**：热水与洗衣机消费合并查看，按日汇总「今日花费」，可按「综合 / 洗衣 / 热水」分别查看明细。
- **别名 / 备注**：给设备和洗衣机起名字、写备注，随手管理。
- **深浅色主题**：跟随系统，配液态玻璃悬浮底栏。

## 🧱 技术栈

| 层 | 选型 |
|---|---|
| UI | Compose Multiplatform 1.12 + Miuix 0.9.4（毛玻璃 / 液态玻璃组件） |
| 架构 | Kotlin Multiplatform（commonMain / androidMain），MVVM + Controller |
| 网络 | Ktor 3.6（OkHttp 引擎）+ kotlinx.serialization |
| 存储 | 多平台 PersistentStorage |
| 相机 / 扫码 | CameraX + ZXing |
| 构建 | AGP 9.4.1 / Kotlin 2.4.20 / Gradle Version Catalog |

> 目前仅提供 **Android** 端（arm64-v8a）。

## 🚀 构建

1. 复制 `secrets.properties.example` → `secrets.properties`，填入你自己的网关地址等配置项（**切勿提交**）。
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

## 👥 Contributors

- **overlizhen** —— 项目作者 / 主要开发者
- **DeepSeek Harness** —— AI 编程助手，参与本项目的开发与重构

## 🙏 致谢

- [ilife798](https://github.com/ilife798/ilife798) —— 慧生活798 客户端（原作者 Jursin）
- [Night-stars-1/wash](https://github.com/Night-stars-1/wash) —— 胖乖生活（洗衣机）客户端
- [Miuix](https://github.com/compose-miuix-ui/miuix) —— 社区开源的 Compose Multiplatform UI 库（设计风格致敬小米 MIUI，**非小米官方项目**，Apache-2.0）

## 📜 许可证

本项目使用 MIT License。第三方开源库遵循各自许可证，详见 App 内「开放源代码许可」。

## ⚠️ 免责声明

- 本项目为非官方第三方客户端，与慧生活798、胖乖生活服务提供方无任何关联。
- 仅供学习与研究，请仅使用你本人有权访问的账户与设备，并遵守相关服务协议。
- 因使用本应用产生的任何后果由使用者自行承担。
