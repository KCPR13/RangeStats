package pl.kacper.misterski.rangestats.core.domain.exceptions

class OverpassUnavailableException(
    reason: String,
) : IllegalStateException("Overpass API unavailable: $reason")
