package pl.kacper.misterski.rangestats.core.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class OverpassApiResponse(
    val elements: List<OverpassElementResponse> = emptyList(),
)

@Serializable
data class OverpassElementResponse(
    val type: String,
    val id: Long,
    val lat: Double? = null,
    val lon: Double? = null,
    val center: OverpassCenterResponse? = null,
    val tags: Map<String, String> = emptyMap(),
)

@Serializable
data class OverpassCenterResponse(
    val lat: Double,
    val lon: Double,
)
