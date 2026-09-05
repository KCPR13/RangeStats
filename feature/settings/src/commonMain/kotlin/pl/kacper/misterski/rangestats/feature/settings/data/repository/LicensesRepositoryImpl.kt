package pl.kacper.misterski.rangestats.feature.settings.data.repository

import com.mikepenz.aboutlibraries.Libs
import pl.kacper.misterski.rangestats.feature.settings.data.mapper.toDomain
import pl.kacper.misterski.rangestats.feature.settings.domain.model.LicenseInfo
import pl.kacper.misterski.rangestats.feature.settings.domain.repository.LicensesRepository
import rangestats.feature.settings.generated.resources.Res

class LicensesRepositoryImpl : LicensesRepository {
    override suspend fun getLicenses(): List<LicenseInfo> {
        val json = Res.readBytes(LICENSES_JSON_PATH).decodeToString()
        val libs = Libs.Builder().withJson(json).build()
        return libs.libraries.map { it.toDomain() }
    }

    companion object {
        private const val LICENSES_JSON_PATH = "files/aboutlibraries.json"
    }
}
