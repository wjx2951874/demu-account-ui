# Demu Account UI

Demu 统一账户 Compose UI。DemuConnect、DemuSteps 以及后续 Android 项目共用这一套登录/注册/重置密码页面。

## 设计规则

- 全屏 Miuix 二级页，`TopAppBar` 大标题，表单直铺，不套大 Card。
- 错误只在表单内显示，不使用弹窗，避免重置页复用登录失败弹窗导致“忘记密码”串页。
- “忘记密码”只在登录页出现；注册页、重置页永远没有这个入口。
- 密码眼睛图标语义：明文时 `Hide`，密文时 `Show`。
- 不登录也能继续本地使用，由调用方提供 `onClose`。

## 接入

1. 实现 `DemuAuthApi`，把各项目现有 HTTP 客户端包进去。
2. 调用 `DemuAccountScreen(api, onLoggedIn, onClose)`。
3. `onLoggedIn` 里保存 token，再请求 `/api/auth/me` 获取账户信息。

```kotlin
DemuAccountScreen(
    api = object : DemuAuthApi { /* 调 account.handemu.com */ },
    onLoggedIn = { session -> saveToken(session.token) },
    onClose = { showLogin = false },
)
```

## 构建

`account-ui` 是 Android library module。当前用 AGP 9.4.1、compileSdk 37、Miuix 0.9.4，和 DemuConnect 保持一致。

后续可以用 JitPack 发布：

```kotlin
implementation("com.github.wjx2951874:demu-account-ui:<tag>")
```
