# Demu Account UI

Demu 统一账户 Compose UI。DemuConnect、DemuSteps、DemuSchedule 以及后续 Android 项目共用这一套登录 / 注册 / 重置密码 / 账户信息页面，同一登录方式、同一套 UI。

## 设计规则

- 全屏 Miuix 二级页，`TopAppBar` 大标题；登录 / 注册用 `TabRow` 分段条切换，字段按分组卡片排列，不塞一张大卡包全部，也不重复打页内大标题。
- 错误只在表单内显示，不使用弹窗，避免重置页复用登录失败弹窗导致“忘记密码”串页。
- “忘记密码”只在登录卡内出现；注册页、重置页永远没有这个入口；协议行固定在主按钮上方，重置态无协议。
- 密码眼睛图标语义：明文时 `Hide`，密文时 `Show`。
- 副标题只描述当前服务，不点名其他项目；调用方可通过 `subtitle` 传入本服务名称，格式为「中文应用名 · 功能描述」（如「Demu 刷步 · 登录后同步步数与自动化」），库默认文案保持中性。
- 注册分三步：① 用户名 + 邮箱 + 验证码 + 协议；② 设置密码并创建账户；③ 头像 + 昵称（可跳过）。用户名 500ms 防抖实时检测，右侧显示可用绿勾 / 占用红叉；检测异常回到空闲态，不误报占用。
- 第二步密码输入两次（密码 + 确认密码），下方规则清单实时反馈：长度 6-16 位、至少两类字符、两次输入一致，达标绿勾、未达标空心圆。
- 密码规则前后端一致：6-16 位，须包含小写 / 大写 / 数字 / 特殊字符中的至少两类。
- 不登录也能继续本地使用，由调用方提供 `onClose`。

## 加载态规范（所有工程统一）

所有等待 / 加载场景**只能**用库内 `InfiniteProgressIndicator`（委托 Miuix 官方 `top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator`：整圈同色细线 + 绕轨内圈旋转点），**禁止**自绘 Canvas 圆环 / 黑点，也不再混用其他指示器。

- **整页 / 全屏遮罩加载**（登录、拉资料、云端同步等待）：半透明遮罩 `Box` 居中，尺寸 `28.dp`，颜色跟随主题：

```kotlin
if (loading) {
    Box(
        Modifier.fillMaxSize().background(MiuixTheme.colorScheme.surface.copy(alpha = 0.78f)),
        contentAlignment = Alignment.Center,
    ) {
        InfiniteProgressIndicator(size = 28.dp, color = MiuixTheme.colorScheme.onSurface)
    }
}
```

- **卡片 / 区块局部加载**：内联尺寸 `20.dp`，颜色默认 Gray。
- **按钮 / 弹窗提交 busy**：按钮禁用 + 文案「提交中…」（Miuix `TextButton` 不内嵌圈），不另画指示器。
- 默认值：环宽 2dp、点半径 2dp，动画 800ms 匀速绕圈，均取官方默认，不要在宿主改。

## 模块结构

- `DemuAccountApi`：网络适配接口，宿主把现有 HTTP 客户端包进去；分认证组与资料 / 头像 / 邮箱密码组。
- `DemuProfile`：共享账户数据模型（含 `avatarUrl`、`avatarPrevious`、`createdAt`）。
- `DemuAccountScreen`：登录 / 注册 / 忘记密码全屏页。
- `DemuAccountPage`：账户信息二级页，含头像菜单。
- `DemuAccountCard`：未登录 / 已登录账户卡。
- `InfiniteProgressIndicator`：Miuix 官方通用加载圈（圆环 + 绕轨旋转点）。

## 接入

1. 实现 `DemuAccountApi`，把各项目现有 HTTP 客户端包进去（指向 `account.handemu.com`）。
2. 登录页调用 `DemuAccountScreen(api, onLoggedIn, onClose)`，`onLoggedIn` 保存 token。
3. 已登录后用 `GET /api/auth/me` 映射成 `DemuProfile`，进账户页 `DemuAccountPage`。

```kotlin
// 登录 / 注册 / 重置密码页
DemuAccountScreen(
    api = object : DemuAccountApi { /* 调 account.handemu.com */ },
    onLoggedIn = { session -> saveToken(session.token) },
    onClose = { showLogin = false },
)

// 账户信息二级页
DemuAccountPage(
    api = accountApi,
    profile = me,
    onBack = { navBack() },
    onLogout = { logout() },
    onSessionUpdated = { session -> saveToken(session.token) },
    // 业务定制（如会员卡）通过插槽注入，库内不耦合
    extraContent = { /* 可选 */ },
)
```

### 头像菜单

点头像先弹 MIUI 风格菜单，三个动作：

- **修改头像**：库内自带相册选图，缩放到 320px、JPEG 82%、base64 data URL 后上传；相册取消不会清空旧头像。
- **恢复上一次头像**：后端把 `avatar_previous` 回填为当前头像；无历史时该项禁用。
- **清除头像**：当前头像移入历史，可再恢复。

## 构建 / 发布

`account-ui` 是 Android library module。AGP 9.4.1、compileSdk 37.2、JDK 21、Miuix **0.9.5-rc02**，与各工程保持一致。

产物通过 **JitPack** 从本仓库构建发布（仓库公开）。打 `v*` tag 后 JitPack 自动构建；首次访问需在 JitPack 页面触发一次。

> ⚠️ **版本必须对齐**：本库与消费方主工程必须用同一份 Miuix 编译。历史上 `v1.0.1` 是 0.9.4 打的包，而主工程已升 0.9.5-rc02，依赖调解取高版本后 `Scaffold`/`TopAppBar`/`Dialog` 签名不匹配，**只有整页账户页会 `NoSuchMethodError` 闪退**，`DemuAccountCard` 这类简单卡片不崩——很容易误判成业务 bug。
> 接入前先查这条依赖的 pom 声明的 `top.yukonga.miuix.kmp` 版本，与主工程 `libs.versions.toml` 比对。

消费方接入（DemuSteps / DemuConnect / DemuSchedule）：

```kotlin
// settings.gradle.kts → dependencyResolutionManagement.repositories 加：
maven { url = uri("https://jitpack.io") }

// app build.gradle.kts：
implementation("com.github.wjx2951874:demu-account-ui:v1.0.2")
```

另一种更稳的接法是源码就地编译：把 `account-ui/src/main/java` 下的包直接放进 App 的 `app/src/main/java`，跟随主工程一起编译（`demu-note-android` 用的就是这套），彻底避免二进制与主工程 Miuix 版本漂移。

本地构建 / 发布到本地 ~/.m2：`./gradlew :account-ui:publishReleasePublicationToMavenLocal`。
