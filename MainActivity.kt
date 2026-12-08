package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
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
import com.example.model.ExamTrack
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ExamResultScreen
import com.example.ui.screens.ExamRunnerScreen
import com.example.ui.screens.ExamsHubScreen
import com.example.ui.screens.LeaderboardResultsScreen
import com.example.ui.screens.NotePdfViewerScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.StudyHubScreen
import com.example.ui.screens.VideoPlayerScreen
import com.example.ui.theme.IceBlueContainer
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBluePrimary
import com.example.ui.theme.SmartEducationTheme
import com.example.ui.viewmodel.SmartEducationViewModel
import com.example.util.AppStrings

private object Routes {
  const val DASHBOARD = "dashboard"
  const val STUDY = "study"
  const val EXAMS = "exams"
  const val LEADERBOARD = "leaderboard"
  const val PROFILE = "profile"
  const val EXAM_RUNNER = "exam_runner"
  const val EXAM_RESULT = "exam_result"
  const val NOTE_VIEWER = "note_viewer/{noteId}"
  const val VIDEO_PLAYER = "video_player/{videoId}"
}

private data class BottomNavTab(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String
)

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      SmartEducationTheme {
        SmartEducationApp()
      }
    }
  }
}

@Composable
fun SmartEducationApp() {
  val context = LocalContext.current
  val viewModel: SmartEducationViewModel = viewModel(factory = SmartEducationViewModel.factory(context))

  val language by viewModel.language.collectAsStateWithLifecycle()
  val activeStudent by viewModel.activeStudent.collectAsStateWithLifecycle()
  val authUiState by viewModel.authUiState.collectAsStateWithLifecycle()
  val filterState by viewModel.filterState.collectAsStateWithLifecycle()
  val filteredExams by viewModel.filteredExams.collectAsStateWithLifecycle()
  val filteredNotes by viewModel.filteredNotes.collectAsStateWithLifecycle()
  val filteredVideos by viewModel.filteredVideos.collectAsStateWithLifecycle()
  val attempts by viewModel.attempts.collectAsStateWithLifecycle()
  val progressList by viewModel.progressList.collectAsStateWithLifecycle()
  val leaderboard by viewModel.leaderboard.collectAsStateWithLifecycle()
  val activeExam by viewModel.activeExam.collectAsStateWithLifecycle()
  val latestResult by viewModel.latestResult.collectAsStateWithLifecycle()
  val pdfResult by viewModel.pdfResult.collectAsStateWithLifecycle()
  val isGeneratingPdf by viewModel.isGeneratingPdf.collectAsStateWithLifecycle()

  val student = activeStudent
  if (student == null) {
    AuthScreen(
      language = language,
      authUiState = authUiState,
      onToggleLanguage = viewModel::toggleLanguage,
      onLogin = viewModel::login,
      onDemoLogin = viewModel::loginDemo,
      onRegister = viewModel::register,
      onClearError = viewModel::clearAuthError
    )
    return
  }

  val navController = rememberNavController()
  val strings = AppStrings.of(language)
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentDestination = navBackStackEntry?.destination
  val topLevelRoutes = setOf(
    Routes.DASHBOARD,
    Routes.STUDY,
    Routes.EXAMS,
    Routes.LEADERBOARD,
    Routes.PROFILE
  )
  val showChrome = currentDestination?.route in topLevelRoutes

  val tabs = listOf(
    BottomNavTab(Routes.DASHBOARD, strings.navDashboard, Icons.Rounded.Home, Icons.Outlined.Home, "nav_dashboard"),
    BottomNavTab(Routes.STUDY, strings.navStudy, Icons.Rounded.AutoStories, Icons.Outlined.AutoStories, "nav_study"),
    BottomNavTab(Routes.EXAMS, strings.navExams, Icons.Rounded.Quiz, Icons.Outlined.Quiz, "nav_exams"),
    BottomNavTab(Routes.LEADERBOARD, strings.navLeaderboard, Icons.Rounded.EmojiEvents, Icons.Outlined.EmojiEvents, "nav_leaderboard"),
    BottomNavTab(Routes.PROFILE, strings.navProfile, Icons.Rounded.Person, Icons.Outlined.Person, "nav_profile")
  )

  fun navigateTab(route: String) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  fun launchExam(examId: String) {
    viewModel.startExam(examId)
    navController.navigate(Routes.EXAM_RUNNER) {
      launchSingleTop = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val isExpanded = maxWidth >= 840.dp

    Scaffold(
      contentWindowInsets = WindowInsets(0, 0, 0, 0),
      bottomBar = {
        if (showChrome && !isExpanded) {
          NavigationBar(
            containerColor = PureWhite,
            tonalElevation = 4.dp
          ) {
            tabs.forEach { tab ->
              val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
              NavigationBarItem(
                selected = selected,
                onClick = { navigateTab(tab.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = tab.label
                  )
                },
                label = {
                  Text(
                    text = tab.label,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                },
                colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = RoyalBluePrimary,
                  selectedTextColor = RoyalBluePrimary,
                  indicatorColor = IceBlueContainer
                ),
                modifier = Modifier.testTag(tab.testTag)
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
        if (showChrome && isExpanded) {
          NavigationRail(containerColor = PureWhite) {
            tabs.forEach { tab ->
              val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
              NavigationRailItem(
                selected = selected,
                onClick = { navigateTab(tab.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = tab.label
                  )
                },
                label = { Text(tab.label) },
                colors = NavigationRailItemDefaults.colors(
                  selectedIconColor = RoyalBluePrimary,
                  selectedTextColor = RoyalBluePrimary,
                  indicatorColor = IceBlueContainer
                ),
                modifier = Modifier.testTag(tab.testTag)
              )
            }
          }
        }

        Box(modifier = Modifier.weight(1f)) {
          NavHost(
            navController = navController,
            startDestination = Routes.DASHBOARD
          ) {
            composable(Routes.DASHBOARD) {
              DashboardScreen(
                student = student,
                language = language,
                attempts = attempts,
                featuredExams = viewModel.allExams,
                onToggleLanguage = viewModel::toggleLanguage,
                onOpenClassExplorer = { cls ->
                  viewModel.resetFilters()
                  viewModel.setClassFilter(cls)
                  navigateTab(Routes.STUDY)
                },
                onOpenBoardExams = { board ->
                  viewModel.resetFilters()
                  viewModel.setBoardFilter(board)
                  navigateTab(Routes.EXAMS)
                },
                onOpenCompetitiveTrack = { track ->
                  viewModel.resetFilters()
                  viewModel.setTrackFilter(track)
                  navigateTab(Routes.EXAMS)
                },
                onOpenSubject = { subject ->
                  viewModel.resetFilters()
                  viewModel.setSubjectFilter(subject)
                  navigateTab(Routes.STUDY)
                },
                onOpenExamsTab = { navigateTab(Routes.EXAMS) },
                onOpenStudyTab = { navigateTab(Routes.STUDY) },
                onOpenLeaderboardTab = { navigateTab(Routes.LEADERBOARD) },
                onStartExam = ::launchExam
              )
            }

            composable(Routes.STUDY) {
              StudyHubScreen(
                language = language,
                filterState = filterState,
                notes = filteredNotes,
                videos = filteredVideos,
                pyqs = filteredExams,
                progressList = progressList,
                onToggleLanguage = viewModel::toggleLanguage,
                onSelectClass = viewModel::setClassFilter,
                onSelectBoard = viewModel::setBoardFilter,
                onSelectTrack = viewModel::setTrackFilter,
                onSelectSubject = viewModel::setSubjectFilter,
                onOpenNote = { noteId ->
                  viewModel.clearPdfPreview()
                  navController.navigate("note_viewer/$noteId")
                },
                onOpenVideo = { videoId ->
                  navController.navigate("video_player/$videoId")
                },
                onStartPyq = ::launchExam,
                onToggleBookmark = viewModel::toggleBookmark
              )
            }

            composable(Routes.EXAMS) {
              ExamsHubScreen(
                language = language,
                filterState = filterState,
                exams = filteredExams,
                onToggleLanguage = viewModel::toggleLanguage,
                onSelectClass = viewModel::setClassFilter,
                onSelectBoard = viewModel::setBoardFilter,
                onSelectTrack = viewModel::setTrackFilter,
                onSelectSubject = viewModel::setSubjectFilter,
                onStartExam = ::launchExam
              )
            }

            composable(Routes.LEADERBOARD) {
              LeaderboardResultsScreen(
                language = language,
                leaderboard = leaderboard,
                attempts = attempts,
                onToggleLanguage = viewModel::toggleLanguage,
                onOpenAttemptResult = { attempt ->
                  if (viewModel.openAttemptAsResult(attempt)) {
                    navController.navigate(Routes.EXAM_RESULT)
                  }
                }
              )
            }

            composable(Routes.PROFILE) {
              ProfileScreen(
                student = student,
                language = language,
                onSaveProfile = viewModel::updateProfile,
                onLogout = viewModel::logout
              )
            }

            composable(Routes.EXAM_RUNNER) {
              val examState = activeExam
              val resultState = latestResult
              if (examState != null) {
                ExamRunnerScreen(
                  examState = examState,
                  language = language,
                  onToggleLanguage = viewModel::toggleLanguage,
                  onSelectAnswer = viewModel::selectAnswer,
                  onGoToQuestion = viewModel::goToQuestion,
                  onToggleReview = viewModel::toggleReviewFlag,
                  onSubmitExam = {
                    viewModel.submitActiveExam {
                      navController.navigate(Routes.EXAM_RESULT) {
                        popUpTo(Routes.EXAM_RUNNER) { inclusive = true }
                      }
                    }
                  },
                  onExitWithoutSaving = {
                    viewModel.cancelActiveExam()
                    navController.popBackStack()
                  }
                )
              } else if (resultState != null) {
                ExamResultScreen(
                  result = resultState,
                  language = language,
                  onToggleLanguage = viewModel::toggleLanguage,
                  onBackToDashboard = {
                    navController.popBackStack(Routes.DASHBOARD, inclusive = false)
                  }
                )
              }
            }

            composable(Routes.EXAM_RESULT) {
              val resultState = latestResult
              if (resultState != null) {
                ExamResultScreen(
                  result = resultState,
                  language = language,
                  onToggleLanguage = viewModel::toggleLanguage,
                  onBackToDashboard = {
                    navController.popBackStack(Routes.DASHBOARD, inclusive = false)
                  }
                )
              }
            }

            composable(
              route = Routes.NOTE_VIEWER,
              arguments = listOf(navArgument("noteId") { type = NavType.StringType })
            ) { entry ->
              val noteId = entry.arguments?.getString("noteId").orEmpty()
              val note = viewModel.getNoteById(noteId)
              if (note != null) {
                val isCompleted = progressList.any { it.itemType == "NOTE" && it.itemId == note.id && it.isCompleted }
                NotePdfViewerScreen(
                  note = note,
                  language = language,
                  isCompleted = isCompleted,
                  isGeneratingPdf = isGeneratingPdf,
                  pdfResult = pdfResult,
                  onToggleLanguage = viewModel::toggleLanguage,
                  onGeneratePdf = { viewModel.generatePdfForNote(context, note) },
                  onMarkCompleted = { viewModel.markCompleted(note.id, "NOTE") },
                  onBack = { navController.popBackStack() }
                )
              }
            }

            composable(
              route = Routes.VIDEO_PLAYER,
              arguments = listOf(navArgument("videoId") { type = NavType.StringType })
            ) { entry ->
              val videoId = entry.arguments?.getString("videoId").orEmpty()
              val video = viewModel.getVideoById(videoId)
              if (video != null) {
                val isCompleted = progressList.any { it.itemType == "VIDEO" && it.itemId == video.id && it.isCompleted }
                VideoPlayerScreen(
                  video = video,
                  language = language,
                  isCompleted = isCompleted,
                  onToggleLanguage = viewModel::toggleLanguage,
                  onMarkCompleted = { viewModel.markCompleted(video.id, "VIDEO") },
                  onBack = { navController.popBackStack() }
                )
              }
            }
          }
        }
      }
    }
  }
}
