package pl.kacper.misterski.rangestats.feature.session.domain.converter

class PolishTextNormalizer {
    fun normalize(text: String): String =
        text
            .trim()
            .lowercase()
            .map { DIACRITICS[it] ?: it }
            .joinToString("")

    private companion object {
        val DIACRITICS =
            mapOf(
                'ą' to 'a',
                'ć' to 'c',
                'ę' to 'e',
                'ł' to 'l',
                'ń' to 'n',
                'ó' to 'o',
                'ś' to 's',
                'ź' to 'z',
                'ż' to 'z',
            )
    }
}
