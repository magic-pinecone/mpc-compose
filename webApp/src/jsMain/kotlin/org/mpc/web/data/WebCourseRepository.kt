package org.mpc.web.data

import io.ktor.client.HttpClient
import io.ktor.client.fetchOptions
import io.ktor.client.plugins.api.createClientPlugin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.mpc.data.dataSource.StaticRemoteCourseDataSource
import org.mpc.data.dataSource.installCourseJson
import org.mpc.data.mapper.dto.toDomain
import org.mpc.domain.model.CourseDetail
import org.mpc.domain.model.CourseQuery
import org.mpc.domain.model.CourseResult
import org.mpc.domain.model.CourseSerialNo
import org.mpc.domain.repository.CourseRepository
import org.mpc.domain.search.searchCourses
import org.w3c.fetch.NO_CACHE
import org.w3c.fetch.RequestCache

/**
 * Courses straight from the published JSON, kept in memory for the page's lifetime. There is no local database:
 * the browser's HTTP cache is the only cache, as in Lite.
 */
internal class WebCourseRepository(
    httpClient: HttpClient = HttpClient { installCourseJson() },
) : CourseRepository {
    private val source = StaticRemoteCourseDataSource(httpClient)

    // Revalidates with the server instead of taking the browser's cached copy (raw.githubusercontent.com allows
    // five minutes), so 重新整理 really fetches the latest catalog; an unchanged one costs only a 304.
    private val revalidatingSource = StaticRemoteCourseDataSource(
        httpClient.config { install(Revalidate) },
    )
    private val catalogs = MutableStateFlow<Map<String, CourseResult>>(emptyMap())
    private val loading = Mutex()

    override suspend fun fetchAllCourses(semester: String): CourseResult = // One download per Semester, even when search and the Selection ask at the same time.
        loading.withLock {
            catalogs.value[semester] ?: source.getAllCourses(semester).toDomain().also { catalog ->
                catalogs.value += semester to catalog
            }
        }

    override suspend fun searchCourses(query: CourseQuery): CourseResult {
        val catalog = fetchAllCourses(query.semester)
        return catalog.copy(courses = searchCourses(catalog.courses, query))
    }

    override suspend fun fetchCoursesBySerialNo(
        semester: String,
        serialNos: List<CourseSerialNo>,
    ): CourseResult {
        val catalog = fetchAllCourses(semester)
        val bySerialNo = catalog.courses.associateBy { it.serialNo }
        return catalog.copy(courses = serialNos.mapNotNull(bySerialNo::get))
    }

    override suspend fun fetchCourseDetail(
        semester: String,
        serialNo: String,
    ): CourseDetail = source.getCourseDetails(semester, serialNo).toDomain()

    override fun observeCatalog(semester: String): Flow<CourseResult?> = catalogs.map { it[semester] }

    override suspend fun refreshCatalog(semester: String): CourseResult = loading.withLock {
        revalidatingSource.getAllCourses(semester).toDomain().also { catalog ->
            catalogs.value += semester to catalog
        }
    }
}

private val Revalidate = createClientPlugin("Revalidate") {
    onRequest { request, _ -> request.fetchOptions { cache = RequestCache.NO_CACHE } }
}
