package pl.kacper.misterski.rangestats.core.data.remote

import pl.kacper.misterski.rangestats.core.domain.models.Coordinates

private val SHOOTING_RANGE_FILTERS =
    listOf(
        mapOf("leisure" to "shooting_ground"),
        mapOf("sport" to "shooting", "leisure" to "pitch"),
    )

class OverpassQueryBuilder {
    fun build(
        center: Coordinates,
        radiusMeters: Int,
    ): String {
        val area = "(around:$radiusMeters,${center.lat},${center.lon})"
        return buildString {
            appendLine("[out:json][timeout:$SERVER_TIMEOUT_SECONDS];")
            appendLine("(")
            SHOOTING_RANGE_FILTERS.forEach { filter -> appendLine("  nwr${filter.toTagSelector()}$area;") }
            appendLine(");")
            append("out center tags;")
        }
    }

    private fun Map<String, String>.toTagSelector(): String =
        entries.joinToString(separator = "") { (key, value) -> "[\"$key\"=\"$value\"]" }

    private companion object {
        const val SERVER_TIMEOUT_SECONDS = 25
    }
}
