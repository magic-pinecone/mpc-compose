package org.mpc.web.ui.mpc

import androidx.compose.runtime.Composable
import org.jetbrains.compose.web.dom.ElementScope
import org.jetbrains.compose.web.dom.TagElement
import org.w3c.dom.HTMLElement

// Importing a module registers its custom elements, and only imported modules ship in the bundle
// (about 100 KB gzipped for these, against 320 KB for the whole library).
@JsModule("@m3e/web/theme")
@JsNonModule
private external val m3eTheme: dynamic

@JsModule("@m3e/web/app-bar")
@JsNonModule
private external val m3eAppBar: dynamic

@JsModule("@m3e/web/search")
@JsNonModule
private external val m3eSearch: dynamic

@JsModule("@m3e/web/chips")
@JsNonModule
private external val m3eChips: dynamic

@JsModule("@m3e/web/list")
@JsNonModule
private external val m3eList: dynamic

@JsModule("@m3e/web/icon")
@JsNonModule
private external val m3eIcon: dynamic

@JsModule("@m3e/web/icon-button")
@JsNonModule
private external val m3eIconButton: dynamic

@JsModule("@m3e/web/button")
@JsNonModule
private external val m3eButton: dynamic

@JsModule("@m3e/web/button-group")
@JsNonModule
private external val m3eButtonGroup: dynamic

@JsModule("@m3e/web/badge")
@JsNonModule
private external val m3eBadge: dynamic

@JsModule("@m3e/web/card")
@JsNonModule
private external val m3eCard: dynamic

@JsModule("@m3e/web/bottom-sheet")
@JsNonModule
private external val m3eBottomSheet: dynamic

@JsModule("@m3e/web/dialog")
@JsNonModule
private external val m3eDialog: dynamic

@JsModule("@m3e/web/segmented-button")
@JsNonModule
private external val m3eSegmented: dynamic

@JsModule("@m3e/web/radio-group")
@JsNonModule
private external val m3eRadio: dynamic

@JsModule("@m3e/web/progress-indicator")
@JsNonModule
private external val m3eProgress: dynamic

@JsModule("@m3e/web/divider")
@JsNonModule
private external val m3eDivider: dynamic

@JsModule("@m3e/web/switch")
@JsNonModule
private external val m3eSwitch: dynamic

@JsModule("@m3e/web/snackbar")
@JsNonModule
private external val m3eSnackbar: dynamic

/** Registers the M3E elements; referencing the modules keeps the bundler from dropping them. */
internal fun registerM3eElements() {
    val modules = arrayOf(
        m3eTheme, m3eAppBar, m3eSearch, m3eChips, m3eList, m3eIcon, m3eIconButton, m3eButton, m3eButtonGroup,
        m3eBadge, m3eCard, m3eBottomSheet, m3eDialog, m3eSegmented, m3eRadio, m3eProgress, m3eDivider, m3eSwitch,
        m3eSnackbar,
    )
    check(modules.none { it == null }) { "An M3E module failed to load" }
}

/**
 * Renders an M3E element. Attributes are strings; a boolean attribute is present with "" and absent otherwise.
 * Event handlers get the native event. Only the Mpc* wrappers call this; screens use the wrappers.
 */
@Composable
internal fun M3e(
    tag: String,
    attrs: Map<String, String> = emptyMap(),
    events: Map<String, (dynamic) -> Unit> = emptyMap(),
    classes: List<String> = emptyList(),
    content: (@Composable ElementScope<HTMLElement>.() -> Unit)? = null,
) {
    TagElement<HTMLElement>(
        tagName = tag,
        applyAttrs = {
            if (classes.isNotEmpty()) classes(classes)
            attrs.forEach { (name, value) -> attr(name, value) }
            events.forEach { (name, handler) -> addEventListener(name) { handler(it.nativeEvent) } }
        },
        content = content,
    )
}

internal fun MutableMap<String, String>.flag(
    name: String,
    on: Boolean,
) {
    if (on) put(name, "")
}
