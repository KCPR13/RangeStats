package pl.kacper.misterski.rangestats.feature.session.ui

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

class RangeSelectedNotifier {
    private val events = Channel<String>(Channel.CONFLATED)
    val onRangeSelected get() = events.receiveAsFlow()

    suspend fun notify(rangeName: String) {
        events.send(rangeName)
    }
}
