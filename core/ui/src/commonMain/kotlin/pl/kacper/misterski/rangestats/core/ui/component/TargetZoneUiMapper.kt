package pl.kacper.misterski.rangestats.core.ui.component

import pl.kacper.misterski.rangestats.core.domain.enums.TargetZone

fun TargetZone.toLabel(): String =
    when (this) {
        TargetZone.X -> "X"
        TargetZone.TEN -> "10"
        TargetZone.NINE -> "9"
        TargetZone.EIGHT -> "8"
        TargetZone.SEVEN -> "7"
        TargetZone.SIX -> "6"
        TargetZone.MISS -> "✕"
    }
