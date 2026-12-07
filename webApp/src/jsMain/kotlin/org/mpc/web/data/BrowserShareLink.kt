package org.mpc.web.data

import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.coroutines.await
import org.mpc.domain.share.ShareLink
import org.w3c.dom.HTMLTextAreaElement
import kotlin.js.Promise

/** The page's own address, read and rewritten for share links (course_share_url_cleaner_web.dart). */
internal object BrowserShareLink {
    fun codeFor(semester: String): String? = ShareLink.codeFrom(window.location.href, semester)

    fun hasOtherSemesterCode(semester: String): Boolean = ShareLink.hasOtherSemesterCode(window.location.href, semester)

    /** Drops the Share Code from the address bar without reloading, so a reload shows the stored Selection. */
    fun clearCodeFromAddress() {
        val clean = ShareLink.withoutCode(window.location.href)
        if (clean != window.location.href) window.history.replaceState(null, "", clean)
    }

    fun build(
        semester: String,
        code: String,
    ): String = ShareLink.build(window.location.href, semester, code)

    /** Copies [text]; false when the browser refuses. */
    suspend fun copy(text: String): Boolean {
        val clipboard = window.navigator.asDynamic().clipboard
        // navigator.clipboard exists only on https (and localhost), so plain-http pages use the older route.
        if (clipboard != null) {
            val copied = runCatching { clipboard.writeText(text).unsafeCast<Promise<Any?>>().await() }.isSuccess
            if (copied) return true
        }
        return copyWithSelection(text)
    }

    private fun copyWithSelection(text: String): Boolean {
        val field = document.createElement("textarea") as HTMLTextAreaElement
        field.value = text
        field.setAttribute("readonly", "")
        field.style.position = "fixed"
        field.style.opacity = "0"
        document.body?.appendChild(field)
        field.select()
        val copied = runCatching { document.execCommand("copy") }.getOrDefault(false)
        field.remove()
        return copied
    }
}
