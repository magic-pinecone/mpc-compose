package org.mpc.web.ui

import org.jetbrains.compose.web.css.CSSNamedKeyframes
import org.jetbrains.compose.web.css.StyleSheet
import org.jetbrains.compose.web.css.media
import org.mpc.web.ui.mpc.EXIT_MS
import org.mpc.web.ui.mpc.SHIFT
import org.mpc.web.ui.mpc.designTokenProperties

/**
 * Reads :core's design tokens through the `--mpc-*` properties (see designTokenProperties). The few surfaces with no
 * Mpc color role (surface-container, surface-container-highest, tertiary) read M3E's `--md-sys-color-*` directly.
 */
internal object WebStyles : StyleSheet() {
    // Entrances only: Compose HTML removes an element at once, so there's nothing to animate on the way out.
    private val fade by keyframes {
        from { property("opacity", "0") }
        to { property("opacity", "1") }
    }
    private val slideFromEnd by keyframes {
        from { property("transform", "translateX($SHIFT)") }
        to { property("transform", "none") }
    }
    private val slideFromStart by keyframes {
        from { property("transform", "translateX(-$SHIFT)") }
        to { property("transform", "none") }
    }
    private val rise by keyframes {
        from { property("transform", "translateY(8px)") }
        to { property("transform", "none") }
    }
    private val drop by keyframes {
        from { property("transform", "translateY(-8px)") }
        to { property("transform", "none") }
    }
    private val pop by keyframes {
        from { property("transform", "scale(0.92)") }
        to { property("transform", "none") }
    }

