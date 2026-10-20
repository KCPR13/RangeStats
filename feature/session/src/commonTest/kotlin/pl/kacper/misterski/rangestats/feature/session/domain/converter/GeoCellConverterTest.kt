package pl.kacper.misterski.rangestats.feature.session.domain.converter

import de.infix.testBalloon.framework.core.testSuite
import pl.kacper.misterski.rangestats.core.domain.models.Coordinates
import kotlin.test.assertEquals

val GeoCellConverterTest by testSuite {
    val converter = GeoCellConverter()

    test("coordinates are rounded down to the 0.5 degree grid") {
        assertEquals("53.0_18.0", converter.cellIdFor(Coordinates(lat = 53.12, lon = 18.0)))
        assertEquals("52.0_21.0", converter.cellIdFor(Coordinates(lat = 52.2297, lon = 21.0122)))
        assertEquals("52.5_21.5", converter.cellIdFor(Coordinates(lat = 52.6, lon = 21.7)))
    }

    test("coordinates exactly on a cell boundary belong to the cell starting there") {
        assertEquals("52.5_18.0", converter.cellIdFor(Coordinates(lat = 52.5, lon = 18.0)))
    }

    test("negative coordinates are rounded towards negative infinity") {
        assertEquals("-34.0_-0.5", converter.cellIdFor(Coordinates(lat = -33.87, lon = -0.3)))
    }

    test("negative zero produces the same cell as positive zero") {
        assertEquals("0.0_0.0", converter.cellIdFor(Coordinates(lat = 0.1, lon = -0.0)))
    }

    test("cell center lies in the middle of the cell") {
        assertEquals(
            Coordinates(lat = 53.25, lon = 18.25),
            converter.cellCenterFor(Coordinates(lat = 53.12, lon = 18.0)),
        )
        assertEquals(
            Coordinates(lat = -33.75, lon = -0.25),
            converter.cellCenterFor(Coordinates(lat = -33.87, lon = -0.3)),
        )
    }
}
