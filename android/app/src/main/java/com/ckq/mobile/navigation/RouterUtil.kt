package com.ckq.mobile.navigation

import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.navArgument

/**
 * 路由工具：页面跳转/返回/替换 API 封装。
 * 满足 NFR-01.3 页面切换 ≤1s 的路由基础。
 */
class RouterUtil(private val navController: NavController) {

    fun navigateHome() = navController.navigate(Routes.HOME)
    fun navigateDomainList() = navController.navigate(Routes.DOMAIN_LIST)
    fun navigateDomainTree(domainId: String) =
        navController.navigate("domainTree/$domainId")

    fun navigateKnowledgePointDetail(knowledgePointId: String) =
        navController.navigate("knowledgePointDetail/$knowledgePointId")

    fun navigateMajorList() = navController.navigate(Routes.MAJOR_LIST)
    fun navigateCourseList(majorId: String) =
        navController.navigate("courseList/$majorId")

    fun navigateCourseChapter(courseId: String) =
        navController.navigate("courseChapter/$courseId")

    fun navigateCourseSearch(courseId: String) =
        navController.navigate("courseSearch/$courseId")

    fun navigateBookList() = navController.navigate(Routes.BOOK_LIST)
    fun navigateBookDetail(bookId: String) =
        navController.navigate("bookDetail/$bookId")

    fun navigateBookReader(bookId: String, chapterId: String? = null) =
        navController.navigate("bookReader/$bookId/${chapterId ?: ""}")

    fun navigateSearchResult(keyword: String, type: String? = null) =
        navController.navigate("searchResult?q=${keyword}&type=${type ?: ""}")

    fun navigateAdvancedSearch() = navController.navigate(Routes.ADVANCED_SEARCH)
    fun navigateLogin() = navController.navigate(Routes.LOGIN)
    fun navigateContentAdmin() = navController.navigate(Routes.CONTENT_ADMIN)
    fun navigateKnowledgePointEdit(knowledgePointId: String? = null) =
        navController.navigate("knowledgePointEdit/${knowledgePointId ?: ""}")

    fun navigateBookEdit(bookId: String? = null) =
        navController.navigate("bookEdit/${bookId ?: ""}")

    fun navigateAuditLog() = navController.navigate(Routes.AUDIT_LOG)
    fun navigateUserManager() = navController.navigate(Routes.USER_MANAGER)

    fun popBack() = navController.popBackStack()

    fun currentRoute(): String? = navController.currentDestination?.route
}
