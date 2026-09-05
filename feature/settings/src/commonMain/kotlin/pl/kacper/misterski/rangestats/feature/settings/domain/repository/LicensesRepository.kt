package pl.kacper.misterski.rangestats.feature.settings.domain.repository

import pl.kacper.misterski.rangestats.feature.settings.domain.model.LicenseInfo

interface LicensesRepository {
    suspend fun getLicenses(): List<LicenseInfo>
}
