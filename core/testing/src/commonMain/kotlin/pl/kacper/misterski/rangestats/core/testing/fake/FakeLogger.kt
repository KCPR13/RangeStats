package pl.kacper.misterski.rangestats.core.testing.fake

import pl.kacper.misterski.rangestats.core.logging.Logger

class FakeLogger : Logger {
    val errors = mutableListOf<Triple<String, String, Throwable?>>()

    override fun d(
        tag: String,
        message: String,
        throwable: Throwable?,
    ) = Unit

    override fun i(
        tag: String,
        message: String,
        throwable: Throwable?,
    ) = Unit

    override fun w(
        tag: String,
        message: String,
        throwable: Throwable?,
    ) = Unit

    override fun e(
        tag: String,
        message: String,
        throwable: Throwable?,
    ) {
        errors += Triple(tag, message, throwable)
    }
}
