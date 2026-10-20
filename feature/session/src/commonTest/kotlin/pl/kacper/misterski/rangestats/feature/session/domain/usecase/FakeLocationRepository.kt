package pl.kacper.misterski.rangestats.feature.session.domain.usecase

import pl.kacper.misterski.rangestats.core.domain.models.Coordinates
import pl.kacper.misterski.rangestats.feature.session.domain.repository.LocationRepository

class FakeLocationRepository : LocationRepository {
    var location: Coordinates? = null

    override suspend fun getCurrentLocation(): Coordinates? = location
}
