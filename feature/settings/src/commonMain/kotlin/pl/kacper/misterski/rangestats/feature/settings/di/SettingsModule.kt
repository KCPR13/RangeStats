package pl.kacper.misterski.rangestats.feature.settings.di

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import pl.kacper.misterski.rangestats.core.domain.converter.UnitConverter
import pl.kacper.misterski.rangestats.core.domain.di.ioDispatcherQualifier
import pl.kacper.misterski.rangestats.feature.settings.data.repository.AppInfoRepositoryImpl
import pl.kacper.misterski.rangestats.feature.settings.data.repository.LicensesRepositoryImpl
import pl.kacper.misterski.rangestats.feature.settings.data.repository.ProfileRepositoryImpl
import pl.kacper.misterski.rangestats.feature.settings.domain.repository.AppInfoRepository
import pl.kacper.misterski.rangestats.feature.settings.domain.repository.LicensesRepository
import pl.kacper.misterski.rangestats.feature.settings.domain.repository.ProfileRepository
import pl.kacper.misterski.rangestats.feature.settings.domain.usecase.FetchSettingsDataUseCase
import pl.kacper.misterski.rangestats.feature.settings.domain.usecase.GetLicensesUseCase
import pl.kacper.misterski.rangestats.feature.settings.domain.usecase.UpdateUserProfileUseCase
import pl.kacper.misterski.rangestats.feature.settings.ui.WeaponAddedNotifier
import pl.kacper.misterski.rangestats.feature.settings.ui.licenses.LicensesViewModel
import pl.kacper.misterski.rangestats.feature.settings.ui.settings.SettingsViewModel
import pl.kacper.misterski.rangestats.feature.settings.ui.weapon.add.AddWeaponViewModel

val settingsModule =
    module {
        viewModelOf(::SettingsViewModel)
        viewModelOf(::AddWeaponViewModel)
        viewModelOf(::LicensesViewModel)
        factory { FetchSettingsDataUseCase(get(), get(), get(), get(ioDispatcherQualifier)) }
        factory { UpdateUserProfileUseCase(get(), get(ioDispatcherQualifier)) }
        factory { GetLicensesUseCase(get(), get(ioDispatcherQualifier)) }
        single { UnitConverter() }
        single { WeaponAddedNotifier() }
        single<ProfileRepository> { ProfileRepositoryImpl(get()) }
        single<LicensesRepository> { LicensesRepositoryImpl() }
        single<AppInfoRepository> { AppInfoRepositoryImpl(get()) }
    }
