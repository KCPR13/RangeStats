package pl.kacper.misterski.rangestats.feature.ballistics.domain.usecase

import pl.kacper.misterski.rangestats.feature.ballistics.domain.model.CaliberPreset
import pl.kacper.misterski.rangestats.feature.ballistics.domain.repository.BallisticsRepository

class FakeBallisticsRepository(
    var presets: List<CaliberPreset> = emptyList(),
) : BallisticsRepository {
    override fun getCaliberPresets(): List<CaliberPreset> = presets
}
