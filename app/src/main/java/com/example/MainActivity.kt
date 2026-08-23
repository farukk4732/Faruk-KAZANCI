package com.example

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.example.ui.components.BiometricLockScreen
import com.example.ui.screens.dhikr.DhikrScreen
import com.example.ui.screens.prayer.PrayerTimesScreen
import com.example.ui.screens.profile.ProfileScreen
import com.example.ui.screens.qibla.QiblaCompassScreen
import com.example.ui.screens.quran.QuranScreen
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.screens.tracker.TrackerScreen
import com.example.ui.theme.*
import com.example.ui.viewmodel.*

data class NavItem(
    val screen: AppScreen,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

class MainActivity : FragmentActivity() {

    private val mainViewModel: MainViewModel by viewModels()
    private val quranViewModel: QuranViewModel by viewModels()
    private val dhikrViewModel: DhikrViewModel by viewModels()
    private val trackerViewModel: TrackerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val appSettings by mainViewModel.appSettings.collectAsState()
            val currentScreen by mainViewModel.currentScreen.collectAsState()
            val isAppLocked by mainViewModel.isAppLocked.collectAsState()

            AppTheme(
                themeMode = appSettings.themeMode,
                themeAccent = appSettings.themeAccent
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (isAppLocked) {
                        BiometricLockScreen(
                            activity = this@MainActivity,
                            onUnlockSuccess = { mainViewModel.unlockApp() },
                            onVerifyPin = { pin -> mainViewModel.verifyPin(pin) }
                        )
                    } else {
                        MainAppContent(
                            currentScreen = currentScreen,
                            onNavigate = { mainViewModel.navigateTo(it) },
                            mainViewModel = mainViewModel,
                            quranViewModel = quranViewModel,
                            dhikrViewModel = dhikrViewModel,
                            trackerViewModel = trackerViewModel
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MainAppContent(
    currentScreen: AppScreen,
    onNavigate: (AppScreen) -> Unit,
    mainViewModel: MainViewModel,
    quranViewModel: QuranViewModel,
    dhikrViewModel: DhikrViewModel,
    trackerViewModel: TrackerViewModel
) {
    val navItems = remember {
        listOf(
            NavItem(AppScreen.PRAYER_TIMES, "Vakitler", Icons.Filled.AccessTime, Icons.Outlined.AccessTime),
            NavItem(AppScreen.QIBLA, "Kıble", Icons.Filled.Explore, Icons.Outlined.Explore),
            NavItem(AppScreen.QURAN, "Kur'an", Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
            NavItem(AppScreen.DHIKR, "Zikir", Icons.Filled.TouchApp, Icons.Outlined.TouchApp),
            NavItem(AppScreen.TRACKER, "İbadet", Icons.Filled.EventAvailable, Icons.Outlined.EventAvailable),
            NavItem(AppScreen.PROFILE, "Profil", Icons.Filled.Person, Icons.Outlined.Person)
        )
    }

    val showBottomBar = currentScreen != AppScreen.SETTINGS

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    tonalElevation = 8.dp,
                    containerColor = ImmersiveBackground,
                    contentColor = ImmersiveTextPrimary,
                    modifier = Modifier.border(
                        width = 1.dp,
                        color = ImmersiveOutline.copy(alpha = 0.30f)
                    )
                ) {
                    navItems.forEach { item ->
                        val isSelected = currentScreen == item.screen
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { onNavigate(item.screen) },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.title
                                )
                            },
                            label = { Text(item.title) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = ImmersivePrimary,
                                selectedTextColor = ImmersivePrimary,
                                indicatorColor = ImmersiveSecondaryContainer,
                                unselectedIconColor = ImmersiveTextSecondary,
                                unselectedTextColor = ImmersiveTextSecondary
                            ),
                            modifier = Modifier.testTag("nav_${item.screen.name.lowercase()}")
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Crossfade(targetState = currentScreen, label = "screen_transition") { screen ->
                when (screen) {
                    AppScreen.PRAYER_TIMES -> PrayerTimesScreen(
                        viewModel = mainViewModel,
                        onNavigateToSettings = { onNavigate(AppScreen.SETTINGS) }
                    )
                    AppScreen.QIBLA -> QiblaCompassScreen(viewModel = mainViewModel)
                    AppScreen.QURAN -> QuranScreen(viewModel = quranViewModel)
                    AppScreen.DHIKR -> DhikrScreen(viewModel = dhikrViewModel)
                    AppScreen.TRACKER -> TrackerScreen(viewModel = trackerViewModel)
                    AppScreen.PROFILE -> ProfileScreen(
                        viewModel = mainViewModel,
                        onNavigateToSettings = { onNavigate(AppScreen.SETTINGS) }
                    )
                    AppScreen.SETTINGS -> SettingsScreen(
                        viewModel = mainViewModel,
                        onBack = { onNavigate(AppScreen.PRAYER_TIMES) }
                    )
                }
            }
        }
    }
}
