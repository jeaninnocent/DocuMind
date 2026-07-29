package com.example.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.UserSession
import com.example.ui.components.BottomTab
import com.example.ui.components.DocuBottomNav
import com.example.ui.screens.*
import com.example.ui.viewmodel.AiChatViewModel
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.DocumentViewModel
import com.example.ui.viewmodel.NotificationViewModel

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val MAIN = "main"
    const val SCANNER = "scanner"
    const val ANALYSIS = "analysis"
    const val RESULT = "result/{documentId}"
    const val SEARCH = "search"

    fun resultRoute(documentId: String) = "result/$documentId"
}

@Composable
fun DocuMindNavGraph(
    authViewModel: AuthViewModel,
    documentViewModel: DocumentViewModel,
    aiChatViewModel: AiChatViewModel,
    notificationViewModel: NotificationViewModel,
    navController: NavHostController = rememberNavController()
) {
    val userSession by authViewModel.userSession.collectAsState(initial = UserSession())
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    var activeTab by remember { mutableStateOf(BottomTab.DASHBOARD) }

    val showBottomBar = currentRoute != null &&
            currentRoute != Routes.SPLASH &&
            currentRoute != Routes.LOGIN &&
            currentRoute != Routes.REGISTER &&
            !(currentRoute == Routes.MAIN && activeTab == BottomTab.AI_CHAT)

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                DocuBottomNav(
                    currentRoute = activeTab.route,
                    onTabSelected = { tab ->
                        activeTab = tab
                        if (currentRoute != Routes.MAIN) {
                            navController.navigate(Routes.MAIN) {
                                popUpTo(Routes.MAIN) { inclusive = false }
                                launchSingleTop = true
                            }
                        }
                    }
                )
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH,
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.SPLASH) {
                SplashScreen(
                    onSplashFinished = {
                        if (userSession.isLoggedIn) {
                            navController.navigate(Routes.MAIN) {
                                popUpTo(Routes.SPLASH) { inclusive = true }
                            }
                        } else {
                            navController.navigate(Routes.LOGIN) {
                                popUpTo(Routes.SPLASH) { inclusive = true }
                            }
                        }
                    }
                )
            }

            composable(Routes.LOGIN) {
                LoginScreen(
                    authViewModel = authViewModel,
                    onLoginSuccess = {
                        navController.navigate(Routes.MAIN) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate(Routes.REGISTER)
                    }
                )
            }

            composable(Routes.REGISTER) {
                RegisterScreen(
                    authViewModel = authViewModel,
                    onRegisterSuccess = {
                        navController.navigate(Routes.MAIN) {
                            popUpTo(Routes.REGISTER) { inclusive = true }
                        }
                    },
                    onNavigateBackToLogin = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Routes.MAIN) {
                MainContainerScreen(
                    activeTab = activeTab,
                    onTabChange = { activeTab = it },
                    userSession = userSession,
                    authViewModel = authViewModel,
                    documentViewModel = documentViewModel,
                    aiChatViewModel = aiChatViewModel,
                    notificationViewModel = notificationViewModel,
                    onNavigateToScanner = { navController.navigate(Routes.SCANNER) },
                    onNavigateToSearch = { navController.navigate(Routes.SEARCH) },
                    onSelectDocument = { docId -> navController.navigate(Routes.resultRoute(docId)) },
                    onLogout = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.MAIN) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.SCANNER) {
                ScannerScreen(
                    documentViewModel = documentViewModel,
                    onStartAnalysis = { docTitle, fileType, categoryOverride, localUri ->
                        documentViewModel.startAnalysisProcess(docTitle, fileType, categoryOverride, localUri)
                        navController.navigate(Routes.ANALYSIS) {
                            popUpTo(Routes.SCANNER) { inclusive = true }
                        }
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Routes.ANALYSIS) {
                AnalysisScreen(
                    documentViewModel = documentViewModel,
                    onAnalysisFinished = { docId ->
                        navController.navigate(Routes.resultRoute(docId)) {
                            popUpTo(Routes.ANALYSIS) { inclusive = true }
                        }
                    }
                )
            }

            composable(
                route = Routes.RESULT,
                arguments = listOf(navArgument("documentId") { type = NavType.StringType })
            ) { backStackEntry ->
                val docId = backStackEntry.arguments?.getString("documentId") ?: ""
                ResultScreen(
                    documentId = docId,
                    documentViewModel = documentViewModel,
                    onNavigateToNewAnalysis = {
                        navController.navigate(Routes.SCANNER)
                    },
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Routes.SEARCH) {
                SearchScreen(
                    documentViewModel = documentViewModel,
                    onSelectDocument = { docId -> navController.navigate(Routes.resultRoute(docId)) },
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
fun MainContainerScreen(
    activeTab: BottomTab,
    onTabChange: (BottomTab) -> Unit,
    userSession: UserSession,
    authViewModel: AuthViewModel,
    documentViewModel: DocumentViewModel,
    aiChatViewModel: AiChatViewModel,
    notificationViewModel: NotificationViewModel,
    onNavigateToScanner: () -> Unit,
    onNavigateToSearch: () -> Unit,
    onSelectDocument: (String) -> Unit,
    onLogout: () -> Unit
) {
    when (activeTab) {
        BottomTab.DASHBOARD -> DashboardScreen(
            userSession = userSession,
            documentViewModel = documentViewModel,
            onNavigateToScanner = onNavigateToScanner,
            onNavigateToSearch = onNavigateToSearch,
            onNavigateToHistory = { onTabChange(BottomTab.HISTORY) },
            onNavigateToAiAssistant = { onTabChange(BottomTab.AI_CHAT) },
            onNavigateToProfile = { onTabChange(BottomTab.PROFILE) },
            onSelectDocument = onSelectDocument
        )
        BottomTab.HISTORY -> HistoryScreen(
            documentViewModel = documentViewModel,
            onSelectDocument = onSelectDocument
        )
        BottomTab.AI_CHAT -> AiAssistantScreen(
            aiChatViewModel = aiChatViewModel,
            documentViewModel = documentViewModel,
            onNavigateBack = { onTabChange(BottomTab.DASHBOARD) },
            onSelectDocument = onSelectDocument
        )
        BottomTab.NOTIFICATIONS -> NotificationsScreen(
            notificationViewModel = notificationViewModel,
            onSelectDocument = onSelectDocument
        )
        BottomTab.PROFILE -> ProfileScreen(
            userSession = userSession,
            authViewModel = authViewModel,
            documentViewModel = documentViewModel,
            onLogout = onLogout
        )
    }
}
