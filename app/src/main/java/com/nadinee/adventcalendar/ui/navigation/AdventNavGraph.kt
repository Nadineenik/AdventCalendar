package com.nadinee.adventcalendar.ui.navigation

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nadinee.adventcalendar.ui.components.FestiveAmbientBackdrop
import com.nadinee.adventcalendar.ui.components.FestiveBottomNavBar
import com.nadinee.adventcalendar.ui.components.FestiveNavigationRail
import com.nadinee.adventcalendar.ui.components.FestiveToastOverlay
import com.nadinee.adventcalendar.ui.components.NavTab
import com.nadinee.adventcalendar.ui.screens.CalendarFacadeScreen
import com.nadinee.adventcalendar.ui.screens.DayDetailScreen
import com.nadinee.adventcalendar.ui.screens.MiniQuizScreen
import com.nadinee.adventcalendar.ui.screens.ProgressScreen
import com.nadinee.adventcalendar.ui.screens.SettingsScreen
import com.nadinee.adventcalendar.ui.screens.WelcomeScreen
import com.nadinee.adventcalendar.ui.theme.AdventCalendarTheme
import com.nadinee.adventcalendar.ui.theme.LocalAdventPalette
import com.nadinee.adventcalendar.ui.viewmodel.AdventUiState
import com.nadinee.adventcalendar.ui.viewmodel.AdventViewModel

object AdventRoutes {
    const val ROUTE_WELCOME = "welcome"
    const val ROUTE_CALENDAR = "calendar"
    const val ROUTE_PROGRESS = "progress"
    const val ROUTE_DAY_DETAIL = "day_detail/{day}"
    const val ROUTE_QUIZ = "quiz/{day}"
    const val ROUTE_SETTINGS = "settings"

    fun dayDetail(day: Int): String = "day_detail/$day"

