package com.diandian.bookkeeping

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.SwipeLeft
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.diandian.bookkeeping.core.data.repository.AuthRepository
import com.diandian.bookkeeping.core.data.settings.UserPreferences
import com.diandian.bookkeeping.core.ui.theme.BrandTitleStyle
import com.diandian.bookkeeping.core.ui.theme.appOutlineVariant
import com.diandian.bookkeeping.core.ui.theme.appTintedSurface
import com.diandian.bookkeeping.core.ui.theme.appUsesDarkSurface
import com.diandian.bookkeeping.navigation.DiandianNavHost
import com.diandian.bookkeeping.navigation.TopLevelDestination
import kotlinx.coroutines.launch

@Composable
fun MainScreen(
    authRepository: AuthRepository,
    userPreferences: UserPreferences,
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val colorScheme = MaterialTheme.colorScheme
    val darkTheme = appUsesDarkSurface()

    val hasSeenOnboarding by userPreferences.hasSeenOnboarding.collectAsStateWithLifecycle(initialValue = true)
    var onboardingStep by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(hasSeenOnboarding) {
        if (!hasSeenOnboarding) onboardingStep = 1
    }
    val navSurface = appTintedSurface(
        tint = colorScheme.surface,
        lightAlpha = 0.62f,
        darkAlpha = 0.72f,
        base = colorScheme.background,
    )
    val navBorder = appOutlineVariant(lightAlpha = 0.24f, darkAlpha = 0.18f)
    val navIndicator = appTintedSurface(
        tint = colorScheme.primary,
        lightAlpha = 0.12f,
        darkAlpha = 0.2f,
    )
    val fabColor = colorScheme.primary
    val fabContentColor = colorScheme.onPrimary

    val topLevelDestinations = TopLevelDestination.entries

    // Hide bottom bar when on the bill screen
    val showBottomBar = topLevelDestinations.any { dest ->
        currentDestination?.hierarchy?.any { it.route == dest.route } == true
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing.only(
            WindowInsetsSides.Horizontal,
        ),
        bottomBar = {
            if (showBottomBar) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 560.dp)
                            .navigationBarsPadding()
                            .padding(horizontal = 18.dp, vertical = 10.dp),
                        shape = RoundedCornerShape(28.dp),
                        color = navSurface,
                        border = BorderStroke(1.dp, navBorder),
                        shadowElevation = 0.dp,
                    ) {
                        NavigationBar(
                            modifier = Modifier
                                .background(Color.Transparent),
                            containerColor = Color.Transparent,
                            tonalElevation = 0.dp,
                        ) {
                            topLevelDestinations.forEach { destination ->
                                val selected = currentDestination?.hierarchy?.any {
                                    it.route == destination.route
                                } == true

                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(destination.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = destination.icon,
                                            contentDescription = destination.label,
                                        )
                                    },
                                    label = {
                                        Text(text = destination.label)
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = colorScheme.primary,
                                        selectedTextColor = colorScheme.primary,
                                        indicatorColor = navIndicator,
                                        unselectedIconColor = colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                                        unselectedTextColor = colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                                    ),
                                )
                            }
                        }
                    }

                    // Center FAB overlapping the navigation bar
                    FloatingActionButton(
                        onClick = {
                            navController.navigate("bill?billId=-1") {
                                launchSingleTop = true
                            }
                        },
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = (-20).dp),
                        shape = CircleShape,
                        containerColor = fabColor,
                        contentColor = fabContentColor,
                        elevation = androidx.compose.material3.FloatingActionButtonDefaults.elevation(
                            defaultElevation = if (darkTheme) 4.dp else 6.dp,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "记一笔",
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        DiandianNavHost(
            navController = navController,
            authRepository = authRepository,
            modifier = Modifier.padding(innerPadding),
        )
    }

    // Onboarding overlay
    if (onboardingStep > 0) {
        OnboardingOverlay(
            step = onboardingStep,
            onNext = {
                if (onboardingStep < 2) {
                    onboardingStep++
                } else {
                    onboardingStep = 0
                    scope.launch { userPreferences.setHasSeenOnboarding(true) }
                }
            },
        )
    }
}

@Composable
private fun OnboardingOverlay(
    step: Int,
    onNext: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            .clickable(onClick = onNext),
        contentAlignment = when (step) {
            1 -> Alignment.BottomCenter
            else -> Alignment.Center
        },
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = 32.dp,
                vertical = if (step == 1) 140.dp else 48.dp,
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Icon(
                imageVector = if (step == 1) Icons.Filled.TouchApp else Icons.Filled.SwipeLeft,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(48.dp),
            )
            Text(
                text = if (step == 1) "点击开始记一笔" else "左右滑动切换月份",
                style = BrandTitleStyle,
                color = Color.White,
            )
            Text(
                text = if (step == 1) {
                    "点击底部的 + 按钮，快速记录一笔支出或收入"
                } else {
                    "在首页月度概览卡上左右滑动，查看不同月份的账单"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.8f),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = colorScheme.primary,
            ) {
                Text(
                    text = if (step < 2) "下一步" else "开始使用",
                    style = MaterialTheme.typography.labelLarge,
                    color = colorScheme.onPrimary,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp),
                )
            }
        }
    }
}
