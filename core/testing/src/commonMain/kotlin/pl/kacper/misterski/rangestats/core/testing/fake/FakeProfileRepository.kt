package pl.kacper.misterski.rangestats.core.testing.fake

import pl.kacper.misterski.rangestats.core.domain.enums.UnitSystem
import pl.kacper.misterski.rangestats.core.domain.models.UserProfile
import pl.kacper.misterski.rangestats.core.domain.repository.ProfileRepository

class FakeProfileRepository : ProfileRepository {
    var profile: UserProfile =
        UserProfile(
            displayName = "Test User",
            units = UnitSystem.METRIC,
            defaultDistanceMeters = 25,
        )

    var getUserProfileError: Exception? = null

    override suspend fun getUserProfile(): UserProfile = getUserProfileError?.let { throw it } ?: profile

    override suspend fun updateUserProfile(profile: UserProfile) {
        this.profile = profile
    }
}
