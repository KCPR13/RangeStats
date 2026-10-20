package pl.kacper.misterski.rangestats.feature.session.domain.usecase

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import pl.kacper.misterski.rangestats.feature.session.domain.repository.RangeRepository

class SelectRangeUseCase(
    private val rangeRepository: RangeRepository,
    private val ioDispatcher: CoroutineDispatcher,
) {
    operator fun invoke(rangeId: String): Flow<Unit> =
        flow {
            emit(rangeRepository.markAsUsed(rangeId))
        }.flowOn(ioDispatcher)
}
