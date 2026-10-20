package pl.kacper.misterski.rangestats.feature.session.domain.converter

import de.infix.testBalloon.framework.core.testSuite
import pl.kacper.misterski.rangestats.core.domain.models.Coordinates
import kotlin.test.assertEquals

val GeoDistanceConverterTest by testSuite {
    val converter = GeoDistanceConverter()

    test("distance between Warsaw and Krakow is about 252 km") {
        // Given
        val warsaw = Coordinates(lat = 52.2297, lon = 21.0122)
        val krakow = Coordinates(lat = 50.0647, lon = 19.9450)

        // When
        val meters = converter.metersBetween(warsaw, krakow)

        // Then
        assertEquals(252_000.0, meters, absoluteTolerance = 1_500.0)
    }

    test("distance between the same point is zero") {
        val point = Coordinates(lat = 52.2297, lon = 21.0122)

        assertEquals(0.0, converter.metersBetween(point, point), absoluteTolerance = 0.001)
    }
}
