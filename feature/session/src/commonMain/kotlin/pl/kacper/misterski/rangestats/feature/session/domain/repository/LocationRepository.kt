package pl.kacper.misterski.rangestats.feature.session.domain.repository

import pl.kacper.misterski.rangestats.core.domain.models.Coordinates

interface LocationRepository {
    suspend fun getCurrentLocation(): Coordinates?
}
