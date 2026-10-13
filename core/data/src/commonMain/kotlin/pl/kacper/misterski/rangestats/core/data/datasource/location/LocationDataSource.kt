package pl.kacper.misterski.rangestats.core.data.datasource.location

import pl.kacper.misterski.rangestats.core.domain.models.Coordinates

interface LocationDataSource {
    suspend fun getCurrentLocation(): Coordinates?
}
