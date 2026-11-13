package com.demu.account.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Contacts
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 统一的登录后账户态。Steps / Connect / Schedule 三端共用同一套展示，
 * 字段与 DemuSteps SettingsTab 的账户区、DemuConnect AccountScreen 保持一致：
 * 头像 + 昵称 + @用户名 + 邮箱 + 注册时间，会员端再叠加有效期与续期入口。
 */
data class DemuProfile(
    val username: String = "",
    val nickname: String = "",
    val email: String = "",
    val createdAt: String = "",
    val vip: Boolean = false,
    val vipExpire: Long = 0L,
) {
    val displayName: String get() = nickname.ifBlank { username.ifBlank { email } }
    val subLine: String
        get() = buildString {
            if (username.isNotBlank()) append("@$username")
            if (email.isNotBlank()) {
                if (isNotEmpty()) append(" · ")
                append(email)
            }
        }
}

/** 设置页里那一行账户入口：头像 + 昵称 + 副说明 + 箭头，整行可点 */
@Composable
fun DemuAccountEntry(
    profile: DemuProfile,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DemuAccountAvatar(profile.displayName, 44)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = profile.displayName.ifBlank { "Demu 账户" },
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.55f),
            )
        }
        Text(
            text = "›",
            fontSize = 20.sp,
            color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.35f),
        )
    }
}

/** 账户详情二级页（登录态），版式同 DemuConnect AccountScreen */
@Composable
fun DemuAccountPage(
    profile: DemuProfile,
    onBack: () -> Unit,
    onLogout: () -> Unit,
    onActivate: (() -> Unit)? = null,
    logoutHint: String = "退出只清除本机登录态，配置仍保留在本机。",
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MiuixTheme.colorScheme.surface),
    ) {
        val scroll = MiuixScrollBehavior()
        TopAppBar(
            title = "Demu 账户",
            largeTitle = "Demu 账户",
            scrollBehavior = scroll,
            navigationIcon = { TextButton("返回", onClick = onBack) },
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp)
                .padding(bottom = 32.dp),
        ) {
            Spacer(Modifier.height(8.dp))
            SmallTitle("Demu 账户")
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DemuAccountAvatar(profile.displayName, 56)
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile.displayName.ifBlank { "Demu 账户" },
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        if (profile.subLine.isNotBlank()) {
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = profile.subLine,
                                fontSize = 12.sp,
                                color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                            )
                        }
                        if (profile.createdAt.isNotBlank()) {
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = "注册时间 ${profile.createdAt.replace("T", " ").take(16)}",
                                fontSize = 11.sp,
                                color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.45f),
                            )
                        }
                    }
                }
            }

            if (onActivate != null) {
                Spacer(Modifier.height(12.dp))
                SmallTitle("会员")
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

            Spacer(Modifier.height(12.dp))
            Card(modifier = Modifier.fillMaxWidth()) {
                TextButton(
                    text = "退出登录",
                    onClick = onLogout,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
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

/** 头像：有网图时用网图，没有就用 Miuix 联系人图标（与 DemuConnect 一致） */
@Composable
fun DemuAccountAvatar(name: String, size: Int) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .background(MiuixTheme.colorScheme.primary.copy(alpha = 0.10f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = MiuixIcons.Contacts,
            contentDescription = name,
            tint = MiuixTheme.colorScheme.primary,
            modifier = Modifier.size((size * 0.62f).dp),
        )
    }
}

internal fun demuFormatDate(epochSec: Long): String {
    if (epochSec <= 0) return "—"
    val fmt = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.CHINA)
    return fmt.format(java.util.Date(epochSec * 1000))
}

internal fun demuDaysLeft(epochSec: Long): String {
    val diff = epochSec * 1000 - System.currentTimeMillis()
    if (diff <= 0) return "已到期"
    return "${(diff / (24 * 3600 * 1000L)).toInt()} 天"
}
