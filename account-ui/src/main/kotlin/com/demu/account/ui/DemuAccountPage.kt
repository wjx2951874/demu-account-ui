package com.demu.account.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Back
import top.yukonga.miuix.kmp.icon.extended.ChevronForward
import top.yukonga.miuix.kmp.icon.extended.Contacts
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 设置页账户入口卡：Steps 当前样式（48dp 头像 + 昵称 17sp SemiBold +
 * 用户名 13sp + 右侧 Miuix 箭头，整卡可点）。调用方直接放进分组，不要再包 Card。
 */
@Composable
fun DemuAccountEntry(
    profile: DemuProfile,
    subtitle: String = "",
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    avatar: (@Composable (Int) -> Unit)? = null,
) {
    Card(modifier = modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 80.dp)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (avatar != null) {
                avatar(48)
            } else {
                DemuAccountAvatar(profile.displayName, 48, profile.avatarUrl)
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = profile.displayName.ifBlank { "Demu 账户" },
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = subtitle.ifBlank { profile.username.ifBlank { "-" } },
                    fontSize = 13.sp,
                    color = MiuixTheme.colorScheme.onBackground.copy(alpha = 0.55f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = MiuixIcons.ChevronForward,
                contentDescription = null,
                tint = MiuixTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/** 未登录入口卡：同 Steps 当前样式，纯文字，不放大头像。 */
@Composable
fun DemuAccountLoginEntry(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "登录 / 注册 Demu 账户",
    subtitle: String = "登录后可跨设备同步账户与刷步配置",
) {
    Card(modifier = modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 80.dp)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    color = MiuixTheme.colorScheme.onBackground.copy(alpha = 0.55f),
                )
            }
            Icon(
                imageVector = MiuixIcons.ChevronForward,
                contentDescription = null,
                tint = MiuixTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/** 账户详情二级页（登录态），版式严格对齐 DemuSteps 当前账户信息页。 */
@Composable
fun DemuAccountPage(
    profile: DemuProfile,
    onBack: () -> Unit,
    onLogout: () -> Unit,
    onActivate: (() -> Unit)? = null,
    logoutHint: String = "退出只清除本机登录态，配置仍保留在本机。",
) {
    val scroll = MiuixScrollBehavior()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MiuixTheme.colorScheme.surface),
    ) {
        TopAppBar(
            title = "账户信息",
            largeTitle = "账户信息",
            scrollBehavior = scroll,
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = MiuixIcons.Back,
                        contentDescription = "返回",
                        tint = MiuixTheme.colorScheme.onSurface,
                    )
                }
            },
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp),
        ) {
            Spacer(Modifier.height(8.dp))
            // 大账户卡：80dp 头像 + 24dp 内边距 + 24dp 圆角，昵称 22sp Bold
            Card(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DemuAccountAvatar(profile.displayName, 80, profile.avatarUrl)
                    Spacer(Modifier.width(18.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile.displayName.ifBlank { "Demu 账户" },
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(5.dp))
                        Text(
                            text = profile.username.ifBlank { "-" },
                            fontSize = 14.sp,
                            color = MiuixTheme.colorScheme.onBackground.copy(alpha = 0.55f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (profile.email.isNotBlank()) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = profile.email,
                                fontSize = 14.sp,
                                color = MiuixTheme.colorScheme.onBackground.copy(alpha = 0.55f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    AccountInfoRow("邮箱", profile.email.ifBlank { "-" })
                    AccountInfoRow("用户名", profile.username.ifBlank { "-" })
                    AccountInfoRow(
                        "注册时间",
                        profile.createdAt.replace("T", " ").take(16).ifBlank { "-" },
                    )
                }
            }

            if (onActivate != null) {
                Spacer(Modifier.height(12.dp))
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
                        Text(
                            text = if (profile.vip && profile.vipExpire > 0)
                                "已开通 · 有效期至 ${demuFormatDate(profile.vipExpire)}"
                            else "未开通",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (profile.vip) MiuixTheme.colorScheme.primary
                            else MiuixTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (profile.vip && profile.vipExpire > 0)
                                "剩余 ${demuDaysLeft(profile.vipExpire)}，续期在当前到期时间上叠加"
                            else "输入激活码开通会员",
                            fontSize = 12.sp,
                            color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                        )
                        Spacer(Modifier.height(10.dp))
                        TextButton(
                            text = if (profile.vip) "续期 / 输入激活码" else "输入激活码",
                            onClick = onActivate,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            TextButton(
                text = "退出登录",
                onClick = onLogout,
                colors = ButtonDefaults.textButtonColors(
                    textColor = MiuixTheme.colorScheme.error,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = logoutHint,
                fontSize = 11.sp,
                color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.45f),
                modifier = Modifier.padding(horizontal = 8.dp),
            )
        }
    }
}

@Composable
private fun AccountInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.weight(1f))
        Text(
            text = value,
            fontSize = 13.sp,
            color = MiuixTheme.colorScheme.onBackground.copy(alpha = 0.55f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** 头像：没有自定义图片时用 Miuix 联系人图标（Steps 有 DemuAvatar 时可传入 entry 的 avatar 槽）。 */
@Composable
fun DemuAccountAvatar(name: String, size: Int, avatarUrl: String = "") {
    val bitmap = remember(avatarUrl) { demuDecodeAvatar(avatarUrl) }
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(
                if (bitmap == null) MiuixTheme.colorScheme.primary.copy(alpha = 0.10f)
                else MiuixTheme.colorScheme.primary
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Icon(
                imageVector = MiuixIcons.Contacts,
                contentDescription = name,
                tint = MiuixTheme.colorScheme.primary,
                modifier = Modifier.size((size * 0.62f).dp),
            )
        }
    }
}

/** users.avatar 是 data URL（base64 PNG/JPEG），解码成 Bitmap；失败返回 null 走图标兜底 */
private fun demuDecodeAvatar(url: String): Bitmap? = runCatching {
    if (url.isBlank()) return null
    val base64 = if (url.startsWith("data:")) url.substringAfter("base64,", "") else ""
    if (base64.isBlank()) return null
    val bytes = Base64.decode(base64, Base64.DEFAULT)
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
}.getOrNull()

/** 纯 Kotlin 日期格式化，避免 Android-only 的 java.text 破坏 Compose Web。 */
internal fun demuFormatDate(epochSec: Long): String {
    if (epochSec <= 0) return "—"
    val days = epochSec / 86400L
    val z = days + 719468L
    val era = (if (z >= 0) z else z - 146096L) / 146097L
    val doe = z - era * 146097L
    val yoe = (doe - doe / 1460L + doe / 36524L - doe / 146096L) / 365L
    val y = yoe + era * 400L
    val doy = doe - (365L * yoe + yoe / 4L - yoe / 100L)
    val mp = (5L * doy + 2L) / 153L
    val d = doy - (153L * mp + 2L) / 5L + 1L
    val m = mp + if (mp < 10L) 3L else -9L
    val year = y + if (m <= 2L) 1L else 0L
    return "$year-${pad2(m.toInt())}-${pad2(d.toInt())}"
}

internal fun demuDaysLeft(epochSec: Long): String {
    val now = currentEpochSeconds()
    val diff = epochSec - now
    if (diff <= 0) return "已到期"
    return "${(diff / 86400L).toInt()} 天"
}

private fun pad2(value: Int): String = if (value < 10) "0$value" else "$value"

private fun currentEpochSeconds(): Long = System.currentTimeMillis() / 1000L
