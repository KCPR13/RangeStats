package pl.kacper.misterski.rangestats.feature.session.domain.usecase

import pl.kacper.misterski.rangestats.core.domain.exceptions.SessionNotFoundException
import pl.kacper.misterski.rangestats.core.domain.models.Session
import pl.kacper.misterski.rangestats.feature.session.domain.repository.SessionRepository

class GetSessionUseCase(
    private val sessionRepository: SessionRepository,
) {
    suspend operator fun invoke(sessionId: Long): Result<Session> =
        runCatching {
            sessionRepository.getSession(sessionId) ?: throw SessionNotFoundException(sessionId)
        }
}
