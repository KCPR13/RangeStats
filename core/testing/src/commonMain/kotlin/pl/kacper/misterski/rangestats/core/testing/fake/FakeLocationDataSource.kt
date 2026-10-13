package pl.kacper.misterski.rangestats.core.testing.fake

import pl.kacper.misterski.rangestats.core.data.datasource.location.LocationDataSource
import pl.kacper.misterski.rangestats.core.domain.models.Coordinates

class FakeLocationDataSource : LocationDataSource {
    var location: Coordinates? = null

    override suspend fun getCurrentLocation(): Coordinates? = location
}
