package pl.kacper.misterski.rangestats.feature.session.data.repository

import pl.kacper.misterski.rangestats.core.data.datasource.location.LocationDataSource
import pl.kacper.misterski.rangestats.core.domain.models.Coordinates
import pl.kacper.misterski.rangestats.feature.session.domain.repository.LocationRepository

class LocationRepositoryImpl(
    private val locationDataSource: LocationDataSource,
) : LocationRepository {
    override suspend fun getCurrentLocation(): Coordinates? = locationDataSource.getCurrentLocation()
}
