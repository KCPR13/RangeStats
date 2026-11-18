package pl.kacper.misterski.rangestats.core.data.di

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import org.koin.dsl.module
import pl.kacper.misterski.rangestats.core.data.database.AppDatabase
import pl.kacper.misterski.rangestats.core.data.database.getDatabaseBuilder
import pl.kacper.misterski.rangestats.core.data.datasource.appinfo.AppInfoDataSource
import pl.kacper.misterski.rangestats.core.data.datasource.appinfo.createAppInfoDataSource
import pl.kacper.misterski.rangestats.core.data.datasource.location.LocationDataSource
import pl.kacper.misterski.rangestats.core.data.datasource.location.createLocationDataSource
import pl.kacper.misterski.rangestats.core.data.datasource.permission.PermissionDataSource
import pl.kacper.misterski.rangestats.core.data.datasource.permission.createPermissionDataSource
import pl.kacper.misterski.rangestats.core.data.datasource.range.RangeDataSource
import pl.kacper.misterski.rangestats.core.data.datasource.range.RangeDataSourceImpl
import pl.kacper.misterski.rangestats.core.data.datasource.range.RangeRemoteDataSource
import pl.kacper.misterski.rangestats.core.data.datasource.range.RangeRemoteDataSourceImpl
import pl.kacper.misterski.rangestats.core.data.datasource.session.SessionDataSource
import pl.kacper.misterski.rangestats.core.data.datasource.session.SessionDataSourceImpl
import pl.kacper.misterski.rangestats.core.data.datasource.userprefs.UserPrefsDataSource
import pl.kacper.misterski.rangestats.core.data.datasource.vision.VisionDataSource
import pl.kacper.misterski.rangestats.core.data.datasource.vision.VisionDataSourceImpl
import pl.kacper.misterski.rangestats.core.data.datasource.weapon.WeaponDataSource
import pl.kacper.misterski.rangestats.core.data.datasource.weapon.WeaponDataSourceImpl
import pl.kacper.misterski.rangestats.core.data.datastore.UserPrefsDataSourceImpl
import pl.kacper.misterski.rangestats.core.data.datastore.createDataStore
import pl.kacper.misterski.rangestats.core.data.ktor.HttpClientFactory
import pl.kacper.misterski.rangestats.core.data.remote.AnthropicVisionApiService
import pl.kacper.misterski.rangestats.core.data.remote.OverpassApiService
import pl.kacper.misterski.rangestats.core.data.remote.OverpassQueryBuilder
import pl.kacper.misterski.rangestats.core.data.repository.PermissionRepositoryImpl
import pl.kacper.misterski.rangestats.core.data.repository.ProfileRepositoryImpl
import pl.kacper.misterski.rangestats.core.data.repository.WeaponRepositoryImpl
import pl.kacper.misterski.rangestats.core.domain.repository.PermissionRepository
import pl.kacper.misterski.rangestats.core.domain.repository.ProfileRepository
import pl.kacper.misterski.rangestats.core.domain.repository.WeaponRepository

val dataModule =
    module {
        single<AppDatabase> {
            getDatabaseBuilder()
                .setDriver(BundledSQLiteDriver())
                .fallbackToDestructiveMigration(dropAllTables = true) // TODO remove after first release
                .build()
        }
        single<SessionDataSource> {
            SessionDataSourceImpl(
                get<AppDatabase>().sessionDao(),
                get<AppDatabase>().shotDao(),
            )
        }
        single<WeaponDataSource> { WeaponDataSourceImpl(get<AppDatabase>().weaponDao()) }
        single<RangeDataSource> {
            RangeDataSourceImpl(get<AppDatabase>().rangeDao(), get<AppDatabase>().queriedCellDao())
        }
        single<RangeRemoteDataSource> { RangeRemoteDataSourceImpl(get()) }
        single<WeaponRepository> { WeaponRepositoryImpl(get()) }
        single<ProfileRepository> { ProfileRepositoryImpl(get()) }
        single<PermissionRepository> { PermissionRepositoryImpl(get()) }
        single<VisionDataSource> { VisionDataSourceImpl(get()) }
        single<UserPrefsDataSource> { UserPrefsDataSourceImpl(createDataStore()) }
        single<PermissionDataSource> { createPermissionDataSource() }
        single<LocationDataSource> { createLocationDataSource() }
        single<AppInfoDataSource> { createAppInfoDataSource() }
        single { HttpClientFactory.create() }
        single { OverpassQueryBuilder() }
        single { OverpassApiService(get(), get()) }
        single { AnthropicVisionApiService(get(), getProperty("anthropic.api.key", "")) }
        // TODO add key
    }
