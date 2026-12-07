package org.mpc.domain.search

internal actual fun normalizeCompatibility(text: String): String = text.asDynamic().normalize("NFKC") as String
