package pl.kacper.misterski.rangestats.feature.settings.domain.usecase

import pl.kacper.misterski.rangestats.feature.settings.domain.model.LicenseEntry
import pl.kacper.misterski.rangestats.feature.settings.domain.model.LicenseInfo
import pl.kacper.misterski.rangestats.feature.settings.domain.repository.LicensesRepository

class FakeLicensesRepository : LicensesRepository {
    var licenses: List<LicenseInfo> =
        listOf(
            LicenseInfo(
                name = "Kotlin Coroutines",
                licenses =
                    listOf(
                        LicenseEntry(
                            name = "Apache-2.0",
                            content = "Licensed under the Apache License, Version 2.0",
                            url = null,
                        ),
                    ),
            ),
        )

    override suspend fun getLicenses(): List<LicenseInfo> = licenses
}
