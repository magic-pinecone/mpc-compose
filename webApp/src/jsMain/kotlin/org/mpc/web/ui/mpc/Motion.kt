package org.mpc.web.ui.mpc

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import kotlinx.browser.window
import org.w3c.dom.HTMLElement
import kotlin.js.json

/**
 * Plays [element] leaving, though Compose HTML is about to remove it at once: a static copy takes its place for the
 * exit (sliding toward the start or end, fading out) and then goes. The parent must be positioned. Call it just
 * before the state change that replaces the element.
 */
internal fun playExit(
    element: HTMLElement,
    towardStart: Boolean,
) {
    if (window.matchMedia("(prefers-reduced-motion: reduce)").matches) return
    val parent = element.parentElement ?: return
    val ghost = element.cloneNode(true) as HTMLElement
    ghost.classList.remove("enter-forward", "enter-back", "enter-fade", "enter-rise")
    ghost.setAttribute("aria-hidden", "true")
    ghost.setAttribute("inert", "")
    with(ghost.style) {
        position = "absolute"
        left = "${element.offsetLeft}px"
        top = "${element.offsetTop}px"
        width = "${element.offsetWidth}px"
        margin = "0"
        setProperty("pointer-events", "none")
    }
    parent.appendChild(ghost)
    val shift = if (towardStart) "-$SHIFT" else SHIFT
    val animation = ghost.asDynamic().animate(
        arrayOf(
            json("transform" to "none", "opacity" to 1),
            json("transform" to "translateX($shift)", "opacity" to 0),
        ),
        // Emphasized-accelerate over M3's fade-through exit (90ms): leaving content gets out of the way first.
        json("duration" to EXIT_MS, "easing" to "cubic-bezier(0.3, 0, 0.8, 0.15)", "fill" to "forwards"),
    )
    animation.onfinish = { ghost.remove() }
}

/** How far pages travel; the entrance in WebStyles uses the same distance. */
internal const val SHIFT = "48px"

/** The exit's length; entrances that follow one wait this long before fading in. */
internal const val EXIT_MS = 90

/**
 * Reads whether the caller has composed once. A keyed child that asks from its own first composition
 * (`remember { arrivalClasses(hasComposed()) }`) learns whether it arrived later, so was just added, or was there
 * when the caller appeared (a page load, a tab switch), which shouldn't animate.
 */
@Composable
internal fun rememberHasComposed(): () -> Boolean {
    val composed = remember { booleanArrayOf(false) }
    SideEffect { composed[0] = true }
    return { composed[0] }
}

/** The pop-in class for something [isArrival] says was just added. */
internal fun arrivalClasses(isArrival: Boolean): List<String> = if (isArrival) listOf("enter-pop") else emptyList()
