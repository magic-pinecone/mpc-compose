package org.mpc.presentation.viewModel

// Kotlin/JS has no runtime Errors to protect, and libraries throw Error for ordinary failures: Ktor's browser engine
// reports a failed fetch (offline, blocked) as Error("Fail to fetch").
internal actual fun Throwable.isFatal(): Boolean = false
