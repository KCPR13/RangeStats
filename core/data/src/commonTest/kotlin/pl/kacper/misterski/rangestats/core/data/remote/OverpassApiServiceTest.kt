package pl.kacper.misterski.rangestats.core.data.remote

import de.infix.testBalloon.framework.core.testSuite
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandler
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.forms.FormDataContent
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.io.IOException
import pl.kacper.misterski.rangestats.core.domain.exceptions.OverpassUnavailableException
import pl.kacper.misterski.rangestats.core.domain.models.Coordinates
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

private val center = Coordinates(lat = 53.25, lon = 18.25)

private const val VALID_RESPONSE = """
{
  "elements": [
    { "type": "node", "id": 1, "lat": 53.1, "lon": 18.0, "tags": { "name": "Strzelnica Leśna" } },
    { "type": "way", "id": 2, "center": { "lat": 53.2, "lon": 18.1 }, "tags": { "name": "Tor Północ" } },
    { "type": "node", "id": 3, "lat": 53.3, "lon": 18.2, "tags": { "leisure": "shooting_ground" } },
    { "type": "way", "id": 4, "tags": { "name": "Bez współrzędnych" } },
    { "type": "relation", "id": 5, "center": { "lat": 53.4, "lon": 18.3 }, "tags": { "name": "Duża Strzelnica" } }
  ]
}
"""

private class RecordingEngine(
    private val handler: MockRequestHandler,
) {
    val requestedUrls: MutableList<String> = mutableListOf()
    val client =
        HttpClient(
            MockEngine { request ->
                requestedUrls += request.url.toString()
                handler(request)
            },
        ) { install(HttpTimeout) }
}

private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")

val OverpassApiServiceTest by testSuite {

    test("parses nodes, ways and relations, skipping elements without name or coordinates") {
        // Given
        val engine = RecordingEngine { respond(VALID_RESPONSE, HttpStatusCode.OK, jsonHeaders) }
        val service = OverpassApiService(engine.client, OverpassQueryBuilder())

        // When
        val ranges = service.fetchRanges(center, radiusMeters = 85_000)

        // Then
        assertEquals(
            listOf(
                OverpassRange("node/1", "Strzelnica Leśna", Coordinates(lat = 53.1, lon = 18.0)),
                OverpassRange("way/2", "Tor Północ", Coordinates(lat = 53.2, lon = 18.1)),
                OverpassRange("relation/5", "Duża Strzelnica", Coordinates(lat = 53.4, lon = 18.3)),
            ),
            ranges,
        )
    }

    test("sends both tagging patterns, radius, center and User-Agent") {
        // Given
        var query = ""
        var userAgent: String? = null
        val engine =
            RecordingEngine { request ->
                query = (request.body as FormDataContent).formData[OverpassApiService.QUERY_PARAMETER].orEmpty()
                userAgent = request.headers[HttpHeaders.UserAgent]
                respond("""{"elements":[]}""", HttpStatusCode.OK, jsonHeaders)
            }
        val service = OverpassApiService(engine.client, OverpassQueryBuilder())

        // When
        service.fetchRanges(center, radiusMeters = 85_000)

        // Then
        assertTrue(query.contains("""nwr["leisure"="shooting_ground"](around:85000,53.25,18.25);"""))
        assertTrue(query.contains("""nwr["sport"="shooting"]["leisure"="pitch"](around:85000,53.25,18.25);"""))
        assertEquals(OverpassApiService.USER_AGENT, userAgent)
    }

    test("too many requests on primary falls back to secondary endpoint") {
        // Given
        val engine =
            RecordingEngine { request ->
                if (request.url.toString() == OverpassApiService.PRIMARY_URL) {
                    respond("", HttpStatusCode.TooManyRequests)
                } else {
                    respond(VALID_RESPONSE, HttpStatusCode.OK, jsonHeaders)
                }
            }
        val service = OverpassApiService(engine.client, OverpassQueryBuilder())

        // When
        val ranges = service.fetchRanges(center, radiusMeters = 85_000)

        // Then
        assertEquals(listOf(OverpassApiService.PRIMARY_URL, OverpassApiService.FALLBACK_URL), engine.requestedUrls)
        assertEquals(3, ranges.size)
    }

    test("network error on primary falls back to secondary endpoint") {
        // Given
        val engine =
            RecordingEngine { request ->
                if (request.url.toString() == OverpassApiService.PRIMARY_URL) {
                    throw IOException("connection reset")
                }
                respond(VALID_RESPONSE, HttpStatusCode.OK, jsonHeaders)
            }
        val service = OverpassApiService(engine.client, OverpassQueryBuilder())

        // When
        val ranges = service.fetchRanges(center, radiusMeters = 85_000)

        // Then
        assertEquals(3, ranges.size)
    }

    test("server errors on both endpoints fail with OverpassUnavailableException") {
        // Given
        val engine = RecordingEngine { respond("", HttpStatusCode.GatewayTimeout) }
        val service = OverpassApiService(engine.client, OverpassQueryBuilder())

        // When / Then
        assertFailsWith<OverpassUnavailableException> {
            service.fetchRanges(center, radiusMeters = 85_000)
        }
        assertEquals(2, engine.requestedUrls.size)
    }

    test("non-retryable client error fails without trying fallback") {
        // Given
        val engine = RecordingEngine { respond("", HttpStatusCode.BadRequest) }
        val service = OverpassApiService(engine.client, OverpassQueryBuilder())

        // When / Then
        assertFailsWith<OverpassUnavailableException> {
            service.fetchRanges(center, radiusMeters = 85_000)
        }
        assertEquals(listOf(OverpassApiService.PRIMARY_URL), engine.requestedUrls)
    }

    test("malformed response on primary falls back to secondary endpoint") {
        // Given
        val engine =
            RecordingEngine { request ->
                if (request.url.toString() == OverpassApiService.PRIMARY_URL) {
                    respond("<html>busy</html>", HttpStatusCode.OK)
                } else {
                    respond(VALID_RESPONSE, HttpStatusCode.OK, jsonHeaders)
                }
            }
        val service = OverpassApiService(engine.client, OverpassQueryBuilder())

        // When
        val ranges = service.fetchRanges(center, radiusMeters = 85_000)

        // Then
        assertEquals(3, ranges.size)
    }
}
