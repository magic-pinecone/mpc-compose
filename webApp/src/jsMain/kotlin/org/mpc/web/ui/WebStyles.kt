package org.mpc.web.ui

import org.jetbrains.compose.web.css.StyleSheet

internal object WebStyles : StyleSheet() {
    init {
        "body" style { property("overscroll-behavior", "none") }
        // M3E puts the scheme's custom properties on m3e-theme, so it paints the page.
        "m3e-theme" style {
            property("display", "block")
            property("background", "var(--md-sys-color-surface)")
            property("color", "var(--md-sys-color-on-surface)")
        }
        ".app" style {
            property("display", "flex")
            property("flex-direction", "column")
            property("height", "100dvh")
            property("padding-top", "env(safe-area-inset-top)")
            property("box-sizing", "border-box")
        }
        ".panes" style {
            property("flex", "1")
            property("min-height", "0")
            property("display", "grid")
            property("grid-template-columns", "1fr")
        }
        ".panes.split" style { property("grid-template-columns", "minmax(360px, 520px) 1fr") }
        ".pane" style {
            property("display", "flex")
            property("flex-direction", "column")
            property("min-height", "0")
            property("min-width", "0")
        }
        ".pane + .pane" style { property("border-left", "1px solid var(--md-sys-color-outline-variant)") }
        ".scroll" style {
            property("flex", "1")
            property("overflow-y", "auto")
            property("-webkit-overflow-scrolling", "touch")
            property("padding-bottom", "env(safe-area-inset-bottom)")
        }
        ".section-picker" style {
            property("padding", "12px 16px")
            property("display", "flex")
        }
        ".section-picker m3e-button-group" style { property("width", "100%") }
        ".section-picker m3e-button" style { property("flex", "1") }
        ".search" style { property("padding", "8px 16px") }
        ".native-input" style {
            property("font", "inherit")
            property("font-size", "16px") // iOS Safari zooms into inputs below 16px
            property("border", "none")
            property("outline", "none")
            property("background", "transparent")
            property("color", "inherit")
            property("width", "100%")
        }
        ".chip-row" style {
            property("display", "flex")
            property("gap", "8px")
            property("overflow-x", "auto")
            property("padding", "0 16px 8px")
        }
        ".cards" style {
            property("display", "flex")
            property("flex-direction", "column")
            property("gap", "12px")
            property("padding", "4px 16px 16px")
        }
        ".card-body" style {
            property("display", "flex")
            property("flex-direction", "column")
            property("gap", "8px")
            property("padding", "16px")
        }
        ".card-title" style {
            property("display", "flex")
            property("justify-content", "space-between")
            property("gap", "8px")
            property("font-size", "17px")
            property("font-weight", "600")
        }
        ".type-badge" style {
            property("flex-shrink", "0")
            property("font-size", "12px")
            property("font-weight", "500")
            property("padding", "5px 10px")
            // Compose's fillQuiet / Lite's _CourseTypeBadge: a quiet fill with an 8px corner.
            property("border-radius", "8px")
            property("background", "color-mix(in srgb, var(--md-sys-color-surface-container-highest) 70%, transparent)")
            property("color", "var(--md-sys-color-on-surface-variant)")
            property("align-self", "flex-start")
        }
        ".muted" style {
            property("color", "var(--md-sys-color-on-surface-variant)")
            property("font-size", "14px")
        }
        ".rail" style {
            property("display", "flex")
            property("flex-wrap", "wrap")
            property("gap", "6px")
        }
        // Lite's _CourseMetaChip: a quiet filled chip per fact.
        ".rail span" style {
            property("display", "inline-flex")
            property("align-items", "center")
            property("gap", "4px")
            property("padding", "4px 8px")
            property("border-radius", "6px")
            property("font-size", "12px")
            property("background", "color-mix(in srgb, var(--md-sys-color-surface-container-highest) 42%, transparent)")
        }
        ".rail m3e-icon" style { property("--m3e-icon-size", "15px") }
        ".schedule-row" style {
            property("display", "flex")
            property("align-items", "center")
            property("gap", "6px")
        }
        ".schedule-row .text" style {
            property("flex", "1")
            property("overflow", "hidden")
            property("text-overflow", "ellipsis")
            property("white-space", "nowrap")
            property("font-size", "14px")
        }
        ".accent" style { property("color", "var(--md-sys-color-primary)") }
        "m3e-card.selected" style {
            property("--m3e-filled-card-container-color", "var(--md-sys-color-secondary-container)")
        }
        ".status" style {
            property("padding", "24px")
            property("display", "flex")
            property("justify-content", "center")
        }
        ".pane-header" style {
            property("display", "flex")
            property("align-items", "center")
            property("justify-content", "space-between")
            property("padding", "8px 16px")
        }
        ".pane-header .title" style {
            property("font-size", "20px")
            property("font-weight", "500")
        }
        ".timetable" style {
            property("display", "grid")
            property("gap", "2px")
            property("padding", "0 12px 16px")
            property("font-size", "11px")
        }
        ".timetable .head" style {
            property("text-align", "center")
            property("color", "var(--md-sys-color-on-surface-variant)")
            property("padding", "4px 0")
        }
        ".timetable .cell" style {
            property("min-height", "40px")
            property("border-radius", "6px")
            property("background", "var(--md-sys-color-surface-container)")
            property("overflow", "hidden")
        }
        ".timetable .cell.filled" style {
            property("background", "var(--md-sys-color-primary-container)")
            property("color", "var(--md-sys-color-on-primary-container)")
            property("padding", "3px")
            property("cursor", "pointer")
        }
        ".sheet-body" style {
            property("display", "flex")
            property("flex-direction", "column")
            property("gap", "16px")
            // The sheet and dialog already pad their content inline.
            property("padding-bottom", "24px")
        }
        // M3E gives every disabled variant a container; an M3 text button has none (Compose's disabled TextButton is bare text).
        "m3e-theme" style { property("--m3e-text-button-disabled-container-color", "transparent") }
        ".badged" style {
            property("position", "relative")
            property("display", "inline-flex")
        }
        ".badged m3e-badge" style {
            property("position", "absolute")
            property("top", "4px")
            property("right", "2px")
            property("pointer-events", "none")
        }
        // Compose's SingleChoiceSegmentedButtonRow gives every segment the same width.
        "m3e-segmented-button" style { property("display", "flex") }
        "m3e-button-segment" style { property("flex", "1 1 0") }
        ".sheet-header" style {
            property("display", "flex")
            property("justify-content", "space-between")
            property("align-items", "center")
            property("gap", "8px")
        }
        ".section-label" style {
            property("font-size", "14px")
            property("font-weight", "500")
            property("color", "var(--md-sys-color-on-surface-variant)")
        }
        // Credit chips sit in a 3-column grid so the rows line up.
        ".chip-grid" style {
            property("display", "grid")
            property("grid-template-columns", "repeat(3, minmax(0, 1fr))")
            property("gap", "8px")
        }
        ".chip-grid m3e-filter-chip" style {
            property("width", "100%")
            property("text-align", "center") // the label stretches inside the shadow root; text-align inherits into it
        }
        ".switch-row" style {
            property("display", "flex")
            property("gap", "16px")
            property("align-items", "center")
            property("padding", "12px 0")
        }
        ".grow" style { property("flex", "1") }
        ".radio-row" style {
            property("display", "flex")
            property("gap", "12px")
            property("align-items", "flex-start")
            property("padding", "8px 0")
        }
        ".settings-heading" style {
            property("font-size", "18px")
            property("font-weight", "700")
            property("margin-top", "8px")
        }
        ".project-name" style {
            property("display", "inline-flex")
            property("align-items", "center")
            property("gap", "10px")
        }
        ".status-row" style {
            property("display", "flex")
            property("align-items", "center")
            property("gap", "10px")
        }
        ".license" style {
            property("text-align", "center")
            property("font-size", "12px")
            property("line-height", "1.4")
            property("padding-top", "8px")
        }
        "m3e-radio-group" style {
            property("display", "flex")
            property("flex-direction", "column")
        }
        "m3e-dialog" style { property("--m3e-dialog-max-width", "640px") }
        ".app-bar-actions" style {
            property("display", "flex")
            property("align-items", "center")
            property("gap", "4px")
        }
        // Lite's timetable toolbar: credits, conflicts and the preview tag, then 還原 and 分享.
        ".toolbar" style {
            property("display", "flex")
            property("flex-wrap", "wrap")
            property("align-items", "center")
            property("gap", "4px 12px")
            property("padding", "0 16px 8px")
            property("font-size", "14px")
        }
        ".toolbar-item" style {
            property("display", "inline-flex")
            property("align-items", "center")
            property("gap", "4px")
        }
        ".toolbar-item m3e-icon" style { property("--m3e-icon-size", "18px") }
        ".toolbar .grow" style { property("flex", "1") }
        ".warning" style { property("color", "var(--md-sys-color-error)") }
        ".preview" style { property("color", "var(--md-sys-color-tertiary)") }
        ".search-icon" style {
            property("display", "inline-flex")
            property("padding", "0 8px 0 4px")
            property("color", "var(--md-sys-color-on-surface-variant)")
        }
    }
}
