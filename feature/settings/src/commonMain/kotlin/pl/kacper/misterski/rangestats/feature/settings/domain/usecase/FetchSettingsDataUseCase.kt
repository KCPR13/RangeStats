package pl.kacper.misterski.rangestats.feature.settings.domain.usecase

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import pl.kacper.misterski.rangestats.core.domain.repository.WeaponRepository
import pl.kacper.misterski.rangestats.feature.settings.domain.model.SettingsData
import pl.kacper.misterski.rangestats.feature.settings.domain.repository.AppInfoRepository
import pl.kacper.misterski.rangestats.feature.settings.domain.repository.ProfileRepository

class FetchSettingsDataUseCase(
    private val profileRepository: ProfileRepository,
    private val weaponRepository: WeaponRepository,
    private val appInfoRepository: AppInfoRepository,
    private val ioDispatcher: CoroutineDispatcher,
) {
    operator fun invoke(): Flow<SettingsData> =
        flow {
            coroutineScope {
                val profileDeferred = async { profileRepository.getUserProfile() }
                val weaponsDeferred = async { weaponRepository.getAllWeapons() }
                emit(
                    SettingsData(
                        profile = profileDeferred.await(),
                        weapons = weaponsDeferred.await(),
                        appVersionLabel = appInfoRepository.getVersionLabel(),
                    ),
                )
            }
        }.flowOn(ioDispatcher)
}
