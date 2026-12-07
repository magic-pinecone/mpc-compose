package org.mpc.domain.share

import io.ktor.http.URLBuilder
import io.ktor.http.Url
import io.ktor.http.encodedPath

/**
 * Share links in Lite's format: `https://magic-pinecone.github.io/magic-pinecone-lite?s=<semester>&c=<code>`.
 *
 * A link carries its Semester because Serial Nos are reused across Semesters, so a code only means
 * something in the Semester it was made for.
 */
public object ShareLink {
    private const val PATH = "/magic-pinecone-lite"
    private const val CODE_PARAM = "c"
    private const val SEMESTER_PARAM = "s"
    private const val PRODUCTION_ORIGIN = "https://magic-pinecone.github.io"
    private val localHosts = setOf("localhost", "127.0.0.1", "::1", "[::1]", "")

    /** The link to share [code] for [semester] from the page at [currentUrl]; local dev pages link to production. */
    public fun build(
        currentUrl: String,
        semester: String,
        code: String,
    ): String {
        val current = Url(currentUrl)
        val base = if (current.host in localHosts) Url(PRODUCTION_ORIGIN) else current
        return URLBuilder(base)
            .apply {
                encodedPath = PATH
                parameters.clear()
                parameters.append(SEMESTER_PARAM, semester)
                parameters.append(CODE_PARAM, code)
                fragment = ""
            }.buildString()
    }

    /** The Share Code in [url], or null when there is none or it was made for another Semester. */
    public fun codeFrom(
        url: String,
        semester: String,
    ): String? {
        val parsed = Url(url)
        if (parsed.parameters[SEMESTER_PARAM] != semester) return null
        return rawCode(parsed)
    }

    /** Whether [url] carries a Share Code from another Semester, or from before links carried one. */
    public fun hasOtherSemesterCode(
        url: String,
        semester: String,
    ): Boolean = rawCode(Url(url)) != null && codeFrom(url, semester) == null

    /** [url] without its Share Code and Semester, keeping every other parameter. */
    public fun withoutCode(url: String): String {
        val parsed = Url(url)
        if (CODE_PARAM !in parsed.parameters.names()) return url
        return URLBuilder(parsed)
            .apply {
                parameters.remove(CODE_PARAM)
                parameters.remove(SEMESTER_PARAM)
            }.buildString()
    }

    private fun rawCode(url: Url): String? = url.parameters[CODE_PARAM]?.trim()?.takeIf { it.isNotEmpty() }
}
