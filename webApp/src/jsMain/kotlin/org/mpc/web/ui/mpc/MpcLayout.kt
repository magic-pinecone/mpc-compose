package org.mpc.web.ui.mpc

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.browser.document
import kotlinx.browser.window
import org.jetbrains.compose.web.attributes.InputType
import org.jetbrains.compose.web.attributes.placeholder
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.ElementScope
import org.jetbrains.compose.web.dom.Img
import org.jetbrains.compose.web.dom.Input
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.Text
import org.w3c.dom.HTMLElement
import org.w3c.dom.HTMLInputElement

// Tailwind's default breakpoints: md for dialogs instead of sheets, lg for the side-by-side panes.
internal const val MEDIUM_UP = "(min-width: 768px)"
internal const val LARGE_UP = "(min-width: 1024px)"

/** Whether the CSS media [query] matches, updated as the window changes. */
@Composable
internal fun rememberMedia(query: String): Boolean {
    val list = remember(query) { window.matchMedia(query) }
    var matches by remember(query) { mutableStateOf(list.matches) }
    DisposableEffect(list) {
        val listener: (dynamic) -> Unit = { matches = list.matches }
        list.asDynamic().addEventListener("change", listener)
        onDispose { list.asDynamic().removeEventListener("change", listener) }
    }
    return matches
}

internal enum class ThemeScheme(
    val value: String,
) {
    SYSTEM("auto"),
    LIGHT("light"),
    DARK("dark"),
}

/** Lite's seed blue; M3E derives the whole scheme from it. */
private const val SEED_COLOR = "#2196F3"

@Composable
internal fun MpcTheme(
    scheme: ThemeScheme,
    content: @Composable ElementScope<HTMLElement>.() -> Unit,
) {
    M3e("m3e-theme", mapOf("color" to SEED_COLOR, "scheme" to scheme.value), content = content)
}

@Composable
internal fun MpcAppBar(
    title: String,
    logo: String? = null,
    trailing: @Composable () -> Unit,
) {
    M3e("m3e-app-bar") {
        Span({
            attr("slot", "title")
            classes("app-title")
        }) {
            // Decorative: the title already names the app.
            logo?.let { Img(it, alt = "", attrs = { classes("app-logo") }) }
            Text(title)
        }
        Span({
            attr("slot", "trailing")
            classes("app-bar-actions")
        }) { trailing() }
    }
}

/**
 * Compose's SearchBarDefaults.InputField. The input is a native element so typing, the caret and Chinese IME
 * behave as the browser does; it's uncontrolled so composition isn't interrupted.
 */
@Composable
internal fun MpcSearchBar(
    placeholder: String,
    onQueryChange: (String) -> Unit,
    onFocusChange: (Boolean) -> Unit,
    trailing: @Composable () -> Unit,
) {
    M3e(
        "m3e-search-bar",
        mapOf("clearable" to "", "clear-label" to "清除搜尋"),
        mapOf("clear" to { _ -> onQueryChange("") }),
    ) {
        Span({
            attr("slot", "leading")
            classes("search-icon")
        }) { MpcIcon("search") }
        Input(InputType.Search) {
            attr("slot", "input")
            classes("native-input")
            placeholder(placeholder)
            attr("enterkeyhint", "search")
            attr("aria-label", placeholder)
            onInput { event -> onQueryChange((event.target as HTMLInputElement).value) }
            onFocusIn { onFocusChange(true) }
            // Delay so a tap on a suggestion lands before the suggestions go away.
            onFocusOut { window.setTimeout({ onFocusChange(false) }, FOCUS_OUT_DELAY_MS) }
        }
        trailing()
    }
}

private const val FOCUS_OUT_DELAY_MS = 150

/**
 * Compose's ModalBottomSheet on phones and a dialog from [MEDIUM_UP], as Lite does. The header is the title with
 * an optional [badge] (the course type) and [action] (清除) on the right; a [wide] dialog fits two panes. Content stays mounted so the sheet can measure it as it opens.
 */
@Composable
internal fun MpcSheet(
    open: Boolean,
    onClose: () -> Unit,
    title: String,
    badge: String? = null,
    action: (@Composable () -> Unit)? = null,
    wide: Boolean = false,
    content: @Composable () -> Unit,
) {
    val header: @Composable () -> Unit = {
        Div({
            attr("slot", "header")
            classes("sheet-header")
        }) {
            Span({ classes("sheet-title") }) {
                Span { Text(title) }
                badge?.let { Span({ classes("type-badge") }) { Text(it) } }
            }
            action?.invoke()
        }
    }
    if (rememberMedia(MEDIUM_UP)) {
        M3e(
            "m3e-dialog",
            buildMap {
                put("dismissible", "")
                put("close-label", "關閉")
                flag("open", open)
            },
            mapOf("closed" to { _ -> onClose() }),
            if (wide) listOf("wide") else emptyList(),
        ) {
            header()
            content()
        }
    } else {
        M3e(
            "m3e-bottom-sheet",
            buildMap {
                put("modal", "")
                put("handle", "")
                put("hideable", "")
                // Compose opens these fully expanded (skipPartiallyExpanded); "fit" is content height, capped at full.
                put("detents", "fit")
                flag("open", open)
            },
            mapOf("closed" to { _ -> onClose() }),
        ) {
            header()
            content()
        }
    }
}

@JsModule("@m3e/web/snackbar")
@JsNonModule
private external val snackbarModule: dynamic

/** Compose's SnackbarHostState.showSnackbar. */
internal fun showSnackbar(message: String, action: String? = null, onAction: () -> Unit = {}) {
    if (action == null) {
        snackbarModule.M3eSnackbar.open(message)
    } else {
        val options: dynamic = js("({})")
        options.actionCallback = onAction
        snackbarModule.M3eSnackbar.open(message, action, options)
    }
    // M3E appends the snackbar to <body>, outside m3e-theme, so it misses the theme's colours
    // (dark text on a dark bar in dark mode). Hand it the inverse colours it draws with.
    val snackbar = document.body?.lastElementChild as? HTMLElement ?: return
    val theme = document.querySelector("m3e-theme") ?: return
    val colors = window.getComputedStyle(theme)
    SnackbarColors.forEach { name ->
        snackbar.style.setProperty(name, colors.getPropertyValue(name))
    }
}

private val SnackbarColors = listOf(
    "--md-sys-color-inverse-surface",
    "--md-sys-color-inverse-on-surface",
    "--md-sys-color-inverse-primary",
)
