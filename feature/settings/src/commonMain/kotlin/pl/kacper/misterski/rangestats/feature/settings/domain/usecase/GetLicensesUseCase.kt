package pl.kacper.misterski.rangestats.feature.settings.domain.usecase

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import pl.kacper.misterski.rangestats.feature.settings.domain.model.LicenseInfo
import pl.kacper.misterski.rangestats.feature.settings.domain.repository.LicensesRepository

class GetLicensesUseCase(
    private val licensesRepository: LicensesRepository,
    private val ioDispatcher: CoroutineDispatcher,
) {
    operator fun invoke(): Flow<List<LicenseInfo>> =
        flow {
            emit(licensesRepository.getLicenses())
        }.flowOn(ioDispatcher)
}
