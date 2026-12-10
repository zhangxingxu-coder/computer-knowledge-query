package com.ckq.mobile.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ckq.mobile.platform.BiometricAuthUtil
import com.ckq.mobile.platform.ImagePickerUtil
import com.ckq.mobile.platform.ScreenshotGuardUtil
import androidx.hilt.navigation.compose.hiltViewModel
import com.ckq.mobile.ui.components.AuthInterceptor
import com.ckq.mobile.ui.pages.AdvancedSearchPage
import com.ckq.mobile.ui.pages.AuditLogPage
import com.ckq.mobile.ui.pages.BookDetailPage
import com.ckq.mobile.ui.pages.BookEditPage
import com.ckq.mobile.ui.pages.BookListPage
import com.ckq.mobile.ui.pages.BookReaderPage
import com.ckq.mobile.ui.pages.ContentAdminPage
import com.ckq.mobile.ui.pages.CourseChapterPage
import com.ckq.mobile.ui.pages.CourseListPage
import com.ckq.mobile.ui.pages.CourseSearchPage
import com.ckq.mobile.ui.pages.DomainListPage
import com.ckq.mobile.ui.pages.DomainTreePage
import com.ckq.mobile.ui.pages.HomePage
import com.ckq.mobile.ui.pages.KnowledgePointDetailPage
import com.ckq.mobile.ui.pages.KnowledgePointEditPage
import com.ckq.mobile.ui.pages.LoginPage
import com.ckq.mobile.ui.pages.MajorListPage
import com.ckq.mobile.ui.pages.SearchResultPage
import com.ckq.mobile.ui.pages.UserManagerPage
import com.ckq.mobile.viewmodel.AuthViewModel

/**
 * 主导航宿主：定义 19 个页面的路由与目标 Composable 映射。
 * 路由名称与 design.md §10.2 页面清单一致。
 */
@Composable
fun NavGraph(
    biometricAuthUtil: BiometricAuthUtil,
    screenshotGuardUtil: ScreenshotGuardUtil,
    imagePickerUtil: ImagePickerUtil,
    authInterceptor: AuthInterceptor
) {
    val navController: NavHostController = rememberNavController()
    val routerUtil = remember { RouterUtil(navController) }
    val viewModel: AuthViewModel = hiltViewModel()
    authInterceptor.onSessionExpired = {
        viewModel.onUnauthorized()
        routerUtil.navigateLogin()
    }

    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        composable(Routes.HOME) {
            HomePage(routerUtil = routerUtil)
        }
        composable(Routes.DOMAIN_LIST) {
            DomainListPage(routerUtil = routerUtil)
        }
        composable(
            route = Routes.DOMAIN_TREE,
            arguments = listOf(navArgument(RouteKeys.DOMAIN_ID) { type = NavType.StringType })
        ) { backStackEntry ->
            val domainId = backStackEntry.arguments?.getString(RouteKeys.DOMAIN_ID).orEmpty()
            DomainTreePage(routerUtil = routerUtil, domainId = domainId)
        }
        composable(
            route = Routes.KNOWLEDGE_POINT_DETAIL,
            arguments = listOf(navArgument(RouteKeys.KNOWLEDGE_POINT_ID) { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString(RouteKeys.KNOWLEDGE_POINT_ID).orEmpty()
            KnowledgePointDetailPage(routerUtil = routerUtil, knowledgePointId = id)
        }
        composable(Routes.MAJOR_LIST) {
            MajorListPage(routerUtil = routerUtil)
        }
        composable(
            route = Routes.COURSE_LIST,
            arguments = listOf(navArgument(RouteKeys.MAJOR_ID) { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString(RouteKeys.MAJOR_ID).orEmpty()
            CourseListPage(routerUtil = routerUtil, majorId = id)
        }
        composable(
            route = Routes.COURSE_CHAPTER,
            arguments = listOf(navArgument(RouteKeys.COURSE_ID) { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString(RouteKeys.COURSE_ID).orEmpty()
            CourseChapterPage(routerUtil = routerUtil, courseId = id)
        }
        composable(
            route = Routes.COURSE_SEARCH,
            arguments = listOf(navArgument(RouteKeys.COURSE_ID) { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString(RouteKeys.COURSE_ID).orEmpty()
            CourseSearchPage(routerUtil = routerUtil, courseId = id)
        }
        composable(Routes.BOOK_LIST) {
            BookListPage(routerUtil = routerUtil)
        }
        composable(
            route = Routes.BOOK_DETAIL,
            arguments = listOf(navArgument(RouteKeys.BOOK_ID) { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString(RouteKeys.BOOK_ID).orEmpty()
            BookDetailPage(routerUtil = routerUtil, bookId = id)
        }
        composable(
            route = Routes.BOOK_READER,
            arguments = listOf(
                navArgument(RouteKeys.BOOK_ID) { type = NavType.StringType },
                navArgument(RouteKeys.CHAPTER_ID) { type = NavType.StringType; nullable = true }
            )
        ) { backStackEntry ->
            val bookId = backStackEntry.arguments?.getString(RouteKeys.BOOK_ID).orEmpty()
            val chapterId = backStackEntry.arguments?.getString(RouteKeys.CHAPTER_ID).orEmpty()
            BookReaderPage(routerUtil = routerUtil, bookId = bookId, chapterId = chapterId)
        }
        composable(
            route = Routes.SEARCH_RESULT,
            arguments = listOf(
                navArgument(RouteKeys.QUERY) { type = NavType.StringType; nullable = true },
                navArgument(RouteKeys.TYPE) { type = NavType.StringType; nullable = true }
            )
        ) { backStackEntry ->
            val q = backStackEntry.arguments?.getString(RouteKeys.QUERY).orEmpty()
            val type = backStackEntry.arguments?.getString(RouteKeys.TYPE).orEmpty()
            SearchResultPage(routerUtil = routerUtil, keyword = q, typeFilter = type)
        }
        composable(Routes.ADVANCED_SEARCH) {
            AdvancedSearchPage(routerUtil = routerUtil)
        }
        composable(Routes.LOGIN) {
            LoginPage(
                routerUtil = routerUtil,
                biometricAuthUtil = biometricAuthUtil
            )
        }
        composable(Routes.CONTENT_ADMIN) {
            ContentAdminPage(
                routerUtil = routerUtil,
                screenshotGuardUtil = screenshotGuardUtil
            )
        }
        composable(
            route = Routes.KNOWLEDGE_POINT_EDIT,
            arguments = listOf(navArgument("knowledgePointId") { type = NavType.StringType; nullable = true })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("knowledgePointId").orEmpty()
            KnowledgePointEditPage(
                routerUtil = routerUtil,
                knowledgePointId = id,
                screenshotGuardUtil = screenshotGuardUtil
            )
        }
        composable(
            route = Routes.BOOK_EDIT,
            arguments = listOf(navArgument("bookId") { type = NavType.StringType; nullable = true })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("bookId").orEmpty()
            BookEditPage(
                routerUtil = routerUtil,
                bookId = id,
                imagePickerUtil = imagePickerUtil,
                screenshotGuardUtil = screenshotGuardUtil
            )
        }
        composable(Routes.AUDIT_LOG) {
            AuditLogPage(routerUtil = routerUtil)
        }
        composable(Routes.USER_MANAGER) {
            UserManagerPage(routerUtil = routerUtil)
        }
    }
}
