package pl.kacper.misterski.rangestats.feature.session.domain.converter

import de.infix.testBalloon.framework.core.testSuite
import kotlin.test.assertEquals

val PolishTextNormalizerTest by testSuite {
    val normalizer = PolishTextNormalizer()

    test("lowercases and strips Polish diacritics") {
        assertEquals("zazolc gesla jazn", normalizer.normalize("ZAŻÓŁĆ GĘŚLĄ JAŹŃ"))
        assertEquals("lodz", normalizer.normalize("Łódź"))
    }

    test("trims surrounding whitespace") {
        assertEquals("strzelnica lesna", normalizer.normalize("  Strzelnica Leśna  "))
    }
}