    init {
        "body" style { property("overscroll-behavior", "none") }
        motionStyles()
        // M3E puts the scheme's custom properties on m3e-theme, so it paints the page.
        "m3e-theme" style {
            designTokenProperties()
            property("display", "block")
            property("background", "var(--mpc-color-background)")
            property("color", "var(--mpc-color-label)")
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
        ".pane + .pane" style { property("border-left", "1px solid var(--mpc-color-separator)") }
        ".scroll" style {
            property("flex", "1")
            property("overflow-y", "auto")
            property("-webkit-overflow-scrolling", "touch")
            property("padding-bottom", "env(safe-area-inset-bottom)")
        }
        ".section-picker" style {
            property("padding", "var(--mpc-space-3) var(--mpc-space-4)")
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
            property("gap", "var(--mpc-space-2)")
            property("overflow-x", "auto")
            property("padding", "0 var(--mpc-space-4) var(--mpc-space-2)")
        }
        ".cards" style {
            property("display", "flex")
            property("flex-direction", "column")
            property("gap", "var(--mpc-space-3)")
            property("padding", "var(--mpc-space-1) var(--mpc-space-4) var(--mpc-space-4)")
        }
        ".card-body" style {
            property("display", "flex")
            property("flex-direction", "column")
            property("gap", "var(--mpc-space-2)")
            property("padding", "var(--mpc-space-4)")
        }
        ".card-title" style {
            property("display", "flex")
            property("justify-content", "space-between")
            property("gap", "var(--mpc-space-2)")
            property("font-size", "17px")
            property("font-weight", "600")
        }
        ".type-badge" style {
            property("flex-shrink", "0")
            property("font-size", "12px")
            property("font-weight", "500")
            property("padding", "5px 10px")
            // Compose's fillQuiet / Lite's _CourseTypeBadge: a quiet fill with an 8px corner.
            property("border-radius", "var(--mpc-shape-badge)")
            property("background", "color-mix(in srgb, var(--md-sys-color-surface-container-highest) 70%, transparent)")
            property("color", "var(--mpc-color-label-secondary)")
            property("align-self", "flex-start")
        }
        ".muted" style {
            property("color", "var(--mpc-color-label-secondary)")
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
            property("gap", "var(--mpc-space-1)")
            property("padding", "var(--mpc-space-1) var(--mpc-space-2)")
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
        ".accent" style { property("color", "var(--mpc-color-accent)") }
        "m3e-card.selected" style {
            property("--m3e-filled-card-container-color", "var(--mpc-color-fill-quiet)")
        }
        ".status" style {
            property("padding", "var(--mpc-space-6)")
            property("display", "flex")
            property("justify-content", "center")
        }
        ".status.column" style {
            property("flex-direction", "column")
            property("align-items", "center")
            property("gap", "var(--mpc-space-3)")
        }
        // Lite's CourseResultSummary: the count on the left, the catalog's freshness on the right.
        ".result-summary" style {
            property("display", "flex")
            property("flex-wrap", "wrap")
            property("justify-content", "space-between")
            property("gap", "var(--mpc-space-1) var(--mpc-space-3)")
            property("padding", "0 var(--mpc-space-4) var(--mpc-space-2)")
            property("font-size", "12px")
        }
        ".pager" style {
            property("display", "flex")
            property("align-items", "center")
            property("justify-content", "center")
            property("gap", "var(--mpc-space-2)")
            property("padding", "0 var(--mpc-space-4) var(--mpc-space-6)")
        }
        ".pane-header" style {
            property("display", "flex")
            property("align-items", "center")
            property("gap", "var(--mpc-space-1)")
            property("padding", "var(--mpc-space-2) var(--mpc-space-3) var(--mpc-space-2) var(--mpc-space-4)")
        }
        ".pane-header .grow" style { property("flex", "1") }
        ".pane-header > *" style { property("flex-shrink", "0") }
        ".pane-header > .grow" style { property("flex-shrink", "1") }
        ".pane-header .preview" style { property("font-size", "14px") }
        ".pane-header .title" style {
            property("white-space", "nowrap")
            property("font-size", "20px")
            property("font-weight", "500")
        }
        ".timetable" style {
            property("display", "grid")
            property("gap", "2px")
            property("padding", "0 var(--mpc-space-3) var(--mpc-space-4)")
            property("font-size", "11px")
        }
        ".timetable .head" style {
            property("text-align", "center")
            property("color", "var(--mpc-color-label-secondary)")
            property("padding", "var(--mpc-space-1) 0")
        }
        ".timetable .cell" style {
            property("min-height", "40px")
            property("border-radius", "var(--mpc-shape-block)")
            property("background", "var(--md-sys-color-surface-container)")
            property("overflow", "hidden")
        }
        // Blocks are layered over the background cells and span their periods.
        ".timetable .block" style {
            property("position", "relative")
            property("z-index", "1")
            property("margin", "1px")
            property("border-radius", "var(--mpc-shape-block)")
            property("padding", "3px var(--mpc-space-1)")
            property("overflow", "hidden")
            property("font-weight", "500")
            property("cursor", "pointer")
            property("background", "var(--md-sys-color-surface-container-highest)")
            property("color", "var(--mpc-color-label)")
            property("box-sizing", "border-box")
            property("overflow-wrap", "anywhere")
        }
        // Courses sharing a slot sit side by side; the outline keeps narrow neighbours apart.
        ".timetable .block.overlap" style {
            property("outline", "1px solid var(--mpc-color-destructive)")
            property("outline-offset", "-1px")
        }
        ".timetable .block:focus-visible" style {
            property("outline", "2px solid var(--mpc-color-accent)")
        }
        ".timetable-empty" style {
            property("align-self", "center")
            property("justify-self", "center")
            property("z-index", "1")
            property("text-align", "center")
        }
        ".timetable-note" style { property("padding", "0 12px 8px") }
        ".timetable-legend" style {
            property("display", "flex")
            property("flex-wrap", "wrap")
            property("gap", "var(--mpc-space-1) var(--mpc-space-3)")
            property("padding", "0 var(--mpc-space-3) var(--mpc-space-2)")
            property("font-size", "12px")
            property("color", "var(--mpc-color-label-secondary)")
        }
        ".timetable-legend > span" style {
            property("display", "inline-flex")
            property("align-items", "center")
            property("gap", "var(--mpc-space-1)")
        }
        ".timetable-legend .swatch" style {
            property("width", "12px")
            property("height", "12px")
            property("border-radius", "var(--mpc-shape-swatch)")
            property("background", "var(--md-sys-color-surface-container-highest)")
        }
        ".pane-header .conflict" style {
            property("color", "var(--mpc-color-destructive)")
            property("font-size", "14px")
        }
        ".pane-header .no-conflict" style {
            property("color", "var(--mpc-color-accent)")
            property("font-size", "14px")
        }
        // Under the tabs: what the unsaved change is, with 還原 and 儲存 spelled out, on both 搜尋 and 課表.
        ".unsaved-bar" style {
            property("display", "flex")
            property("align-items", "center")
            property("gap", "var(--mpc-space-2)")
            property("margin", "0 var(--mpc-space-4) var(--mpc-space-1)")
            property("padding", "var(--mpc-space-1) var(--mpc-space-1) var(--mpc-space-1) var(--mpc-space-3)")
            property("border-radius", "12px")
            property("background", "var(--mpc-color-fill-quiet)")
            property("color", "var(--mpc-color-on-fill-quiet)")
            property("font-size", "14px")
        }
        ".unsaved-bar m3e-icon" style { property("--m3e-icon-size", "20px") }
        ".unsaved-bar .grow" style { property("flex", "1") }
        ".sheet-summary" style {
            property("display", "flex")
            property("align-items", "center")
            property("gap", "var(--mpc-space-2)")
        }
        ".sheet-summary .grow" style { property("flex", "1") }
        ".sheet-body" style {
            property("display", "flex")
            property("flex-direction", "column")
            property("gap", "var(--mpc-space-4)")
            // The sheet and dialog already pad their content inline.
            property("padding-bottom", "var(--mpc-space-6)")
        }
        // M3E gives every disabled variant a container; an M3 text button has none (Compose's disabled TextButton is bare text).
        "m3e-theme" style { property("--m3e-text-button-disabled-container-color", "transparent") }
        // The snackbar is a popover: drop the browser's white popover box behind its rounded bar.
        "m3e-snackbar" style {
            property("background", "transparent")
            property("border", "none")
            property("padding", "0")
        }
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
            property("gap", "var(--mpc-space-2)")
        }
        ".section-label" style {
            property("font-size", "14px")
            property("font-weight", "500")
            property("color", "var(--mpc-color-label-secondary)")
        }
        // Credit chips sit in a 3-column grid so the rows line up.
        ".chip-grid" style {
            property("display", "grid")
            property("grid-template-columns", "repeat(3, minmax(0, 1fr))")
            property("gap", "var(--mpc-space-2)")
        }
        ".chip-grid.two" style { property("grid-template-columns", "repeat(2, minmax(0, 1fr))") }
        ".chip-grid m3e-filter-chip" style {
            property("width", "100%")
            property("text-align", "center") // the label stretches inside the shadow root; text-align inherits into it
        }
        ".switch-row" style {
            property("display", "flex")
            property("gap", "var(--mpc-space-4)")
            property("align-items", "center")
            property("padding", "var(--mpc-space-3) 0")
        }
        ".grow" style { property("flex", "1") }
        ".radio-row" style {
            property("display", "flex")
            property("gap", "var(--mpc-space-3)")
            property("align-items", "flex-start")
            property("padding", "var(--mpc-space-2) 0")
        }
        ".settings-heading" style {
            property("font-size", "18px")
            property("font-weight", "700")
            property("margin-top", "var(--mpc-space-2)")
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
            property("padding-top", "var(--mpc-space-2)")
        }
        "m3e-radio-group" style {
            property("display", "flex")
            property("flex-direction", "column")
        }
        "m3e-dialog" style { property("--m3e-dialog-max-width", "640px") }
        // Two panes have no intrinsic width, so the wide dialog sets its width as well as the cap.
        "m3e-dialog.wide" style {
            property("--m3e-dialog-max-width", "880px")
            property("--m3e-dialog-min-width", "min(880px, calc(100vw - 48px))")
            property("--m3e-dialog-max-height", "calc(100dvh - 64px)")
        }
        // CourseFilterSheet: 篩選 and 時段 side by side in the wide dialog, tabs on phones.
        ".filter-panes" style {
            property("display", "grid")
            property("grid-template-columns", "minmax(0, 1fr) minmax(0, 1fr)")
            property("gap", "var(--mpc-space-6)")
        }
        ".filter-pane" style {
            property("display", "flex")
            property("flex-direction", "column")
            property("gap", "var(--mpc-space-4)")
            property("min-width", "0")
        }
        ".nav-page" style {
            property("display", "flex")
            property("flex-direction", "column")
            property("gap", "var(--mpc-space-4)")
            property("min-width", "0")
        }
        ".filter-pane + .filter-pane" style {
            property("border-left", "1px solid var(--mpc-color-separator)")
            property("padding-left", "var(--mpc-space-6)")
        }
        ".tab-row" style {
            property("display", "flex")
            property("justify-content", "center")
        }
        ".option-rows" style {
            property("display", "flex")
            property("flex-direction", "column")
            property("gap", "2px")
        }
        ".option-row, .check-row" style {
            property("display", "flex")
            property("align-items", "center")
            property("gap", "var(--mpc-space-3)")
            property("min-height", "48px")
            property("padding", "var(--mpc-space-2) var(--mpc-space-3)")
            property("border-radius", "4px")
            property("background", "var(--md-sys-color-surface-container)")
            property("cursor", "pointer")
            property("user-select", "none")
        }
        ".option-row:first-child, .check-row:first-child" style { property("border-top-left-radius", "16px") }
        ".option-row:first-child, .check-row:first-child" style { property("border-top-right-radius", "16px") }
        ".option-row:last-child, .check-row:last-child" style { property("border-bottom-left-radius", "16px") }
        ".option-row:last-child, .check-row:last-child" style { property("border-bottom-right-radius", "16px") }
        ".check-list" style {
            property("display", "flex")
            property("flex-direction", "column")
            property("gap", "2px")
        }
        ".checkmark" style {
            property("box-sizing", "border-box")
            property("flex-shrink", "0")
            property("display", "grid")
            property("place-items", "center")
            property("width", "18px")
            property("height", "18px")
            property("margin", "3px")
            property("border", "2px solid var(--mpc-color-label-secondary)")
            property("border-radius", "2px")
        }
        ".checkmark.on" style {
            property("background", "var(--mpc-color-accent)")
            property("border-color", "var(--mpc-color-accent)")
        }
        ".checkmark.on::after" style {
            property("content", "''")
            property("width", "4px")
            property("height", "9px")
            property("border", "solid var(--mpc-color-on-accent)")
            property("border-width", "0 2px 2px 0")
            property("transform", "translateY(-1px) rotate(45deg)")
        }
        ".option-row .muted" style { property("font-size", "14px") }
        ".picker-header" style {
            property("display", "flex")
            property("align-items", "center")
            property("gap", "var(--mpc-space-2)")
            property("margin-left", "-8px")
        }
        ".picker-title" style {
            property("font-size", "16px")
            property("font-weight", "500")
        }
        ".picker-search" style {
            property("display", "flex")
            property("align-items", "center")
            property("gap", "var(--mpc-space-2)")
            property("padding", "0 var(--mpc-space-3)")
            property("min-height", "48px")
            property("border", "1px solid var(--mpc-color-border-strong)")
            property("border-radius", "8px")
            property("color", "var(--mpc-color-label-secondary)")
        }
        ".picker-search:focus-within" style {
            property("border-color", "var(--mpc-color-accent)")
            property("box-shadow", "inset 0 0 0 1px var(--mpc-color-accent)")
        }
        ".picker-search .native-input" style {
            property("flex", "1")
            property("min-width", "0")
            property("color", "var(--mpc-color-label)")
        }
        // CourseSlotPicker
        ".slot-toolbar" style {
            property("display", "flex")
            property("align-items", "center")
            property("gap", "var(--mpc-space-2)")
        }
        ".week-span" style {
            property("max-width", "220px")
            property("min-width", "140px")
        }
        ".slot-grid" style {
            property("display", "grid")
            property("gap", "var(--mpc-space-1)")
            property("touch-action", "none") // a drag paints slots instead of scrolling the sheet
            property("user-select", "none")
            property("-webkit-user-select", "none")
        }
        ".slot-head" style {
            property("display", "flex")
            property("align-items", "center")
            property("justify-content", "center")
            property("font-size", "12px")
            property("color", "var(--mpc-color-label-secondary)")
        }
        ".slot" style {
            property("height", "30px")
            property("border-radius", "var(--mpc-shape-badge)")
            property("background", "var(--md-sys-color-surface-container-highest)")
            property("cursor", "pointer")
        }
        ".slot.on" style { property("background", "var(--mpc-color-accent)") }
        ".note" style { property("font-size", "12px") }
        "m3e-button.remove" style {
            property("--m3e-tonal-button-container-color", "var(--mpc-color-destructive-container)")
            property("--m3e-tonal-button-label-text-color", "var(--mpc-color-on-destructive-container)")
            property("--m3e-tonal-button-icon-color", "var(--mpc-color-on-destructive-container)")
        }
        // CourseDetailsView: grouped fact rows, segmented like ListItemDefaults.segmentedShapes.
        ".group-title" style {
            property("font-size", "16px")
            property("font-weight", "600")
        }
        ".syllabus-title" style {
            property("font-size", "20px")
            property("font-weight", "600")
            property("margin-top", "var(--mpc-space-2)")
        }
        ".fact-group" style {
            property("display", "flex")
            property("flex-direction", "column")
            property("gap", "2px")
            property("margin-top", "-8px")
        }
        ".fact-row" style {
            property("display", "flex")
            property("gap", "var(--mpc-space-4)")
            property("padding", "var(--mpc-space-3) var(--mpc-space-4)")
            property("border-radius", "4px")
            property("background", "var(--md-sys-color-surface-container)")
            property("font-size", "14px")
        }
        ".fact-row:first-child" style {
            property("border-top-left-radius", "16px")
            property("border-top-right-radius", "16px")
        }
        ".fact-row:last-child" style {
            property("border-bottom-left-radius", "16px")
            property("border-bottom-right-radius", "16px")
        }
        ".fact-label" style {
            property("min-width", "76px")
            property("flex-shrink", "0")
        }
        ".fact-value" style {
            property("flex", "1")
            property("overflow-wrap", "anywhere")
        }
        ".detail-section" style {
            property("display", "flex")
            property("flex-direction", "column")
            property("gap", "var(--mpc-space-2)")
            property("padding", "var(--mpc-space-4)")
            property("border-radius", "var(--mpc-shape-card)")
            property("background", "var(--md-sys-color-surface-container)")
        }
        ".loading-row" style {
            property("flex-direction", "row")
            property("align-items", "center")
            property("gap", "var(--mpc-space-3)")
        }
        // Syllabus text keeps the line breaks it was written with.
        ".multiline" style { property("white-space", "pre-line") }
        ".condition-row" style {
            property("display", "flex")
            property("gap", "var(--mpc-space-3)")
        }
        ".condition-index" style { property("font-family", "ui-monospace, monospace") }
        ".detail-link" style {
            property("color", "var(--mpc-color-accent)")
            property("font-weight", "500")
            property("text-decoration", "none")
            property("padding", "var(--mpc-space-1) 0")
        }
        ".sheet-title" style {
            property("display", "flex")
            property("align-items", "center")
            property("gap", "var(--mpc-space-3)")
            property("min-width", "0")
        }
        // Lite's course dialog: facts on the left, the syllabus scrolling on its own on the right.
        ".details-columns" style {
            property("display", "grid")
            property("grid-template-columns", "minmax(0, 2fr) minmax(0, 3fr)")
            property("gap", "var(--mpc-space-6)")
        }
        ".details-facts, .details-syllabus" style {
            property("display", "flex")
            property("flex-direction", "column")
            property("max-height", "min(720px, calc(100dvh - 250px))")
            property("overflow-y", "auto")
        }
        ".details-facts" style { property("gap", "16px") }
        ".details-syllabus" style {
            property("gap", "20px")
            property("padding-left", "var(--mpc-space-6)")
            property("border-left", "1px solid var(--mpc-color-separator)")
        }
        ".details-syllabus .detail-section" style {
            property("padding", "0")
            property("background", "none")
        }
        ".details-syllabus .group-title" style {
            property("font-size", "14px")
            property("color", "var(--mpc-color-accent)")
        }
        ".details-syllabus .muted" style { property("color", "var(--mpc-color-label)") }
        ".icon-fact" style {
            property("display", "flex")
            property("gap", "var(--mpc-space-4)")
            property("align-items", "flex-start")
        }
        ".icon-fact .muted" style { property("font-size", "14px") }
        ".icon-fact-value" style {
            property("font-weight", "600")
            property("overflow-wrap", "anywhere")
        }
        ".dialog-footer" style {
            property("display", "flex")
            property("justify-content", "flex-end")
            property("gap", "var(--mpc-space-3)")
        }
        // Compose pins 加入/移除 under the scrolling syllabus.
        ".sheet-footer" style {
            property("position", "sticky")
            // The sheet pads its scroll area, so a footer stuck at 0 leaves a strip of text showing beneath it.
            property("bottom", "-24px")
            property("display", "flex")
            property("flex-direction", "column")
            property("padding", "var(--mpc-space-3) 0 36px")
            property("margin-bottom", "-24px")
            property("background", "var(--m3e-sheet-surface, var(--mpc-color-surface))")
        }
        "m3e-dialog .sheet-footer" style { property("--m3e-sheet-surface", "var(--mpc-color-surface-selected)") }
        ".app-title" style {
            property("display", "inline-flex")
            property("align-items", "center")
            property("gap", "10px")
            property("font-weight", "600")
            // M3E's app bar insets its title by 8px; the content below starts at 16px. Line the pinecone up with it.
            property("padding-inline-start", "var(--mpc-space-2)")
        }
        ".app-logo" style {
            property("height", "30px")
            property("width", "auto")
            // The pinecone's body is in the lower part of the image, under a thin stem; centring the box leaves the
            // body looking low, so lift it until the body is level with the text.
            property("transform", "translateY(-3px)")
        }
        ".app-bar-actions" style {
            property("display", "flex")
            property("align-items", "center")
            property("gap", "var(--mpc-space-1)")
        }
        ".toolbar-item" style {
            property("display", "inline-flex")
            property("align-items", "center")
            property("gap", "var(--mpc-space-1)")
        }
        ".toolbar-item m3e-icon" style { property("--m3e-icon-size", "18px") }
        ".warning" style { property("color", "var(--mpc-color-destructive)") }
        ".preview" style { property("color", "var(--md-sys-color-tertiary)") }
        ".search-icon" style {
            property("display", "inline-flex")
            property("padding", "0 var(--mpc-space-2) 0 var(--mpc-space-1)")
            property("color", "var(--mpc-color-label-secondary)")
        }
    }

    /**
     * M3 motion from M3E's tokens (the fallbacks are the M3 spec values). Entrances move on emphasized-decelerate over
     * medium-4 and fade in on standard after a short delay, so arriving content is seen to travel; colour changes
     * use the default effects spring. None of it applies under prefers-reduced-motion.
     */
    private fun motionStyles() {
        val effects = "var(--md-sys-motion-spring-default-effects, 200ms cubic-bezier(0.34, 0.8, 0.34, 1))"
        val move = "var(--md-sys-motion-duration-medium-4, 400ms) " +
            "var(--md-sys-motion-easing-emphasized-decelerate, cubic-bezier(0.05, 0.7, 0.1, 1))"
        val quickMove = "var(--md-sys-motion-duration-medium-2, 300ms) " +
            "var(--md-sys-motion-easing-emphasized-decelerate, cubic-bezier(0.05, 0.7, 0.1, 1))"
        fun fadeIn(delay: String) = "var(--md-sys-motion-duration-medium-1, 250ms) " +
            "var(--md-sys-motion-easing-standard, cubic-bezier(0.2, 0, 0, 1)) $delay"

        fun entrance(
            movement: CSSNamedKeyframes?,
            timing: String = move,
            fadeDelay: String = "50ms",
        ) = listOfNotNull(movement?.let { "${it.name} $timing both" }, "${fade.name} ${fadeIn(fadeDelay)} both")
            .joinToString()

        // Only for people who haven't asked to reduce motion. (The CSSOM drops !important, so an override for
        // reduced motion can't win; opting in avoids needing one.)
        media("(prefers-reduced-motion: no-preference)") {
            // Shared axis X: into a picker from the end, back out from the start. The new page fades in once the
            // copy of the old one (playExit) has faded out, so the two never show at once.
            ".enter-forward" style { property("animation", entrance(slideFromEnd, fadeDelay = "${EXIT_MS}ms")) }
            ".enter-back" style { property("animation", entrance(slideFromStart, fadeDelay = "${EXIT_MS}ms")) }
            // Swapped content in place (tabs, results and suggestions, a new page).
            ".enter-fade" style { property("animation", entrance(null)) }
            ".enter-rise" style { property("animation", entrance(rise)) }
            ".unsaved-bar" style { property("animation", entrance(drop)) }
            // Things the user just added (arrivalClasses), not whatever was already there when a pane appears.
            ".enter-pop" style { property("animation", entrance(pop, quickMove)) }
            ".slot, .check-row, .option-row, m3e-card" style {
                property("transition", "background-color $effects, border-color $effects, color $effects")
            }
        }
        // Pages slide sideways inside the sheet; don't let that scroll it. The leaving copy of a page is placed
        // against its parent (playExit).
        ".sheet-body" style { property("overflow-x", "clip") }
        ".filter-pane, .nav-page" style { property("position", "relative") }
    }
}
