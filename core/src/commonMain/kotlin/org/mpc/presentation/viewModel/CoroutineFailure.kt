package org.mpc.presentation.viewModel

import kotlinx.coroutines.CancellationException

public fun Throwable.rethrowIfCancellationOrFatal() {
    if (this is CancellationException || isFatal()) {
        throw this
    }
}

/** Whether this failure means the runtime itself is broken, so it must not be handled as an ordinary failure. */
internal expect fun Throwable.isFatal(): Boolean
