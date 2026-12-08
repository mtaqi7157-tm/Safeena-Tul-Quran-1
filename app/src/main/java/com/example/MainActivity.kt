package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.SeedState
import com.example.ui.components.PersistentAudioPlayerBar
import com.example.ui.navigation.SafeenatRoutes
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.AdminViewModel
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as SafeenatApplication
        setContent {
            val mainViewModel: MainViewModel = viewModel(
                factory = MainViewModel.Factory(app.repository, app.seeder, app.audioController)
            )
            val adminViewModel: AdminViewModel = viewModel(
                factory = AdminViewModel.Factory(app.repository)
            )

            val readerSettings by mainViewModel.readerSettings.collectAsStateWithLifecycle()
            val cmsSettings by mainViewModel.cmsSettings.collectAsStateWithLifecycle()
            val seedState by mainViewModel.seedState.collectAsStateWithLifecycle()

            SafeenatUlQuranTheme(
                darkTheme = readerSettings.isDarkMode,
                primaryGreenColor = Color(cmsSettings.primaryGreenHex),
                goldAccentColor = Color(cmsSettings.goldAccentHex)
            ) {
                when (val s = seedState) {
                    is SeedState.Loading -> QuranLoadingSplash()
                    is SeedState.Error -> {
                        Box(
                            modifier = Modifier.fillMaxSize().padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Error loading Quran dataset: ${s.message}", color = MaterialTheme.colorScheme.error)
                        }
                    }
                    is SeedState.Ready -> SafeenatAppShell(mainViewModel, adminViewModel)
                }
            }
        }
    }
}

@Composable
private fun QuranLoadingSplash() {
    val colors = LocalSafeenaColors.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.headerGreen),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = "سفینۃ القرآن",
                fontFamily = UrduNastaliqFontFamily,
                fontSize = 36.sp,
                color = colors.goldAccent
            )
            Text(
                text = "SAFEENAT-UL-QURAN",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
            Text(
                text = "Preparing 114 Surahs & 6,236 Ayahs with Jalandhry Translation...",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )
            CircularProgressIndicator(color = colors.goldAccent)
        }
    }
}

private data class BottomNavTab(
    val label: String,
    val icon: ImageVector,
    val route: String,
    val testTag: String
)

