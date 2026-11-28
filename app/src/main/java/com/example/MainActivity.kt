package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.ModuleContentRepository
import com.example.firebase.configureAppCheck
import com.example.ui.EModulViewModel
import com.example.ui.screens.EvaluasiScreen
import com.example.ui.screens.GlosariumScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LabDataScreen
import com.example.ui.screens.LessonDetailScreen
import com.example.ui.screens.MasalahRmeScreen
import com.example.ui.theme.StatistikaRmeTheme

object AppRoutes {
    const val ROUTE_BERANDA = "beranda"
    const val ROUTE_MASALAH_RME = "masalah_rme"
    const val ROUTE_LAB_DATA = "lab_data"
    const val ROUTE_EVALUASI = "evaluasi"
    const val ROUTE_GLOSARIUM = "glosarium"
    const val ROUTE_LESSON = "lesson/{lessonId}"
    fun lessonRoute(lessonId: String) = "lesson/$lessonId"
}

private data class TopLevelNavItem(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topLevelNavItems = listOf(
    TopLevelNavItem(
        route = AppRoutes.ROUTE_BERANDA,
        labelRes = R.string.nav_beranda,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_beranda"
    ),
    TopLevelNavItem(
        route = AppRoutes.ROUTE_MASALAH_RME,
        labelRes = R.string.nav_masalah_rme,
        selectedIcon = Icons.Filled.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        testTag = "nav_masalah_rme"
    ),
    TopLevelNavItem(
        route = AppRoutes.ROUTE_LAB_DATA,
        labelRes = R.string.nav_lab_data,
        selectedIcon = Icons.Filled.Analytics,
        unselectedIcon = Icons.Outlined.Analytics,
        testTag = "nav_lab_data"
    ),
    TopLevelNavItem(
        route = AppRoutes.ROUTE_EVALUASI,
        labelRes = R.string.nav_evaluasi,
        selectedIcon = Icons.Filled.Quiz,
        unselectedIcon = Icons.Outlined.Quiz,
        testTag = "nav_evaluasi"
    ),
    TopLevelNavItem(
        route = AppRoutes.ROUTE_GLOSARIUM,
        labelRes = R.string.nav_glosarium,
        selectedIcon = Icons.Filled.Book,
        unselectedIcon = Icons.Outlined.Book,
        testTag = "nav_glosarium"
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before UI or ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            val viewModel: EModulViewModel = viewModel()
            val progressState by viewModel.progressState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val effectiveDark = progressState.darkModeOverride ?: systemDark

            StatistikaRmeTheme(darkTheme = effectiveDark) {
                StatistikaRmeApp(
                    viewModel = viewModel,
                    isDarkTheme = effectiveDark
                )
            }
        }
    }
}

@Composable
fun StatistikaRmeApp(
    viewModel: EModulViewModel,
    isDarkTheme: Boolean
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isLessonScreen = currentDestination?.route?.startsWith("lesson/") == true

    val progressState by viewModel.progressState.collectAsStateWithLifecycle()
    val labState by viewModel.labState.collectAsStateWithLifecycle()
    val quizState by viewModel.quizState.collectAsStateWithLifecycle()
    val tutorChatState by viewModel.tutorChatState.collectAsStateWithLifecycle()
    val glossaryQuery by viewModel.glossaryQuery.collectAsStateWithLifecycle()
    val glossaryCategory by viewModel.selectedGlossaryCategory.collectAsStateWithLifecycle()
    val glossaryItems by viewModel.filteredGlossary.collectAsStateWithLifecycle()

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useNavRail && !isLessonScreen) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        topLevelNavItems.forEach { item ->
                            val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                            val label = stringResource(item.labelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail && !isLessonScreen) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        topLevelNavItems.forEach { item ->
                            val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                            val label = stringResource(item.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag("${item.testTag}_rail")
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = AppRoutes.ROUTE_BERANDA,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(AppRoutes.ROUTE_BERANDA) {
                        HomeScreen(
                            progress = progressState,
                            isDarkTheme = isDarkTheme,
                            onToggleTheme = { viewModel.toggleDarkMode(isDarkTheme) },
                            onOpenLesson = { lessonId ->
                                navController.navigate(AppRoutes.lessonRoute(lessonId))
                            },
                            onOpenLab = { navigateTopLevel(AppRoutes.ROUTE_LAB_DATA) },
                            onOpenQuiz = { navigateTopLevel(AppRoutes.ROUTE_EVALUASI) }
                        )
                    }

                    composable(AppRoutes.ROUTE_MASALAH_RME) {
                        MasalahRmeScreen(
                            chatState = tutorChatState,
                            onSelectProblem = viewModel::selectRealWorldProblem,
                            onSendMessage = viewModel::sendTutorMessage,
                            onResetChat = viewModel::resetTutorChat,
                            onDismissError = viewModel::dismissTutorError,
                            onLoadIntoLab = { problem ->
                                viewModel.loadProblemIntoLab(problem)
                                navigateTopLevel(AppRoutes.ROUTE_LAB_DATA)
                            }
                        )
                    }

                    composable(
                        route = AppRoutes.ROUTE_LESSON,
                        arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val lessonId = backStackEntry.arguments?.getString("lessonId") ?: "kb1"
                        val lesson = ModuleContentRepository.lessons.firstOrNull { it.id == lessonId }
                            ?: ModuleContentRepository.lessons.first()
                        LessonDetailScreen(
                            lesson = lesson,
                            isCompleted = progressState.completedLessons.contains(lesson.id),
                            onBack = { navController.popBackStack() },
                            onMarkExplorationDone = { viewModel.markExplorationDone(lesson.id) },
                            onToggleCompleted = { done -> viewModel.toggleLessonCompleted(lesson.id, done) },
                            onOpenLab = { navigateTopLevel(AppRoutes.ROUTE_LAB_DATA) }
                        )
                    }

                    composable(AppRoutes.ROUTE_LAB_DATA) {
                        LabDataScreen(
                            labState = labState,
                            onSelectPreset = viewModel::selectLabPreset,
                            onSelectChartMode = viewModel::setLabChartMode,
                            onAddValue = viewModel::addLabValue,
                            onAddOutlier = viewModel::addSampleOutlierToLab,
                            onRemoveAt = viewModel::removeLabValueAt,
                            onClearAll = viewModel::clearLabValues
                        )
                    }

                    composable(AppRoutes.ROUTE_EVALUASI) {
                        EvaluasiScreen(
                            quizState = quizState,
                            progressState = progressState,
                            onSelectAnswer = viewModel::selectQuizAnswer,
                            onGoToQuestion = viewModel::goToQuizQuestion,
                            onSubmitQuiz = viewModel::submitQuiz,
                            onResetQuiz = viewModel::resetQuiz
                        )
                    }

                    composable(AppRoutes.ROUTE_GLOSARIUM) {
                        GlosariumScreen(
                            query = glossaryQuery,
                            selectedCategory = glossaryCategory,
                            items = glossaryItems,
                            onQueryChange = viewModel::updateGlossaryQuery,
                            onSelectCategory = viewModel::selectGlossaryCategory
                        )
                    }
                }
            }
        }
    }
}
