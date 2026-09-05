package pl.kacper.misterski.rangestats.feature.settings.data.repository

import pl.kacper.misterski.rangestats.core.data.datasource.appinfo.AppInfoDataSource
import pl.kacper.misterski.rangestats.feature.settings.domain.repository.AppInfoRepository

class AppInfoRepositoryImpl(
    private val appInfoDataSource: AppInfoDataSource,
) : AppInfoRepository {
    override fun getVersionLabel(): String = appInfoDataSource.getVersionLabel()
}
