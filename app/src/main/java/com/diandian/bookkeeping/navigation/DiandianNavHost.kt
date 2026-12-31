package com.diandian.bookkeeping.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.diandian.bookkeeping.feature.account.AccountScreen
import com.diandian.bookkeeping.feature.asset.AccountBillsScreen
import com.diandian.bookkeeping.feature.auth.LoginScreen
import com.diandian.bookkeeping.feature.auth.RegisterScreen
import com.diandian.bookkeeping.feature.bill.BillDetailScreen
import com.diandian.bookkeeping.feature.bill.BillScreen
import com.diandian.bookkeeping.feature.category.CategoryScreen
import com.diandian.bookkeeping.feature.entity.EntityDetailScreen
import com.diandian.bookkeeping.feature.entity.EntitySearchScreen
import com.diandian.bookkeeping.feature.insight.PopulationScreen
import com.diandian.bookkeeping.feature.home.HomeScreen
import com.diandian.bookkeeping.feature.home.calendar.CalendarScreen
import com.diandian.bookkeeping.feature.asset.AssetScreen
import com.diandian.bookkeeping.feature.search.SearchScreen
import com.diandian.bookkeeping.core.data.repository.AuthRepository
import com.diandian.bookkeeping.feature.settings.AboutScreen
import com.diandian.bookkeeping.feature.settings.ExportScreen
import com.diandian.bookkeeping.feature.settings.PersonalizationScreen
import com.diandian.bookkeeping.feature.settings.SettingsScreen
import com.diandian.bookkeeping.feature.settings.ThemeSettingsScreen
import com.diandian.bookkeeping.feature.settings.UserProfileScreen
import com.diandian.bookkeeping.feature.statistics.StatisticsScreen
import com.diandian.bookkeeping.feature.sync.SyncScreen

private const val ANIM_DURATION = 300

