package org.mpc.domain.share

import de.infix.testBalloon.framework.core.testSuite
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

// Ported from Lite's app/test/data/course_share_url_test.dart. Lite's links end in a bare "#";
// these don't, which reads the same in both apps.
private const val SEMESTER = "115-2"
private const val LITE = "https://magic-pinecone.github.io/magic-pinecone-lite"

private fun link(query: String) = "$LITE?$query"

val shareLinkTests by testSuite {
    test("builds a GitHub Pages link with the Semester and code") {
        assertEquals(
            "$LITE?s=115-2&c=Z21EeqHRw",
            ShareLink.build("$LITE/", SEMESTER, "Z21EeqHRw"),
        )
    }

    test("links to production from a local dev server") {
        for (local in listOf("http://localhost:5173/", "http://127.0.0.1:8080/", "http://[::1]:8080/")) {
            assertEquals("$LITE?s=115-2&c=Z21EeqHRw", ShareLink.build(local, SEMESTER, "Z21EeqHRw"), "from $local")
        }
    }

    test("removing the code keeps the other parameters") {
        assertEquals("$LITE?tab=course", ShareLink.withoutCode(link("s=115-2&c=Z21EeqHRw&tab=course")))
    }

    test("removing the only parameter clears the query") {
        assertEquals(LITE, ShareLink.withoutCode(link("c=Z21EeqHRw")))
    }

    test("a link without a code is left as it is") {
        assertEquals(link("tab=course"), ShareLink.withoutCode(link("tab=course")))
    }

    test("accepts a code from the current Semester") {
        val url = link("s=$SEMESTER&c=Z21EeqHRw")
        assertEquals("Z21EeqHRw", ShareLink.codeFrom(url, SEMESTER))
        assertFalse(ShareLink.hasOtherSemesterCode(url, SEMESTER))
    }

    test("rejects a code from another Semester") {
        val url = link("s=115-1&c=Z21EeqHRw")
        assertNull(ShareLink.codeFrom(url, SEMESTER))
        assertTrue(ShareLink.hasOtherSemesterCode(url, SEMESTER))
    }

    test("rejects a legacy code without a Semester") {
        val url = link("c=Z21EeqHRw")
        assertNull(ShareLink.codeFrom(url, SEMESTER))
        assertTrue(ShareLink.hasOtherSemesterCode(url, SEMESTER))
    }

    test("ignores links without a code") {
        val url = link("s=$SEMESTER&c=%20")
        assertNull(ShareLink.codeFrom(url, SEMESTER))
        assertFalse(ShareLink.hasOtherSemesterCode(url, SEMESTER))
    }

    test("round-trips a link it built") {
        val url = ShareLink.build(link(""), SEMESTER, "Z21EeqHRw")
        assertEquals("Z21EeqHRw", ShareLink.codeFrom(url, SEMESTER))
    }
}
