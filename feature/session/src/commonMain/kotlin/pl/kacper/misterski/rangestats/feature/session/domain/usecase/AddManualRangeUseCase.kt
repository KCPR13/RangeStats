package pl.kacper.misterski.rangestats.feature.session.domain.usecase

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import pl.kacper.misterski.rangestats.core.domain.models.Coordinates
import pl.kacper.misterski.rangestats.feature.session.domain.exceptions.BlankRangeNameException
import pl.kacper.misterski.rangestats.feature.session.domain.model.Range
import pl.kacper.misterski.rangestats.feature.session.domain.repository.RangeRepository

class AddManualRangeUseCase(
    private val rangeRepository: RangeRepository,
    private val ioDispatcher: CoroutineDispatcher,
) {
    operator fun invoke(
        name: String,
        coordinates: Coordinates?,
    ): Flow<Range> =
        flow {
            val trimmedName = name.trim()
            validate(trimmedName)
            emit(rangeRepository.addManualRange(trimmedName, coordinates))
        }.flowOn(ioDispatcher)

    private fun validate(name: String) {
        if (name.isBlank()) throw BlankRangeNameException()
    }
}
