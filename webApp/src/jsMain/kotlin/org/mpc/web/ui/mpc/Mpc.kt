package org.mpc.web.ui.mpc

import androidx.compose.runtime.Composable
import kotlinx.browser.window
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.ElementScope
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.compose.web.dom.TagElement
import org.jetbrains.compose.web.dom.Text
import org.w3c.dom.HTMLElement

// Thin wrappers over M3E, one per Compose component the app copies. Screens use only these.

@Composable
internal fun MpcIcon(
    name: String,
    slot: String? = null,
) {
    M3e(
        "m3e-icon",
        buildMap {
            put("name", name)
            slot?.let { put("slot", it) }
        },
    )
}

internal enum class ButtonVariant(
    val value: String,
    val cssClass: String? = null,
) {
    FILLED("filled"),
    TONAL("tonal"),
    OUTLINED("outlined"),
    TEXT("text"),

    /** Compose's 移除: tonal on the error container, since removing a course can be undone. */
    REMOVE("tonal", "remove"),
}

@Composable
internal fun MpcButton(
    text: String,
    onClick: () -> Unit,
    variant: ButtonVariant = ButtonVariant.TEXT,
    enabled: Boolean = true,
    icon: String? = null,
    slot: String? = null,
    ariaLabel: String? = null,
    stopPropagation: Boolean = false,
    trailingIcon: String? = null,
) {
    M3e(
        "m3e-button",
        buildMap {
            put("variant", variant.value)
            flag("disabled", !enabled)
            slot?.let { put("slot", it) }
            ariaLabel?.let { put("aria-label", it) }
        },
        mapOf(
            "click" to { event ->
                if (stopPropagation) event.stopPropagation()
                onClick()
            },
        ),
        listOfNotNull(variant.cssClass),
    ) {
        icon?.let { MpcIcon(it, slot = "icon") }
        Text(text)
        trailingIcon?.let { MpcIcon(it, slot = "trailing-icon") }
    }
}

@Composable
internal fun MpcIconButton(
    icon: String,
    label: String,
    onClick: () -> Unit,
    slot: String? = null,
    enabled: Boolean = true,
) {
    M3e(
        "m3e-icon-button",
        buildMap {
            put("aria-label", label)
            put("title", label)
            slot?.let { put("slot", it) }
            flag("disabled", !enabled)
        },
        mapOf("click" to { _ -> onClick() }),
    ) { MpcIcon(icon) }
}

/** Compose's BadgedBox: [count] sits on the icon's corner. */
@Composable
internal fun MpcBadgedIconButton(
    icon: String,
    label: String,
    count: Int,
    onClick: () -> Unit,
    slot: String? = null,
) {
    Span({
        slot?.let { attr("slot", it) }
        classes("badged")
    }) {
        MpcIconButton(icon, label, onClick)
        if (count > 0) M3e("m3e-badge", mapOf("size" to "medium", "aria-hidden" to "true")) { Text("$count") }
    }
}

/** Compose's SectionPicker: a connected ButtonGroup of toggle buttons where exactly one is selected. */
@Composable
internal fun <T> MpcButtonGroup(
    items: List<T>,
    selected: T,
    label: (T) -> String,
    icon: (T) -> String,
    onSelect: (T) -> Unit,
) {
    M3e("m3e-button-group", mapOf("variant" to "connected", "size" to "small")) {
        items.forEach { item ->
            M3e(
                "m3e-button",
                buildMap {
                    put("toggle", "")
                    put("variant", ButtonVariant.TONAL.value)
                    flag("selected", item == selected)
                },
                mapOf(
                    "click" to { event ->
                        // A toggle button flips itself on every click, after this listener runs. Re-tapping the
                        // selected item changes no state, so nothing would recompose to undo the flip.
                        val button = event.currentTarget
                        window.setTimeout({ button.selected = true }, 0)
                        onSelect(item)
                    },
                ),
            ) {
                MpcIcon(icon(item), slot = "icon")
                Text(label(item))
            }
        }
    }
}

/** Compose's SingleChoiceSegmentedButtonRow; segments share the row equally (see Styles). */
@Composable
internal fun <T> MpcSegmentedButton(
    choices: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
) {
    M3e(
        "m3e-segmented-button",
        events = mapOf(
            "change" to { event ->
                (event.currentTarget.value as? String)?.toIntOrNull()?.let { onSelect(choices[it]) }
            },
        ),
    ) {
        choices.forEachIndexed { index, choice ->
            M3e(
                "m3e-button-segment",
                buildMap {
                    put("value", "$index")
                    flag("checked", choice == selected)
                },
            ) { Text(label(choice)) }
        }
    }
}

@Composable
internal fun MpcFilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    M3e("m3e-filter-chip", buildMap { flag("selected", selected) }, mapOf("click" to { _ -> onClick() })) { Text(text) }
}

