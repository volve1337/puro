/* Anonymous, opt-in install heartbeat. No account, track, location, or IP data is sent by this client. */
package re.muwmix.yuma.utils

import androidx.datastore.preferences.core.edit
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.content.ByteArrayContent
import kotlinx.coroutines.flow.first
import re.muwmix.yuma.App
import re.muwmix.yuma.BuildConfig
import re.muwmix.yuma.constants.TelemetryEnabledKey
import re.muwmix.yuma.constants.TelemetryInstallIdKey
import re.muwmix.yuma.constants.TelemetryLastSentAtKey
import re.muwmix.yuma.network.SharedHttpClients
import java.util.UUID

object Telemetry {
    private const val MinimumIntervalMs = 24L * 60L * 60L * 1000L
    private val client by lazy { SharedHttpClients.newKtorClient() }

    suspend fun sendHeartbeat(app: App) {
        val endpoint = BuildConfig.TELEMETRY_URL.trim().takeIf { it.startsWith("https://") } ?: return
        val preferences = app.dataStore.data.first()
        if (preferences[TelemetryEnabledKey] != true) return
        val now = System.currentTimeMillis()
        if (now - (preferences[TelemetryLastSentAtKey] ?: 0L) < MinimumIntervalMs) return
        val installId =
            preferences[TelemetryInstallIdKey]?.takeIf { it.isNotBlank() }
                ?: UUID.randomUUID().toString().also { generated ->
                    app.dataStore.edit { it[TelemetryInstallIdKey] = generated }
                }
        val payload =
            "{\"installId\":\"$installId\",\"version\":\"${BuildConfig.VERSION_NAME}\",\"platform\":\"android\"}"
        runCatching {
            client.post(endpoint) {
                header(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                setBody(ByteArrayContent(payload.toByteArray(), ContentType.Application.Json))
            }
            app.dataStore.edit { it[TelemetryLastSentAtKey] = now }
        }
    }
}
