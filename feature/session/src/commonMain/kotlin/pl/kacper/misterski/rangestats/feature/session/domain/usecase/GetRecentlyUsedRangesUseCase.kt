package pl.kacper.misterski.rangestats.feature.session.domain.usecase

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import pl.kacper.misterski.rangestats.core.domain.models.Coordinates
import pl.kacper.misterski.rangestats.feature.session.domain.model.Range
import pl.kacper.misterski.rangestats.feature.session.domain.repository.RangeRepository

class GetRecentlyUsedRangesUseCase(
    private val rangeRepository: RangeRepository,
    private val ioDispatcher: CoroutineDispatcher,
) {
    operator fun invoke(userCoordinates: Coordinates?): Flow<List<Range>> =
        flow {
            emit(rangeRepository.getRecentlyUsed(RECENT_LIMIT, userCoordinates))
        }.flowOn(ioDispatcher)

    private companion object {
        const val RECENT_LIMIT = 5
    }
}
