package pl.kacper.misterski.rangestats.feature.settings.domain.usecase

import pl.kacper.misterski.rangestats.feature.settings.domain.repository.AppInfoRepository

class FakeAppInfoRepository(
    private val versionLabel: String = "1.0 (1)",
) : AppInfoRepository {
    override fun getVersionLabel(): String = versionLabel
}
