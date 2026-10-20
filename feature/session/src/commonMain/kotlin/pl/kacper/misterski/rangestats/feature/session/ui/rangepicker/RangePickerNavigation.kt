package pl.kacper.misterski.rangestats.feature.session.ui.rangepicker

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import org.koin.compose.viewmodel.koinViewModel
import pl.kacper.misterski.rangestats.core.navigation.AppRoutes
import pl.kacper.misterski.rangestats.core.ui.bottomsheet.bottomSheet

fun NavGraphBuilder.rangePicker() {
    bottomSheet(route = AppRoutes.RangePicker.route) {
        val viewModel = koinViewModel<RangePickerViewModel>()
        val state by viewModel.uiModel.collectAsStateWithLifecycle()

        RangePickerSheet(
            state = state,
            onAction = viewModel::onAction,
        )
    }
}
