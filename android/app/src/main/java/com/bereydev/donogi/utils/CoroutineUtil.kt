package com.bereydev.donogi.utils

import kotlinx.coroutines.TimeoutCancellationException
import java.util.concurrent.CancellationException

suspend inline fun <R> suspendRunCatching(block: () -> R): Result<R> = try {
    Result.success(block())
} catch (t: TimeoutCancellationException) {
    Result.failure(t)
} catch (cancellationException: CancellationException) {
    throw cancellationException
} catch (exception: Exception) {
    Result.failure(exception)
} catch (throwable: Throwable) {
    Result.failure(throwable)
}
