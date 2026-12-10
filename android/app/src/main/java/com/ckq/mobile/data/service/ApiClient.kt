package com.ckq.mobile.data.service

import com.ckq.mobile.model.AuditLog
import com.ckq.mobile.model.BookCreateDTO
import com.ckq.mobile.model.BookDetailDTO
import com.ckq.mobile.model.BookDTO
import com.ckq.mobile.model.ChapterContentDTO
import com.ckq.mobile.model.CourseChapterNode
import com.ckq.mobile.model.CourseDTO
import com.ckq.mobile.model.CourseSearchResultDTO
import com.ckq.mobile.model.CreateUserRequest
import com.ckq.mobile.model.DomainDTO
import com.ckq.mobile.model.ErrorResponse
import com.ckq.mobile.model.IdResponse
import com.ckq.mobile.model.KnowledgePointCreateDTO
import com.ckq.mobile.model.KnowledgePointDetailDTO
import com.ckq.mobile.model.KnowledgePointUpdateDTO
import com.ckq.mobile.model.KnowledgeTopicNode
import com.ckq.mobile.model.LoginRequest
import com.ckq.mobile.model.LoginResponse
import com.ckq.mobile.model.MajorDTO
import com.ckq.mobile.model.ReadingProgressDTO
import com.ckq.mobile.model.ReadingProgressUpdateRequest
import com.ckq.mobile.model.ReadingProgressUpdateResponse
import com.ckq.mobile.model.SearchHistoryListDTO
import com.ckq.mobile.model.SearchResultDTO
import com.ckq.mobile.model.SessionDTO
import com.ckq.mobile.model.StatusUpdateRequest
import com.ckq.mobile.model.SuccessResponse
import com.ckq.mobile.model.UserDTO
import com.ckq.mobile.platform.HttpUtil
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 分页响应包装 { total, list }（后端 PageResult.java）。
 */
data class PageResult<T>(
    val total: Long,
    val list: List<T>
)

/**
 * Retrofit API 接口定义（29 个 /api/v1/ 接口，design.md §7.2）。
 */
interface CkqApi {

    // ── 领域知识模块（FR-01）— 4 个接口 ──
    @GET("${HttpUtil.API_PREFIX}domains")
    suspend fun getDomains(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 100
    ): PageResult<DomainDTO>

    @GET("${HttpUtil.API_PREFIX}domains/{domainId}")
    suspend fun getDomain(@Path("domainId") domainId: String): DomainDTO

    @GET("${HttpUtil.API_PREFIX}domains/{domainId}/topics")
    suspend fun getTopicTree(@Path("domainId") domainId: String): List<KnowledgeTopicNode>

    @GET("${HttpUtil.API_PREFIX}knowledge-points/{knowledgePointId}")
    suspend fun getKnowledgePoint(@Path("knowledgePointId") knowledgePointId: String): KnowledgePointDetailDTO

    // ── 课程模块（FR-02）— 4 个接口 ──
    @GET("${HttpUtil.API_PREFIX}majors")
    suspend fun getMajors(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 100
    ): PageResult<MajorDTO>

    @GET("${HttpUtil.API_PREFIX}majors/{majorId}/courses")
    suspend fun getCourses(
        @Path("majorId") majorId: String,
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 100
    ): PageResult<CourseDTO>

    @GET("${HttpUtil.API_PREFIX}courses/{courseId}")
    suspend fun getCourseChapters(@Path("courseId") courseId: String): List<CourseChapterNode>

    @GET("${HttpUtil.API_PREFIX}courses/{courseId}/search")
    suspend fun searchCourse(
        @Path("courseId") courseId: String,
        @Query("q") q: String,
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 10
    ): PageResult<CourseSearchResultDTO>

    // ── 著作阅读模块（FR-03）— 5 个接口 ──
    @GET("${HttpUtil.API_PREFIX}books")
    suspend fun getBooks(
        @Query("domainId") domainId: String? = null,
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 100
    ): PageResult<BookDTO>

    @GET("${HttpUtil.API_PREFIX}books/{bookId}")
    suspend fun getBookDetail(@Path("bookId") bookId: String): BookDetailDTO

    @GET("${HttpUtil.API_PREFIX}books/{bookId}/chapters/{chapterId}")
    suspend fun getChapterContent(
        @Path("bookId") bookId: String,
        @Path("chapterId") chapterId: String,
        @Query("q") q: String? = null
    ): ChapterContentDTO

    @GET("${HttpUtil.API_PREFIX}reading-progress/{bookId}")
    suspend fun getReadingProgress(@Path("bookId") bookId: String): ReadingProgressDTO

