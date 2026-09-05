package pl.kacper.misterski.rangestats.feature.settings.domain.repository

interface AppInfoRepository {
    fun getVersionLabel(): String
}
