package pl.kacper.misterski.rangestats.feature.settings.data.mapper

import com.mikepenz.aboutlibraries.entity.Library
import pl.kacper.misterski.rangestats.feature.settings.domain.model.LicenseEntry
import pl.kacper.misterski.rangestats.feature.settings.domain.model.LicenseInfo

fun Library.toDomain(): LicenseInfo =
    LicenseInfo(
        name = name,
        licenses =
            licenses.map { license ->
                LicenseEntry(
                    name = license.name,
                    content = license.licenseContent,
                    url = license.url,
                )
            },
    )
