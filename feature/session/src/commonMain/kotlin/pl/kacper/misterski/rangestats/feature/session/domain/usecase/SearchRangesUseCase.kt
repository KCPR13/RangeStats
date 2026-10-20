package pl.kacper.misterski.rangestats.feature.session.domain.usecase

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import pl.kacper.misterski.rangestats.core.domain.models.Coordinates
import pl.kacper.misterski.rangestats.feature.session.domain.converter.PolishTextNormalizer
import pl.kacper.misterski.rangestats.feature.session.domain.model.Range
import pl.kacper.misterski.rangestats.feature.session.domain.repository.RangeRepository

class SearchRangesUseCase(
    private val rangeRepository: RangeRepository,
    private val polishTextNormalizer: PolishTextNormalizer,
    private val ioDispatcher: CoroutineDispatcher,
) {
    operator fun invoke(
        query: String,
        userCoordinates: Coordinates?,
    ): Flow<List<Range>> =
        flow {
            val normalizedQuery = polishTextNormalizer.normalize(query)
            val matches =
                rangeRepository
                    .getAll(userCoordinates)
                    .filter { polishTextNormalizer.normalize(it.name).contains(normalizedQuery) }
                    .sortedWith(compareBy(nullsLast()) { it.distanceMeters })
            emit(matches)
        }.flowOn(ioDispatcher)
}
