package org.mpc.data.dataSource

import de.infix.testBalloon.framework.core.testSuite
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.ResponseException
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import org.mpc.data.mapper.dto.toDomain
import org.mpc.domain.model.DistributionCondition
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

private fun dataSource(
    status: HttpStatusCode,
    body: String,
) = StaticRemoteCourseDataSource(
    HttpClient(MockEngine { respond(body, status, headersOf("Content-Type", "text/plain; charset=utf-8")) }) {
        installCourseJson()
    },
)

val staticRemoteCourseDataSourceTests by testSuite {
    test("a course without a detail file has an empty syllabus") {
        runTest {
            val detail = dataSource(HttpStatusCode.NotFound, "404: Not Found").getCourseDetails("115-2", "09052").toDomain()
            assertEquals("09052", detail.serialNo)
            assertTrue(detail.objectives.isEmpty() && detail.content.isEmpty() && detail.distributionConditions.isEmpty())
        }
    }

    test("sections the scraper left null read as empty") {
        runTest {
            val body = """
                {"serial_no": "00069", "objectives": "目標", "content": null, "books": null,
                 "teaching_method": "講授", "grading_policy": null,
                 "distribution_conditions": [{"priority": null, "rule": " 限學士班 "}, {"priority": 1, "rule": null}]}
            """.trimIndent()
            val detail = dataSource(HttpStatusCode.OK, body).getCourseDetails("115-2", "00069").toDomain()
            assertEquals("目標", detail.objectives)
            assertEquals("", detail.content)
            assertEquals("", detail.gradingPolicy)
            assertEquals(listOf(DistributionCondition(Int.MAX_VALUE, "限學士班")), detail.distributionConditions)
        }
    }

    test("other HTTP errors still fail so the user can retry") {
        runTest {
            assertFailsWith<ResponseException> {
                dataSource(HttpStatusCode.ServiceUnavailable, "busy").getCourseDetails("115-2", "00001")
            }
        }
    }
}