    fun quiz(day: Int): String = "quiz/$day"
}

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun AdventAppRoot(
    uiState: AdventUiState,
    viewModel: AdventViewModel,
    navController: NavHostController = rememberNavController(),
) {
    when (uiState) {
        AdventUiState.Loading -> {
            AdventCalendarTheme {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    FestiveAmbientBackdrop()
                    CircularProgressIndicator(color = LocalAdventPalette.current.secondary)
                }
            }
        }
        is AdventUiState.Success -> {
            AdventCalendarTheme(themeMode = uiState.settings.themeMode) {
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination?.route
                val isWelcome = currentRoute == AdventRoutes.ROUTE_WELCOME
                val startDestination =
                    if (uiState.settings.onboardingCompleted) AdventRoutes.ROUTE_CALENDAR
                    else AdventRoutes.ROUTE_WELCOME

                val selectedTab =
                    when {
                        currentRoute == AdventRoutes.ROUTE_CALENDAR -> NavTab.CALENDAR
                        currentRoute == AdventRoutes.ROUTE_PROGRESS -> NavTab.PROGRESS
                        currentRoute?.startsWith("day_detail") == true ||
                                currentRoute?.startsWith("quiz") == true -> NavTab.TASKS
                        currentRoute == AdventRoutes.ROUTE_SETTINGS -> NavTab.SETTINGS
                        else -> NavTab.CALENDAR
                    }

                val navigateToTab: (NavTab) -> Unit = { tab ->
                    val targetRoute =
                        when (tab) {
                            NavTab.CALENDAR -> AdventRoutes.ROUTE_CALENDAR
                            NavTab.PROGRESS -> AdventRoutes.ROUTE_PROGRESS
                            NavTab.TASKS -> AdventRoutes.dayDetail(uiState.settings.simulatedCurrentDay)
                            NavTab.SETTINGS -> AdventRoutes.ROUTE_SETTINGS
                        }

                    navController.navigate(targetRoute) {
                        popUpTo(navController.graph.id) {
                            saveState = false
                        }
                        launchSingleTop = true
                        restoreState = false
                    }
                }

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val useNavigationRail = maxWidth >= 600.dp && !isWelcome

                    Box(modifier = Modifier.fillMaxSize()) {
                        FestiveAmbientBackdrop()

                        Row(modifier = Modifier.fillMaxSize()) {
                            if (useNavigationRail) {
                                FestiveNavigationRail(
                                    selectedTab = selectedTab,
                                    onSelectTab = navigateToTab,
                                )
                            }

                            Scaffold(
                                containerColor = Color.Transparent,
                                bottomBar = {
                                    if (!isWelcome && !useNavigationRail) {
                                        FestiveBottomNavBar(
                                            selectedTab = selectedTab,
                                            onSelectTab = navigateToTab,
                                        )
                                    }
                                },
                            ) { innerPadding ->
                                val screenPadding =
                                    if (useNavigationRail) {
                                        PaddingValues(bottom = innerPadding.calculateBottomPadding())
                                    } else {
                                        innerPadding
                                    }

                                NavHost(
                                    navController = navController,
                                    startDestination = startDestination,
                                    modifier = Modifier.fillMaxSize(),
                                ) {
                                    composable(AdventRoutes.ROUTE_WELCOME) {
                                        WelcomeScreen(
                                            devModeEnabled = uiState.settings.devModeEnabled,
                                            currentDay = uiState.settings.simulatedCurrentDay,
                                            onToggleDevMode = { enabled -> viewModel.toggleDevMode(enabled) },
                                            onStartMagic = {
                                                viewModel.completeOnboarding()
                                                navController.navigate(AdventRoutes.ROUTE_CALENDAR) {
                                                    popUpTo(AdventRoutes.ROUTE_WELCOME) { inclusive = true }
                                                }
                                            },
                                        )
                                    }

                                    composable(AdventRoutes.ROUTE_CALENDAR) {
                                        CalendarFacadeScreen(
                                            state = uiState,
                                            contentPadding = screenPadding,
                                            onToggleDevMode = { viewModel.toggleDevMode() },
                                            onOpenDay = { day -> viewModel.openDay(day) },
                                            onCompleteDay = { day -> viewModel.completeDayTask(day) },
                                            onNavigateToDetail = { day ->
                                                viewModel.openDay(day)
                                                navController.navigate(AdventRoutes.dayDetail(day))
                                            },
                                            onNavigateToProgress = { navigateToTab(NavTab.PROGRESS) },
                                            onLockedDayTap = { day ->
                                                viewModel.showToast(
                                                    "Окно $day откроется $day декабря (или включите Dev Mode)"
                                                )
                                            },
                                        )
                                    }

                                    composable(AdventRoutes.ROUTE_PROGRESS) {
                                        ProgressScreen(
                                            state = uiState,
                                            contentPadding = screenPadding,
                                            onNavigateToDayDetail = { day ->
                                                navController.navigate(AdventRoutes.dayDetail(day))
                                            },
                                        )
                                    }

                                    composable(
                                        route = AdventRoutes.ROUTE_DAY_DETAIL,
                                        arguments = listOf(navArgument("day") { type = NavType.IntType }),
                                    ) { entry ->
                                        val dayArg = entry.arguments?.getInt("day") ?: uiState.settings.simulatedCurrentDay
                                        val item =
                                            uiState.days.firstOrNull { it.content.day == dayArg } ?: uiState.days.first()

                                        DayDetailScreen(
                                            item = item,
                                            contentPadding = screenPadding,
                                            onBackToCalendar = {
                                                if (!navController.popBackStack()) {
                                                    navigateToTab(NavTab.CALENDAR)
                                                }
                                            },
                                            onCompleteTask = { day -> viewModel.completeDayTask(day) },
                                            onNavigateToQuiz = { day ->
                                                navController.navigate(AdventRoutes.quiz(day))
                                            },
                                        )
                                    }

                                    composable(
                                        route = AdventRoutes.ROUTE_QUIZ,
                                        arguments = listOf(navArgument("day") { type = NavType.IntType }),
                                    ) { entry ->
                                        val dayArg = entry.arguments?.getInt("day") ?: uiState.settings.simulatedCurrentDay
                                        val item =
                                            uiState.days.firstOrNull { it.content.day == dayArg } ?: uiState.days.first()

                                        MiniQuizScreen(
                                            item = item,
                                            daysUntilChristmas = uiState.daysUntilChristmas,
                                            contentPadding = screenPadding,
                                            onBack = { navController.popBackStack() },
                                            onNavigateToProgress = { navigateToTab(NavTab.PROGRESS) },
                                            onSubmitAnswer = { day, optionIdx ->
                                                viewModel.submitQuizAnswer(day, optionIdx)
                                            },
                                            onClaimAndCompleteDay = { day -> viewModel.completeDayTask(day) },
                                        )
                                    }

                                    composable(AdventRoutes.ROUTE_SETTINGS) {
                                        SettingsScreen(
                                            state = uiState,
                                            contentPadding = screenPadding,
                                            onToggleReminder = { viewModel.setReminderEnabled(it) },
                                            onSelectReminderTime = { hour, minute ->
                                                viewModel.setReminderTime(hour, minute)
                                            },
                                            onToggleSound = { viewModel.setSoundEnabled(it) },
                                            onSelectTheme = { viewModel.setThemeMode(it) },
                                            onToggleDevMode = { viewModel.toggleDevMode(it) },
                                            onAdvanceDay = { viewModel.advanceSimulatedDay() },
                                            onResetProgress = { viewModel.resetAllProgress() },
                                        )
                                    }
                                }
                            }
                        }

                        // Global Floating Festive Toast
                        FestiveToastOverlay(
                            message = uiState.toastMessage,
                            onDismiss = { viewModel.clearToast() },
                            modifier =
                                Modifier.align(Alignment.BottomCenter)
                                    .navigationBarsPadding()
                                    .padding(bottom = if (isWelcome || useNavigationRail) 12.dp else 72.dp),
                        )
                    }
                }
            }
        }
    }
}
