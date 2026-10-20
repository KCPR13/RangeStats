package pl.kacper.misterski.rangestats.feature.session.ui.rangepicker

import pl.kacper.misterski.rangestats.core.domain.Constants.DISTANCE_KM_DECIMAL_FACTOR
import pl.kacper.misterski.rangestats.core.domain.Constants.METERS_IN_KM
import pl.kacper.misterski.rangestats.feature.session.domain.model.Range
import rangestats.feature.session.generated.resources.Res
import rangestats.feature.session.generated.resources.range_picker_distance_km_format
import rangestats.feature.session.generated.resources.range_picker_distance_m_format
import kotlin.math.roundToInt

fun Range.toUiModel(): RangePickerUiModel.RangeRowUiModel =
    RangePickerUiModel.RangeRowUiModel(
        id = id,
        name = name,
        distance = distanceMeters?.toDistanceUiModel(),
    )

fun List<Range>.toNearbyUiState(): RangePickerUiModel.NearbyUiState =
    if (isEmpty()) {
        RangePickerUiModel.NearbyUiState.Empty
    } else {
        RangePickerUiModel.NearbyUiState.Content(map { it.toUiModel() })
    }

private fun Double.toDistanceUiModel(): RangePickerUiModel.DistanceUiModel =
    if (this < METERS_IN_KM) {
        RangePickerUiModel.DistanceUiModel(
            formatRes = Res.string.range_picker_distance_m_format,
            value = roundToInt().toString(),
        )
    } else {
        RangePickerUiModel.DistanceUiModel(
            formatRes = Res.string.range_picker_distance_km_format,
            value =
                ((this / METERS_IN_KM * DISTANCE_KM_DECIMAL_FACTOR).roundToInt() / DISTANCE_KM_DECIMAL_FACTOR)
                    .toString(),
        )
    }
