package org.mpc.presentation.viewModel

// On the JVM and Kotlin/Native an Error is the runtime failing (out of memory, a stack overflow).
internal actual fun Throwable.isFatal(): Boolean = this !is Exception
