# Changelog

## v1.0.2

- **基线升到 Miuix 0.9.5-rc02**，并接入官方玻璃模块（`miuix-material-android` / `miuix-glass-android`）。
- compileSdk 提到 37.2（rc02 的 `miuix-ui-android` / `miuix-icons-android` AAR 元数据的硬性要求）。
- 修掉 rc02 的破坏性变更：`blur/highlight/*`、`rememberDeviceTilt` 已删除，改用 `miuix-material` 的 `Modifier.edgeStroke` + `GlassEdgeStrokes.forTheme(isDark)`；`isRuntimeShaderSupported` 从 `blur` 移到 `material` 包。
- 重新发布二进制：`v1.0.1` 是 0.9.4 时代编译的，主工程升 rc02 后账户整页会 `NoSuchMethodError` 闪退，本次同版本重发解决。

## v1.0.1

- 首批发布：账号登录 / 注册 / 找回、头像选择、账户卡片与对话框组件（Miuix 0.9.4 基线）。