    @PUT("${HttpUtil.API_PREFIX}reading-progress/{bookId}")
    suspend fun updateReadingProgress(
        @Path("bookId") bookId: String,
        @Body request: ReadingProgressUpdateRequest
    ): ReadingProgressUpdateResponse

    // ── 搜索模块（FR-04）— 3 个接口 ──
    @GET("${HttpUtil.API_PREFIX}search")
    suspend fun search(
        @Query("q") q: String,
        @Query("type") type: String? = null,
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 10
    ): SearchResultDTO

    @GET("${HttpUtil.API_PREFIX}search/advanced")
    suspend fun advancedSearch(
        @Query("domainId") domainId: String? = null,
        @Query("courseId") courseId: String? = null,
        @Query("bookId") bookId: String? = null,
        @Query("type") type: String? = null,
        @Query("q") q: String? = null,
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 10
    ): SearchResultDTO

    @GET("${HttpUtil.API_PREFIX}search/history")
    suspend fun getSearchHistory(): SearchHistoryListDTO

    // ── 用户与权限模块（FR-05）— 3 个接口 ──
    @POST("${HttpUtil.API_PREFIX}auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("${HttpUtil.API_PREFIX}auth/logout")
    suspend fun logout(): SuccessResponse

    @GET("${HttpUtil.API_PREFIX}auth/session")
    suspend fun getSession(): SessionDTO

    // ── 内容管理模块（FR-06）— 6 个接口 ──
    @POST("${HttpUtil.API_PREFIX}admin/knowledge-points")
    suspend fun createKnowledgePoint(@Body request: KnowledgePointCreateDTO): IdResponse

    @PUT("${HttpUtil.API_PREFIX}admin/knowledge-points/{knowledgePointId}")
    suspend fun updateKnowledgePoint(
        @Path("knowledgePointId") knowledgePointId: String,
        @Body request: KnowledgePointUpdateDTO
    ): SuccessResponse

    @PATCH("${HttpUtil.API_PREFIX}admin/knowledge-points/{knowledgePointId}/status")
    suspend fun updateKnowledgePointStatus(
        @Path("knowledgePointId") knowledgePointId: String,
        @Body request: StatusUpdateRequest
    ): SuccessResponse

    @POST("${HttpUtil.API_PREFIX}admin/books")
    suspend fun createBook(@Body request: BookCreateDTO): IdResponse

    @POST("${HttpUtil.API_PREFIX}admin/books/{bookId}/chapters")
    suspend fun createBookChapter(
        @Path("bookId") bookId: String,
        @Body request: com.ckq.mobile.model.BookChapterCreateDTO
    ): SuccessResponse

    @PATCH("${HttpUtil.API_PREFIX}admin/books/{bookId}/status")
    suspend fun updateBookStatus(
        @Path("bookId") bookId: String,
        @Body request: StatusUpdateRequest
    ): SuccessResponse

    @GET("${HttpUtil.API_PREFIX}admin/audit-logs")
    suspend fun getAuditLogs(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 100
    ): List<AuditLog>

    // ── 用户管理模块（FR-05）— 3 个接口 ──
    @GET("${HttpUtil.API_PREFIX}admin/users")
    suspend fun getUsers(
        @Query("page") page: Int = 1,
        @Query("pageSize") pageSize: Int = 100
    ): List<UserDTO>

    @POST("${HttpUtil.API_PREFIX}admin/users")
    suspend fun createUser(@Body request: CreateUserRequest): IdResponse

    @PATCH("${HttpUtil.API_PREFIX}admin/users/{userId}/status")
    suspend fun updateUserStatus(
        @Path("userId") userId: String,
        @Body request: com.ckq.mobile.model.StatusUpdateRequest
    ): SuccessResponse
}

/**
 * API 客户端（Retrofit + OkHttp，AND-T-005）
 * 统一请求/响应解析，泛型约束，禁止 Any。
 */
@Singleton
class ApiClient @Inject constructor(
    private val httpUtil: HttpUtil
) {
    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(HttpUtil.BASE_URL)
            .client(httpUtil.buildOkHttpClient())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val api: CkqApi by lazy { retrofit.create(CkqApi::class.java) }

    /**
     * 统一错误响应解析。
     */
    fun parseError(body: String?): ErrorResponse {
        return if (body != null) {
            try {
                val gson = com.google.gson.Gson()
                gson.fromJson(body, ErrorResponse::class.java)
            } catch (_: Exception) {
                ErrorResponse("PARSE_ERROR", body, null)
            }
        } else {
            ErrorResponse("UNKNOWN", "未知错误", null)
        }
    }
}
