package org.mpc.presentation.viewModel

import kotlinx.coroutines.CancellationException

public fun Throwable.rethrowIfCancellationOrFatal() {
    if (this is CancellationException || this !is Exception) {
        throw this
    }
}
