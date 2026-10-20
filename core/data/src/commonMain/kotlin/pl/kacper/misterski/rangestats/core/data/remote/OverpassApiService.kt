package pl.kacper.misterski.rangestats.core.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.plugins.timeout
import io.ktor.client.request.forms.submitForm
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import io.ktor.http.parameters
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import pl.kacper.misterski.rangestats.core.data.ktor.isRetryable
import pl.kacper.misterski.rangestats.core.data.mapper.toOverpassRange
import pl.kacper.misterski.rangestats.core.domain.exceptions.OverpassUnavailableException
import pl.kacper.misterski.rangestats.core.domain.models.Coordinates

class OverpassApiService(
    private val client: HttpClient,
    private val overpassQueryBuilder: OverpassQueryBuilder,
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun fetchRanges(
        center: Coordinates,
        radiusMeters: Int,
    ): List<OverpassRange> {
        val query = overpassQueryBuilder.build(center, radiusMeters)
        return fetchFrom(PRIMARY_URL, query)
            ?: fetchFrom(FALLBACK_URL, query)
            ?: throw OverpassUnavailableException("primary and fallback endpoints failed")
    }

    private suspend fun fetchFrom(
        url: String,
        query: String,
    ): List<OverpassRange>? {
        val (status, body) =
            try {
                val response =
                    client.submitForm(url, parameters { append(QUERY_PARAMETER, query) }) {
                        header(HttpHeaders.UserAgent, USER_AGENT)
                        timeout { requestTimeoutMillis = REQUEST_TIMEOUT_MS }
                    }
                response.status to response.bodyAsText()
            } catch (_: IOException) {
                return null
            }

        return when {
            status.isSuccess() -> parse(body)
            status.isRetryable() -> null
            else -> throw OverpassUnavailableException("HTTP ${status.value}")
        }
    }

    private fun parse(body: String): List<OverpassRange>? =
        try {
            json.decodeFromString<OverpassApiResponse>(body).elements.mapNotNull { it.toOverpassRange() }
        } catch (_: SerializationException) {
            null
        }

    companion object {
        const val PRIMARY_URL = "https://overpass-api.de/api/interpreter"
        const val FALLBACK_URL = "https://overpass.private.coffee/api/interpreter"
        const val QUERY_PARAMETER = "data"

        // TODO fill User-Agent
        const val USER_AGENT = "RangeStats/1.0"

        private const val REQUEST_TIMEOUT_MS = 30_000L
    }
}
