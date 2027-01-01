package com.demu.account.ui

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * 抖音粉丝闸门客户端 —— 对接 bypass.handemu.com（香港接入 / 上海判定）。
 *
 * 三态语义（关键）：只有明确拿到 1 才算粉丝、明确拿到 0 才算非粉丝；
 * 通道异常一律返回 UNKNOWN，调用方应提示稍后重试，绝不能当成"不是粉丝"拒掉。
 */
object DemuFanGate {

    enum class State { FAN, NOT_FAN, UNKNOWN }

    data class Result(
        val state: State,
        val nickname: String? = null,
        val relation: String? = null,
        /** true 表示 24 小时缓存命中，没有真的去问抖音。 */
        val cached: Boolean = false,
    )

    const val DEFAULT_BASE = "https://bypass.handemu.com"

    /**
     * 验证某个抖音账号是否是本站作者的粉丝。
     *
     * @param input 抖音号 / sec_uid / 主页链接，都会被 [extract] 归一化
     */
    suspend fun verify(
        input: String,
        baseUrl: String = DEFAULT_BASE,
    ): Result = withContext(Dispatchers.IO) {
        val id = extract(input)
        if (id.isBlank()) return@withContext Result(State.UNKNOWN)

        var conn: HttpURLConnection? = null
        try {
            val url = "$baseUrl/api/verify?uid=" + URLEncoder.encode(id, "UTF-8")
            conn = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 20_000
                requestMethod = "GET"
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "demu-account-ui/fan-gate")
            }
            if (conn.responseCode != 200) return@withContext Result(State.UNKNOWN)

            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)

            // 通道故障：明确要求重试，不判否
            if (json.optString("status") == "unavailable") return@withContext Result(State.UNKNOWN)
            if (!json.optBoolean("ok", false)) return@withContext Result(State.UNKNOWN)

            Result(
                state = if (json.optBoolean("is_fan", false)) State.FAN else State.NOT_FAN,
                nickname = json.optString("nickname").takeIf { it.isNotBlank() && it != "null" },
                relation = json.optString("relation").takeIf { it.isNotBlank() && it != "null" },
                cached = json.optBoolean("cached", false),
            )
        } catch (_: Exception) {
            Result(State.UNKNOWN)
        } finally {
            runCatching { conn?.disconnect() }
        }
    }

    /** 从各种用户输入里抽出可查询的标识：sec_uid 参数、主页链接、或原文。 */
    fun extract(input: String): String {
        val v = input.trim()
        Regex("""sec_uid=([A-Za-z0-9_-]+)""").find(v)?.let { return it.groupValues[1] }
        Regex("""/user/([A-Za-z0-9_-]{20,})""").find(v)?.let { return it.groupValues[1] }
        return v
    }
}
