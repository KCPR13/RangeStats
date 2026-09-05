package pl.kacper.misterski.rangestats.core.logging

class LoggerImpl(
    private val logTargets: List<LogTarget>,
) : Logger {
    override fun d(
        tag: String,
        message: String,
        throwable: Throwable?,
    ) = write(LogLevel.DEBUG, tag, message, throwable)

    override fun i(
        tag: String,
        message: String,
        throwable: Throwable?,
    ) = write(LogLevel.INFO, tag, message, throwable)

    override fun w(
        tag: String,
        message: String,
        throwable: Throwable?,
    ) = write(LogLevel.WARN, tag, message, throwable)

    override fun e(
        tag: String,
        message: String,
        throwable: Throwable?,
    ) = write(LogLevel.ERROR, tag, message, throwable)

    private fun write(
        level: LogLevel,
        tag: String,
        message: String,
        throwable: Throwable?,
    ) {
        logTargets.forEach { it.write(level, tag, message, throwable) }
    }
}
