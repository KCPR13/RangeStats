package pl.kacper.misterski.rangestats.feature.session.di

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import pl.kacper.misterski.rangestats.core.domain.di.ioDispatcherQualifier
import pl.kacper.misterski.rangestats.feature.session.data.repository.LocationRepositoryImpl
import pl.kacper.misterski.rangestats.feature.session.data.repository.RangeRepositoryImpl
import pl.kacper.misterski.rangestats.feature.session.data.repository.SessionRepositoryImpl
import pl.kacper.misterski.rangestats.feature.session.domain.converter.GeoCellConverter
import pl.kacper.misterski.rangestats.feature.session.domain.converter.GeoDistanceConverter
import pl.kacper.misterski.rangestats.feature.session.domain.converter.PolishTextNormalizer
import pl.kacper.misterski.rangestats.feature.session.domain.repository.LocationRepository
import pl.kacper.misterski.rangestats.feature.session.domain.repository.RangeRepository
import pl.kacper.misterski.rangestats.feature.session.domain.repository.SessionRepository
import pl.kacper.misterski.rangestats.feature.session.domain.usecase.AddManualRangeUseCase
import pl.kacper.misterski.rangestats.feature.session.domain.usecase.AddShotUseCase
import pl.kacper.misterski.rangestats.feature.session.domain.usecase.AnalyzeTargetUseCase
import pl.kacper.misterski.rangestats.feature.session.domain.usecase.FinishSessionUseCase
import pl.kacper.misterski.rangestats.feature.session.domain.usecase.GetCurrentLocationUseCase
import pl.kacper.misterski.rangestats.feature.session.domain.usecase.GetNearbyRangesUseCase
import pl.kacper.misterski.rangestats.feature.session.domain.usecase.GetRecentlyUsedRangesUseCase
import pl.kacper.misterski.rangestats.feature.session.domain.usecase.GetSessionUseCase
import pl.kacper.misterski.rangestats.feature.session.domain.usecase.SearchRangesUseCase
import pl.kacper.misterski.rangestats.feature.session.domain.usecase.SelectRangeUseCase
import pl.kacper.misterski.rangestats.feature.session.domain.usecase.StartSessionUseCase
import pl.kacper.misterski.rangestats.feature.session.ui.RangeSelectedNotifier
import pl.kacper.misterski.rangestats.feature.session.ui.active.ActiveSessionViewModel
import pl.kacper.misterski.rangestats.feature.session.ui.dashboard.DashboardViewModel
import pl.kacper.misterski.rangestats.feature.session.ui.new.NewSessionViewModel
import pl.kacper.misterski.rangestats.feature.session.ui.rangepicker.RangePickerViewModel
import pl.kacper.misterski.rangestats.feature.session.ui.summary.SessionSummaryViewModel

val sessionModule =
    module {
        viewModelOf(::DashboardViewModel)
        viewModelOf(::NewSessionViewModel)
        viewModelOf(::ActiveSessionViewModel)
        viewModelOf(::SessionSummaryViewModel)
        viewModelOf(::RangePickerViewModel)
        factory { StartSessionUseCase(get()) }
        factory { AddShotUseCase(get()) }
        factory { AnalyzeTargetUseCase(get()) }
        factory { FinishSessionUseCase(get()) }
        factory { GetSessionUseCase(get()) }
        factory { GetRecentlyUsedRangesUseCase(get(), get(ioDispatcherQualifier)) }
        factory { GetNearbyRangesUseCase(get(), get(ioDispatcherQualifier)) }
        factory { SearchRangesUseCase(get(), get(), get(ioDispatcherQualifier)) }
        factory { AddManualRangeUseCase(get(), get(ioDispatcherQualifier)) }
        factory { SelectRangeUseCase(get(), get(ioDispatcherQualifier)) }
        factory { GetCurrentLocationUseCase(get(), get(ioDispatcherQualifier)) }
        single<SessionRepository> { SessionRepositoryImpl(get(), get()) }
        single<RangeRepository> { RangeRepositoryImpl(get(), get(), get(), get()) }
        single<LocationRepository> { LocationRepositoryImpl(get()) }
        single { RangeSelectedNotifier() }
        single { GeoCellConverter() }
        single { GeoDistanceConverter() }
        single { PolishTextNormalizer() }
    }
