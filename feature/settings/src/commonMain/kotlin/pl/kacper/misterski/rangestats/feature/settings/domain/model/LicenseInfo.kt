package pl.kacper.misterski.rangestats.feature.settings.domain.model

data class LicenseInfo(
    val name: String,
    val licenses: List<LicenseEntry>,
)
