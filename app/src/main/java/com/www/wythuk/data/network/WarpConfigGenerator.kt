package com.www.wythuk.data.network

import com.wgtunnel.parser.crypto.Key
import java.net.URL
import java.nio.charset.StandardCharsets
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.Locale
import javax.net.ssl.HttpsURLConnection
import javax.net.ssl.SSLContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/** Registers a new device via relay API and returns its .conf */
object WarpConfigGenerator {
    private const val PRIMARY_API = "https://warp-ru.netlify.app/api/generate"
    private val RELAY_API = listOf("https:/", "wsoft-wgen3.vercel.app", "api", "reg").joinToString("/")
    private const val DEFAULT_PEER_KEY = "bmXOC+F1FxEMF9dyiK2H5/1SUtzH0JuVo51h2wPfgyo="
    private const val DEFAULT_ENDPOINT = "8.39.125.8:2506"
    private const val DEFAULT_DNS = "143.20.64.192"
    const val SETTINGS_FILE = "warp.json"

    suspend fun generate(settingsJson: String): String =
        withContext(Dispatchers.IO) {
            // Read first, so that a broken file fails before a device is registered
            val settings = JSONObject(settingsJson)
            val dns = settings.optString("dns").ifBlank { DEFAULT_DNS }
            val endpoint = settings.optString("endpoint").ifBlank { DEFAULT_ENDPOINT }
            val jc = settings.optInt("jc", 7)
            val jmin = settings.optInt("jmin", 50)
            val jmax = settings.optInt("jmax", 1000)

            // "sip" builds a new SIP packet each time, an empty value leaves I1 out
            val i1 = settings.optString("i1").let { if (it == "sip") sipPacket() else it }

            val privateKey = Key.generatePrivateKey()
            val body =
                JSONObject()
                    .put("key", Key.generatePublicKey(privateKey).toBase64())
                    .put("install_id", "")
                    .put("fcm_token", "")
                    .put("tos", Instant.now().truncatedTo(ChronoUnit.MILLIS).toString())
                    .put("model", "PC")
                    .put("serial_number", "")
                    .put("locale", "en_US")

            // Try the public generator first. If it is unavailable or returns an
            // invalid response, retain the previous relay as a fallback.
            val generated = runCatching { generateViaPrimaryApi() }.getOrNull()
            if (generated != null) {
                val generatedEndpoint =
                    generated.lines()
                        .firstOrNull { it.trim().startsWith("Endpoint", ignoreCase = true) }
                        ?.substringAfter('=')
                        ?.trim()
                        ?.ifBlank { null }
                        ?: endpoint
                return@withContext WarpParams(
                    dns = "1.1.1.1, 8.8.8.8",
                    endpoint = generatedEndpoint,
                    jc = 7,
                    jmin = jmin,
                    jmax = jmax,
                    i1 = i1,
                ).applyTo(generated)
            }

            val answer = request("POST", RELAY_API, body)
            val config =
                answer.optJSONObject("config")
                    ?: answer.optJSONObject("result")?.optJSONObject("config")
                    ?: answer

            val addresses = config.optJSONObject("interface")?.optJSONObject("addresses")
            val v4 = addresses?.optString("v4")?.substringBefore('/')?.ifBlank { null } ?: "172.16.0.2"
            val v6 = addresses?.optString("v6")?.substringBefore('/')?.ifBlank { null }
            val addressLine = if (v6 != null) "$v4/32, $v6/128" else "$v4/32"

            val peerKey =
                config.optJSONArray("peers")
                    ?.optJSONObject(0)
                    ?.optString("public_key")
                    ?.ifBlank { null }
                    ?: DEFAULT_PEER_KEY

            buildString {
                appendLine("[Interface]")
                appendLine("PrivateKey = ${privateKey.toBase64()}")
                appendLine("Address = $addressLine")
                appendLine("DNS = $dns")
                appendLine("S1 = 0")
                appendLine("S2 = 0")
                appendLine("S3 = 0")
                appendLine("Jc = $jc")
                appendLine("Jmin = $jmin")
                appendLine("Jmax = $jmax")
                appendLine("H1 = 1")
                appendLine("H2 = 2")
                appendLine("H3 = 3")
                appendLine("H4 = 4")
                if (i1.isNotBlank()) {
                    appendLine("I1 = $i1")
                }
                appendLine()
                appendLine("[Peer]")
                appendLine("PublicKey = $peerKey")
                appendLine("AllowedIPs = 0.0.0.0/0, ::/0")
                appendLine("Endpoint = $endpoint")
                append("PersistentKeepalive = 25")
            }
        }

    private fun generateViaPrimaryApi(): String {
        val response =
            request(
                "POST",
                PRIMARY_API,
                JSONObject().put("format", "amneziawg"),
            )
        check(response.optBoolean("success")) {
            response.optString("error").ifBlank { "Primary WARP generator returned an unsuccessful response" }
        }
        val data = response.optJSONObject("data")
            ?: error("Primary WARP generator response has no data")
        val config = data.optString("config")
        check(config.isNotBlank()) { "Primary WARP generator returned an empty config" }
        check(config.contains("PrivateKey", ignoreCase = true) &&
            config.contains("PublicKey", ignoreCase = true) &&
            config.contains("Endpoint", ignoreCase = true)
        ) { "Primary WARP generator returned an incomplete config" }
        return config
    }

    /** Junk packet that looks like a SIP INVITE */
    internal fun sipPacket(): String {
        fun digits(length: Int) = (1..length).map { ('0'..'9').random() }.joinToString("")
        val host = "pc33." + "atlanta.com"
        val sipDomain = "biloxi.com"
        val sip =
            listOf(
                    "INVITE sip:bob@$sipDomain SIP/2.0",
                    "Via: SIP/2.0/UDP $host;branch=z9hG4bK${digits(9)}",
                    "Max-Forwards: 70",
                    "To: Bob <sip:bob@$sipDomain>",
                    "From: Alice <sip:alice@atlanta.com>;tag=${digits(10)}",
                    "Call-ID: ${digits(9)}@$host",
                    "CSeq: ${digits(5)} INVITE",
                    "Contact: <sip:alice@$host>",
                    "Content-Type: application/sdp",
                    "Content-Length: 0",
                )
                .joinToString("") { "$it\r\n" } + "\r\n"
        val hex = sip.toByteArray(StandardCharsets.UTF_8).joinToString("") {
            String.format(Locale.US, "%02x", it)
        }
        return "<r 2><b 0x$hex>"
    }

    private fun request(
        method: String,
        url: String,
        body: JSONObject,
    ): JSONObject {
        val connection = URL(url).openConnection() as HttpsURLConnection
        try {
            connection.sslSocketFactory =
                SSLContext.getInstance("TLSv1.2").apply { init(null, null, null) }.socketFactory
            connection.requestMethod = method
            connection.connectTimeout = 15_000
            connection.readTimeout = 15_000
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("User-Agent", "okhttp/3.12.1")
            connection.setRequestProperty("CF-Client-Version", "a-6.3-1922")
            connection.outputStream.use {
                it.write(body.toString().toByteArray(StandardCharsets.UTF_8))
            }
            val code = connection.responseCode
            if (code !in 200..299) {
                val errBody =
                    connection.errorStream?.bufferedReader(StandardCharsets.UTF_8)?.use {
                        it.readText()
                    }.orEmpty()
                error("WARP API: $code $errBody".trim())
            }
            val responseText =
                connection.inputStream.bufferedReader(StandardCharsets.UTF_8).use {
                    it.readText()
                }
            return JSONObject(responseText)
        } finally {
            connection.disconnect()
        }
    }
}
