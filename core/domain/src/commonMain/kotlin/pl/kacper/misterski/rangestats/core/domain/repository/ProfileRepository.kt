package pl.kacper.misterski.rangestats.core.domain.repository

import pl.kacper.misterski.rangestats.core.domain.models.UserProfile

interface ProfileRepository {
    @Throws(Exception::class)
    suspend fun getUserProfile(): UserProfile

    suspend fun updateUserProfile(profile: UserProfile)
}
