package com.demu.account.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 粉丝专属激活弹窗（抖音）。
 *
 * 用法：
 * ```
 * var show by remember { mutableStateOf(false) }
 * DemuFanActivateDialog(
 *     visible = show,
 *     onDismiss = { show = false },
 *     onActivated = { nickname -> show = false; unlock(nickname) },
 * )
 * ```
 *
 * 只做「他是不是我的粉丝」这一步；「这个号是不是他本人的」需要另外的验证码环节。
 */
@Composable
fun DemuFanActivateDialog(
    visible: Boolean,
    onDismiss: () -> Unit,
    onActivated: (nickname: String?) -> Unit,
    baseUrl: String = DemuFanGate.DEFAULT_BASE,
) {
    if (!visible) return

    var input by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<DemuFanGate.Result?>(null) }
    val scope = rememberCoroutineScope()

    DemuSheetDialog(
        title = "粉丝专属激活",
        onDismiss = onDismiss,
        footer = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        if (busy) return@Button
                        busy = true
                        result = null
                        scope.launch {
                            val r = DemuFanGate.verify(input, baseUrl)
                            busy = false
                            result = r
                            if (r.state == DemuFanGate.State.FAN) onActivated(r.nickname)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    minHeight = 44.dp,
                    insideMargin = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    Text(if (busy) "验证中…" else "验证粉丝身份")
                }
                Spacer(Modifier.height(8.dp))
                TextButton(
                    text = "关闭",
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "填入你的抖音号或主页链接，确认你关注了作者本人。",
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(14.dp))
            TextField(
                value = input,
                onValueChange = { input = it.trim() },
                label = "抖音号 / sec_uid / 主页链接",
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(14.dp))

            val panel = fansGatePanel(busy, result)
            if (panel != null) {
                Text(
                    text = panel.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = panel.color,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (panel.detail.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = panel.detail,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = MiuixTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

private data class FansGatePanel(
    val title: String,
    val detail: String,
    val color: androidx.compose.ui.graphics.Color,
)

@Composable
private fun fansGatePanel(
    busy: Boolean,
    result: DemuFanGate.Result?,
): FansGatePanel? {
    if (busy) {
        return FansGatePanel(
            title = "正在核对粉丝关系…",
            detail = "大约需要一两秒",
            color = top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.onSurface.copy(alpha = 0.7f),
        )
    }
    val r = result ?: return null
    return when (r.state) {
        DemuFanGate.State.FAN -> FansGatePanel(
            title = "你是 Demu 的粉丝 ✓",
            detail = buildString {
                r.nickname?.let { append("抖音昵称：$it\n") }
                append(if (r.cached) "缓存结果" else "实时查询")
            },
            color = top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.primary,
        )
        DemuFanGate.State.NOT_FAN -> FansGatePanel(
            title = "没查到你关注 Demu",
            detail = r.nickname?.let { "抖音昵称：$it，关注之后再回来验证" }
                ?: "关注 Demu 之后再回来验证",
            color = top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.error,
        )
        DemuFanGate.State.UNKNOWN -> FansGatePanel(
            title = "稍后再试",
            detail = "服务暂时没连上抖音，不是你的问题",
            color = top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme.error,
        )
    }
}
