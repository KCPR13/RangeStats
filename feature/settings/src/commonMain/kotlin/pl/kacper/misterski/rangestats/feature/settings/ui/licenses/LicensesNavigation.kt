package pl.kacper.misterski.rangestats.feature.settings.ui.licenses

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import org.koin.compose.viewmodel.koinViewModel
import pl.kacper.misterski.rangestats.core.navigation.AppRoutes

fun NavGraphBuilder.licenses() {
    composable(route = AppRoutes.Licenses.route) {
        val viewModel = koinViewModel<LicensesViewModel>()
        val state by viewModel.uiModel.collectAsStateWithLifecycle()

        LicensesScreen(state = state, onAction = viewModel::onAction)
    }
}
