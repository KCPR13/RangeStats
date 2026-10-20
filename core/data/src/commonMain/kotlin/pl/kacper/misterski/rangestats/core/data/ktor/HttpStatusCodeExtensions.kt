package pl.kacper.misterski.rangestats.core.data.ktor

import io.ktor.http.HttpStatusCode

private const val SERVER_ERROR_MIN = 500
private const val SERVER_ERROR_MAX = 599

internal fun HttpStatusCode.isRetryable(): Boolean =
    this == HttpStatusCode.TooManyRequests || value in SERVER_ERROR_MIN..SERVER_ERROR_MAX
