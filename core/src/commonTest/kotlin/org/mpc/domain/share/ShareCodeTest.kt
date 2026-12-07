package org.mpc.domain.share

import de.infix.testBalloon.framework.core.testSuite
import org.mpc.domain.model.CourseSerialNo
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

private class Golden(
    val serialNos: List<String>,
    val code: String,
)

// Codes produced by Lite's Dart CourseShareCodec (magic-pinecone-lite app 0.2.4). Never change these:
// they are links students have already shared.
private val goldens = listOf(
    Golden(listOf(), "0"),
    Golden(listOf("00000"), "Y64"),
    Golden(listOf("00001"), "Y65"),
    Golden(listOf("00002"), "Y66"),
    Golden(listOf("05001"), "ZOj"),
    Golden(listOf("99999"), "y6x"),
    Golden(listOf("05001", "05002", "12345"), "VKfDMrX1V"),
    Golden(listOf("12345", "05001"), "dGpINd"),
    Golden(listOf("00001", "00001"), "bVKVeb"),
    Golden(List(40) { (10000 + it * 997).toString().padStart(5, '0') }, "1VSbOWXLj0sL231pzP6ZLwB6OtgQLYEW3zJGXbjMU29YauTP4TuM6xwycInxwxLekkvPhK87ayYl0FsrjyVZr5Mhs4FT9NHk0LR6BSEBsgs2EFtcZQxP"),
    Golden(List(255) { (it * 391).toString().padStart(5, '0') }, "5DuHeCZE1zqBa9cfzJf9JhLRSRqw4b8ZDYnp9Op7953YJT1Rz1QN6wYN8q10qBvPDvucP05NFrNFbDGCVCCWhLSMr2oBOmqVFtfzXxhjyImiosqYYei5JWQAHrUz6jPVZxefWyfoUOHoMSDcv5EGRthM5AJ2lVqN7mYgYRH6qgNMlcm9YsgMa7fhiVEdn79suW1Hvh4fYex0BClYdfM1gTtICempaud60UQwXNE5clCQiHzaEZg9ZAOpxT3MG4g0ZdSt7lSL6q42SypzOnHEEMO2y01AusA4NRIkTzLD6nTgMs5gsEbZEbhdJtSfYOYyjVaSZJOMNtbMV8rtGu3BT8jIYVxePYuz0NnkxlliZTGVAR4myLqwn4VcKtOJ8gMeq50yErZwPZUGuRHCTiGBCiQif5NI9hNcyhbB5vctdQ62Gl94s8w2twkRqAV4PNqwwwe9xyEgQJublsbNyAF8X1DKA7SrH6AlgX2SBorjFaULciLNOJhFsL3sdx95OArf3ObGEoQzrzyoSPUguOzAb3lG761OdDMoJ4IYfpOW0ANfdBDUbHuYW7k15xWGhzufYgXBHO5nK5wYjr7tpusYJHz2FoOPzRdhkZECo1j7M2ySkgy8qb6N7vJLgwumu8AW7Hd1wU0slKhXli086aHA7wDJ14ULT4UoOMkUiamZpy95DvgWGlBYGCSWT5OeuAgUv4MoS2D9df0PrX3xAqNGQxLLt4"),
)

private fun serials(vararg values: String) = values.map(::CourseSerialNo)

val shareCodeTests by testSuite {
    test("encodes exactly as Lite does") {
        for (golden in goldens) {
            assertEquals(golden.code, ShareCode.encode(golden.serialNos.map(::CourseSerialNo)), "for ${golden.serialNos}")
        }
    }

    test("decodes every code Lite issued") {
        for (golden in goldens) {
            assertEquals(golden.serialNos.map(::CourseSerialNo), ShareCode.decode(golden.code), "for ${golden.code}")
        }
    }

    test("decodes a code from Lite's share URL tests, ignoring surrounding spaces") {
        assertEquals(serials("52015", "52014", "52072"), ShareCode.decode("Z21EeqHRw"))
        assertEquals(emptyList(), ShareCode.decode(" 0 "))
    }

    test("rejects codes holding numbers that aren't 5-digit Serial Nos") {
        // Lite's codec packs any 17-bit number, but every real Serial No has 5 digits.
        assertFailsWith<IllegalArgumentException> { ShareCode.decode("16C7") } // ["131071"] in Lite
    }

    test("rejects codes Lite rejects") {
        for (code in listOf("", "  ", "abc-def", "!", "zzzzzzzzzz")) {
            assertFailsWith<IllegalArgumentException>("for '$code'") { ShareCode.decode(code) }
        }
    }

    test("rejects Serial Nos and course counts Lite cannot share") {
        for (serialNo in listOf("131072", "-1", "abc", "")) {
            assertFailsWith<IllegalArgumentException>("for '$serialNo'") { ShareCode.encode(serials(serialNo)) }
        }
        assertFailsWith<IllegalArgumentException> { ShareCode.encode(List(256) { CourseSerialNo("00001") }) }
    }
}
