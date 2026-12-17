package com.diandian.bookkeeping

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.diandian.bookkeeping.core.data.repository.AuthRepository
import com.diandian.bookkeeping.core.data.settings.ThemePreferences
import com.diandian.bookkeeping.core.model.ThemeMode
import com.diandian.bookkeeping.core.ui.theme.DiandianTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var dataInitializer: DataInitializer

    @Inject
    lateinit var themePreferences: ThemePreferences

    @Inject
    lateinit var authRepository: AuthRepository

    @Inject
    lateinit var userPreferences: com.diandian.bookkeeping.core.data.settings.UserPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        var isReady = false
        lifecycleScope.launch {
            dataInitializer.initializeDefaultData()
            isReady = true
        }

        splashScreen.setKeepOnScreenCondition { !isReady }

        setContent {
            val themeMode = themePreferences.themeMode
                .collectAsStateWithLifecycle(initialValue = ThemeMode.SYSTEM)

            DiandianTheme(themeMode = themeMode.value) {
                MainScreen(
                    authRepository = authRepository,
                    userPreferences = userPreferences,
                )
            }
        }
    }
}