@Composable
fun DiandianNavHost(
    navController: NavHostController,
    authRepository: AuthRepository,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = TopLevelDestination.HOME.route,
        modifier = modifier,
        enterTransition = {
            fadeIn(animationSpec = tween(ANIM_DURATION))
        },
        exitTransition = {
            fadeOut(animationSpec = tween(ANIM_DURATION))
        },
    ) {
        // Top-level destinations (fade only)
        composable(TopLevelDestination.HOME.route) {
            HomeScreen(
                onNavigateToBill = {
                    navController.navigate("bill?billId=-1")
                },
                onNavigateToSearch = {
                    navController.navigate("search")
                },
                onBillItemClick = { billId ->
                    navController.navigate("bill_detail/$billId")
                },
            )
        }
        composable(TopLevelDestination.CALENDAR.route) {
            CalendarScreen(
                onBillItemClick = { billId ->
                    navController.navigate("bill_detail/$billId")
                },
            )
        }
        composable(TopLevelDestination.ASSET.route) {
            AssetScreen(
                onAccountClick = { accountId ->
                    navController.navigate("asset_account_bills/$accountId")
                },
            )
        }
        composable(TopLevelDestination.STATISTICS.route) {
            StatisticsScreen()
        }
        composable(TopLevelDestination.SETTINGS.route) {
            SettingsScreen(
                onNavigateToEntity = {
                    navController.navigate("entity_search")
                },
                onNavigateToPopulation = {
                    navController.navigate("population")
                },
                onNavigateToCategory = {
                    navController.navigate("category_management")
                },
                onNavigateToAccount = {
                    navController.navigate("account_management")
                },
                onNavigateToSync = {
                    navController.navigate("sync_management")
                },
                onNavigateToTheme = {
                    navController.navigate("theme_settings")
                },
                onNavigateToPersonalization = {
                    navController.navigate("personalization")
                },
                onNavigateToExport = {
                    navController.navigate("export")
                },
                onNavigateToAbout = {
                    navController.navigate("about")
                },
                onNavigateToSearch = {
                    navController.navigate("search")
                },
                onNavigateToUserProfile = {
                    navController.navigate("user_profile")
                },
                onNavigateToLogin = {
                    navController.navigate("login")
                },
                authRepository = authRepository,
            )
        }

        composable("login") {
            LoginScreen(
                onNavigateToRegister = { navController.navigate("register") },
                onLoginSuccess = { navController.popBackStack() },
            )
        }
        composable("register") {
            RegisterScreen(
                onNavigateToLogin = { navController.navigate("login") },
                onRegisterSuccess = { navController.popBackStack() },
            )
        }

        // Detail screens (slide in from right)
        composable(
            route = "bill?billId={billId}&presetAccountId={presetAccountId}",
            arguments = listOf(
                navArgument("billId") {
                    type = NavType.LongType
                    defaultValue = -1L
                },
                navArgument("presetAccountId") {
                    type = NavType.LongType
                    defaultValue = -1L
                },
            ),
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(ANIM_DURATION),
                )
            },
            exitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(ANIM_DURATION),
                )
            },
            popEnterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(ANIM_DURATION),
                )
            },
            popExitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(ANIM_DURATION),
                )
            },
        ) {
            BillScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
            )
        }
        composable(
            route = "bill_detail/{billId}",
            arguments = listOf(
                navArgument("billId") {
                    type = NavType.LongType
                },
            ),
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(ANIM_DURATION),
                )
            },
            popExitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(ANIM_DURATION),
                )
            },
        ) {
            BillDetailScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToEdit = { billId ->
                    navController.navigate("bill?billId=$billId")
                },
            )
        }
        composable(
            route = "category_management",
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(ANIM_DURATION),
                )
            },
            popExitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(ANIM_DURATION),
                )
            },
        ) {
            CategoryScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
            )
        }
        composable(
            route = "account_management",
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(ANIM_DURATION),
                )
            },
            popExitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(ANIM_DURATION),
                )
            },
        ) {
            AccountScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
            )
        }
        composable(
            route = "sync_management",
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(ANIM_DURATION),
                )
            },
            popExitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(ANIM_DURATION),
                )
            },
        ) {
            SyncScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToLogin = { navController.navigate("login") },
            )
        }
        composable(
            route = "population",
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(ANIM_DURATION),
                )
            },
            popExitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(ANIM_DURATION),
                )
            },
        ) {
            PopulationScreen(
                onNavigateBack = { navController.popBackStack() },
                onEntityClick = { entityId -> navController.navigate("entity_detail/$entityId") },
            )
        }
        composable(
            route = "entity_search",
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(ANIM_DURATION),
                )
            },
            popExitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(ANIM_DURATION),
                )
            },
        ) {
            EntitySearchScreen(
                onNavigateBack = { navController.popBackStack() },
                onEntityClick = { entityId -> navController.navigate("entity_detail/$entityId") },
            )
        }
        composable(
            route = "entity_detail/{entityId}",
            arguments = listOf(
                navArgument("entityId") {
                    type = NavType.LongType
                },
            ),
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(ANIM_DURATION),
                )
            },
            popExitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(ANIM_DURATION),
                )
            },
        ) {
            EntityDetailScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable(
            route = "search",
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(ANIM_DURATION),
                )
            },
            popExitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(ANIM_DURATION),
                )
            },
        ) {
            SearchScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onBillItemClick = { billId ->
                    navController.navigate("bill_detail/$billId")
                },
            )
        }
        composable(
            route = "asset_account_bills/{accountId}",
            arguments = listOf(
                navArgument("accountId") {
                    type = NavType.LongType
                },
            ),
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(ANIM_DURATION),
                )
            },
            popExitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(ANIM_DURATION),
                )
            },
        ) { backStackEntry ->
            val accountId = backStackEntry.arguments?.getLong("accountId") ?: -1L
            AccountBillsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onBillItemClick = { billId ->
                    navController.navigate("bill_detail/$billId")
                },
                onAddBill = {
                    navController.navigate("bill?billId=-1&presetAccountId=$accountId") {
                        launchSingleTop = true
                    }
                },
            )
        }
        composable(
            route = "user_profile",
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(ANIM_DURATION),
                )
            },
            popExitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(ANIM_DURATION),
                )
            },
        ) {
            UserProfileScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                authRepository = authRepository,
            )
        }
        composable(
            route = "personalization",
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(ANIM_DURATION),
                )
            },
            popExitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(ANIM_DURATION),
                )
            },
        ) {
            PersonalizationScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
            )
        }
        composable(
            route = "theme_settings",
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(ANIM_DURATION),
                )
            },
            popExitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(ANIM_DURATION),
                )
            },
        ) {
            ThemeSettingsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
            )
        }
        composable(
            route = "export",
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(ANIM_DURATION),
                )
            },
            popExitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(ANIM_DURATION),
                )
            },
        ) {
            ExportScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
            )
        }
        composable(
            route = "about",
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(ANIM_DURATION),
                )
            },
            popExitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(ANIM_DURATION),
                )
            },
        ) {
            AboutScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
            )
        }
    }
}