@Composable
private fun SafeenatAppShell(
    mainViewModel: MainViewModel,
    adminViewModel: AdminViewModel
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val readerSettings by mainViewModel.readerSettings.collectAsStateWithLifecycle()
    val progress by mainViewModel.readingProgress.collectAsStateWithLifecycle()
    val cms by mainViewModel.cmsSettings.collectAsStateWithLifecycle()
    val surahs by mainViewModel.surahs.collectAsStateWithLifecycle()
    val juzList by mainViewModel.juzSummaries.collectAsStateWithLifecycle()
    val bookmarks by mainViewModel.bookmarks.collectAsStateWithLifecycle()
    val duas by mainViewModel.publishedDuas.collectAsStateWithLifecycle()
    val hadiths by mainViewModel.publishedHadiths.collectAsStateWithLifecycle()
    val calendarEvents by mainViewModel.calendarEvents.collectAsStateWithLifecycle()
    val announcements by mainViewModel.announcements.collectAsStateWithLifecycle()
    val reciters by mainViewModel.enabledReciters.collectAsStateWithLifecycle()
    val dailyAyah by mainViewModel.dailyAyah.collectAsStateWithLifecycle()
    val dailyHadith by mainViewModel.dailyHadith.collectAsStateWithLifecycle()
    val dailyDua by mainViewModel.dailyDua.collectAsStateWithLifecycle()
    val audioState by mainViewModel.audioState.collectAsStateWithLifecycle()
    val searchQuery by mainViewModel.searchQuery.collectAsStateWithLifecycle()
    val isSearching by mainViewModel.isSearching.collectAsStateWithLifecycle()
    val searchResults by mainViewModel.searchResults.collectAsStateWithLifecycle()

    val topTabs = remember {
        listOf(
            BottomNavTab("Home", Icons.Filled.Home, SafeenatRoutes.HOME, "nav_home"),
            BottomNavTab("Surahs", Icons.AutoMirrored.Filled.MenuBook, SafeenatRoutes.SURAH_INDEX, "nav_surahs"),
            BottomNavTab("Paras", Icons.Filled.ViewModule, SafeenatRoutes.PARA_INDEX, "nav_paras"),
            BottomNavTab("Duas", Icons.Filled.Favorite, SafeenatRoutes.DUA_AZKAR, "nav_duas"),
            BottomNavTab("Saved", Icons.Filled.Bookmark, SafeenatRoutes.BOOKMARKS, "nav_bookmarks")
        )
    }

    val showPrimaryNav = currentRoute in topTabs.map { it.route }

    val openReader: (Int, Int) -> Unit = { surahId, ayahNum ->
        navController.navigate(SafeenatRoutes.reader(surahId, ayahNum)) {
            launchSingleTop = true
        }
    }

    val navigateTab: (String) -> Unit = { route ->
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

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavRail && showPrimaryNav) {
                NavigationRail(
                    containerColor = LocalSafeenaColors.current.headerGreen,
                    contentColor = Color.White,
                    modifier = Modifier.statusBarsPadding().navigationBarsPadding()
                ) {
                    Spacer(Modifier.height(12.dp))
                    topTabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateTab(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = LocalSafeenaColors.current.headerGreen,
                                selectedTextColor = LocalSafeenaColors.current.goldAccent,
                                indicatorColor = LocalSafeenaColors.current.goldAccent,
                                unselectedIconColor = Color.White.copy(alpha = 0.8f),
                                unselectedTextColor = Color.White.copy(alpha = 0.8f)
                            ),
                            modifier = Modifier.testTag(tab.testTag)
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                bottomBar = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        PersistentAudioPlayerBar(
                            audioState = audioState,
                            onTogglePlayPause = { mainViewModel.togglePlayPause() },
                            onPreviousAyah = { mainViewModel.previousAyahAudio() },
                            onNextAyah = { mainViewModel.nextAyahAudio() },
                            onSeek = { mainViewModel.seekAudio(it) },
                            onVolumeChange = { mainViewModel.setAudioVolume(it) },
                            onSpeedChange = { mainViewModel.setPlaybackSpeed(it) },
                            onCycleRepeat = { mainViewModel.cycleRepeatMode() },
                            onDismiss = { mainViewModel.dismissAudioPlayer() },
                            modifier = if (!useNavRail && showPrimaryNav) Modifier else Modifier.navigationBarsPadding()
                        )
                        if (!useNavRail && showPrimaryNav) {
                            NavigationBar(
                                containerColor = LocalSafeenaColors.current.headerGreen,
                                contentColor = Color.White,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                topTabs.forEach { tab ->
                                    val selected = currentRoute == tab.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTab(tab.route) },
                                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                                        label = { Text(tab.label) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = LocalSafeenaColors.current.headerGreen,
                                            selectedTextColor = LocalSafeenaColors.current.goldAccent,
                                            indicatorColor = LocalSafeenaColors.current.goldAccent,
                                            unselectedIconColor = Color.White.copy(alpha = 0.78f),
                                            unselectedTextColor = Color.White.copy(alpha = 0.78f)
                                        ),
                                        modifier = Modifier.testTag(tab.testTag)
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = SafeenatRoutes.HOME,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = innerPadding.calculateBottomPadding())
                ) {
                    composable(SafeenatRoutes.HOME) {
                        HomeDashboardScreen(
                            cms = cms,
                            progress = progress,
                            dailyAyah = dailyAyah,
                            dailyHadith = dailyHadith,
                            dailyDua = dailyDua,
                            announcements = announcements,
                            isDarkMode = readerSettings.isDarkMode,
                            onToggleDarkMode = { mainViewModel.setDarkMode(it) },
                            onNavigate = { route -> navController.navigate(route) { launchSingleTop = true } },
                            onOpenReader = openReader
                        )
                    }

                    composable(SafeenatRoutes.SURAH_INDEX) {
                        SurahIndexScreen(
                            surahs = surahs,
                            onBack = null,
                            onOpenSurah = { surahId -> openReader(surahId, 1) },
                            onPlaySurah = { surah -> mainViewModel.playFullSurah(surah) }
                        )
                    }

                    composable(SafeenatRoutes.PARA_INDEX) {
                        ParaIndexScreen(
                            juzList = juzList,
                            onBack = null,
                            onOpenJuz = { surahId, ayahNum -> openReader(surahId, ayahNum) }
                        )
                    }

                    composable(
                        route = SafeenatRoutes.READER_PATTERN,
                        arguments = listOf(
                            navArgument("surahId") { type = NavType.IntType },
                            navArgument("ayahNumber") {
                                type = NavType.IntType
                                defaultValue = 1
                            }
                        )
                    ) { entry ->
                        val sId = (entry.arguments?.getInt("surahId") ?: 1).coerceIn(1, 114)
                        val aNum = (entry.arguments?.getInt("ayahNumber") ?: 1).coerceAtLeast(1)
                        QuranReaderScreen(
                            surahId = sId,
                            initialAyahNumber = aNum,
                            viewModel = mainViewModel,
                            readerSettings = readerSettings,
                            bookmarks = bookmarks,
                            reciters = reciters,
                            audioState = audioState,
                            onBack = { navController.popBackStack() },
                            onNavigateToSurah = { nextSurahId, nextAyah ->
                                navController.navigate(SafeenatRoutes.reader(nextSurahId, nextAyah)) {
                                    popUpTo(SafeenatRoutes.READER_PATTERN) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(SafeenatRoutes.SEARCH) {
                        SearchScreen(
                            query = searchQuery,
                            isSearching = isSearching,
                            results = searchResults,
                            onQueryChange = { mainViewModel.updateSearchQuery(it) },
                            onBack = { navController.popBackStack() },
                            onOpenReader = openReader
                        )
                    }

                    composable(SafeenatRoutes.DUA_AZKAR) {
                        DuaAzkarScreen(
                            duas = duas,
                            onBack = null,
                            onToggleBookmark = { mainViewModel.toggleDuaBookmark(it) },
                            onPlayAudio = { mainViewModel.playDuaAudio(it) }
                        )
                    }

                    composable(SafeenatRoutes.BOOKMARKS) {
                        BookmarksScreen(
                            bookmarks = bookmarks,
                            bookmarkedDuas = duas.filter { it.isBookmarked },
                            onBack = null,
                            onOpenReader = openReader,
                            onRemoveBookmark = { sId, aNum -> mainViewModel.removeBookmark(sId, aNum) },
                            onToggleDuaBookmark = { mainViewModel.toggleDuaBookmark(it) }
                        )
                    }

                    composable(SafeenatRoutes.DAILY_AYAH) {
                        DailyAyahScreen(
                            dailyAyah = dailyAyah,
                            onBack = { navController.popBackStack() },
                            onOpenInReader = openReader
                        )
                    }

                    composable(SafeenatRoutes.DAILY_HADITH) {
                        DailyHadithScreen(
                            hadiths = hadiths,
                            featuredHadithId = cms.dailyHadithId,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(SafeenatRoutes.CALENDAR) {
                        IslamicCalendarScreen(
                            events = calendarEvents,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(SafeenatRoutes.ABOUT) {
                        AboutScreen(cms = cms, onBack = { navController.popBackStack() })
                    }

                    composable(SafeenatRoutes.CONTACT) {
                        ContactScreen(cms = cms, onBack = { navController.popBackStack() })
                    }

                    composable(SafeenatRoutes.PRIVACY) {
                        PrivacyPolicyScreen(cms = cms, onBack = { navController.popBackStack() })
                    }

                    composable(SafeenatRoutes.ADMIN) {
                        AdminPanelScreen(
                            adminViewModel = adminViewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
