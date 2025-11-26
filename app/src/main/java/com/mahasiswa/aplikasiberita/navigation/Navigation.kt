package com.mahasiswa.aplikasiberita.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object NewsDetail : Screen("news_detail/{newsId}") {
        fun createRoute(newsId: Int) = "news_detail/$newsId"
    }
    object AddNews : Screen("add_news")
    object Profile : Screen("profile")

    // Admin screens
    object AdminDashboard : Screen("admin_dashboard")
    object AdminAddNews : Screen("admin_add_news")
    object AdminEditNews : Screen("admin_edit_news/{newsId}") {
        fun createRoute(newsId: Int) = "admin_edit_news/$newsId"
    }
    object AdminPendingNews : Screen("admin_pending_news")
    object AdminManageNews : Screen("admin_manage_news")
}