@Composable
internal fun MpcInputChip(
    text: String,
    removeLabel: String,
    classes: List<String> = emptyList(),
    onRemove: () -> Unit,
) {
    M3e(
        "m3e-input-chip",
        mapOf("removable" to "", "remove-label" to removeLabel),
        mapOf("remove" to { _ -> onRemove() }),
        classes,
    ) { Text(text) }
}

@Composable
internal fun MpcCard(
    filled: Boolean,
    onClick: (() -> Unit)? = null,
    classes: List<String> = emptyList(),
    content: @Composable ElementScope<HTMLElement>.() -> Unit,
) {
    M3e(
        "m3e-card",
        buildMap {
            put("variant", if (filled) "filled" else "outlined")
            flag("actionable", onClick != null)
        },
        if (onClick != null) mapOf("click" to { _ -> onClick() }) else emptyMap(),
        classes,
        content,
    )
}

@Composable
internal fun MpcList(content: @Composable ElementScope<HTMLElement>.() -> Unit) {
    M3e("m3e-list", content = content)
}

/** Compose's ListItem: [headline], an optional [supporting] line, and optional leading and trailing content. */
@Composable
internal fun MpcListItem(
    headline: String,
    supporting: String? = null,
    leadingIcon: String? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    M3e("m3e-list-item") {
        leadingIcon?.let { MpcIcon(it, slot = "leading") }
        Text(headline)
        supporting?.let { Span({ attr("slot", "supporting-text") }) { Text(it) } }
        trailing?.invoke()
    }
}

/** A tappable list row; with [href] it is a link that opens in a new tab. */
@Composable
internal fun MpcListAction(
    headline: String,
    supporting: String? = null,
    leadingIcon: String? = null,
    trailingIcon: String? = null,
    href: String? = null,
    onClick: (() -> Unit)? = null,
) {
    M3e(
        "m3e-list-action",
        buildMap {
            href?.let {
                put("href", it)
                put("target", "_blank")
                put("rel", "noopener")
            }
        },
        if (onClick != null) mapOf("click" to { _ -> onClick() }) else emptyMap(),
    ) {
        leadingIcon?.let {
            Span({
                attr("slot", "leading")
                classes("accent")
            }) { MpcIcon(it) }
        }
        Text(headline)
        supporting?.let { Span({ attr("slot", "supporting-text") }) { Text(it) } }
        trailingIcon?.let { MpcIcon(it, slot = "trailing") }
    }
}

@Composable
internal fun MpcActionList(content: @Composable ElementScope<HTMLElement>.() -> Unit) {
    M3e("m3e-action-list", content = content)
}

/** A RadioButton group laid out as rows of label and supporting text, as in Compose's SettingsScreen. */
@Composable
internal fun <T> MpcRadioGroup(
    name: String,
    choices: List<T>,
    selected: T,
    label: (T) -> String,
    supporting: (T) -> String,
    onSelect: (T) -> Unit,
) {
    M3e(
        "m3e-radio-group",
        mapOf("name" to name),
        mapOf(
            "change" to { event ->
                (event.target.value as? String)?.toIntOrNull()?.let { onSelect(choices[it]) }
            },
        ),
    ) {
        choices.forEachIndexed { index, choice ->
            TagElement<HTMLElement>("label", { classes("radio-row") }) {
                M3e(
                    "m3e-radio",
                    buildMap {
                        put("value", "$index")
                        flag("checked", choice == selected)
                    },
                )
                Div {
                    Div { Text(label(choice)) }
                    Div({ classes("muted") }) { Text(supporting(choice)) }
                }
            }
        }
    }
}

/** Compose's SwitchListTile-style row: icon, title, supporting text, switch. */
@Composable
internal fun MpcSwitchRow(
    icon: String,
    title: String,
    supporting: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    TagElement<HTMLElement>("label", { classes("switch-row") }) {
        MpcIcon(icon)
        Div({ classes("grow") }) {
            Div { Text(title) }
            Div({ classes("muted") }) { Text(supporting) }
        }
        M3e(
            "m3e-switch",
            buildMap { flag("checked", checked) },
            mapOf("change" to { event -> onCheckedChange(event.target.checked as Boolean) }),
        )
    }
}

@Composable
internal fun MpcProgress() {
    M3e("m3e-circular-progress-indicator", mapOf("indeterminate" to ""))
}

/**
 * Compose's Checkbox drawn in CSS, showing state only; the row around it handles the tap. Long pickers list
 * hundreds of rows, and an M3E checkbox per row took most of a second to render.
 */
@Composable
internal fun MpcCheckmark(checked: Boolean) {
    Span({
        classes("checkmark")
        if (checked) classes("on")
        attr("aria-hidden", "true")
    })
}
