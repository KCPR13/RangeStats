package pl.kacper.misterski.rangestats.feature.settings.ui.licenses

import pl.kacper.misterski.rangestats.feature.settings.domain.model.LicenseInfo

fun LicenseInfo.toUiModel(): LicensesUiModel.LibraryUiModel =
    LicensesUiModel.LibraryUiModel(
        name = name,
        licenses =
            licenses.map { license ->
                LicensesUiModel.LibraryUiModel.LicenseUiModel(
                    name = license.name,
                    content = license.content,
                )
            },
    )
