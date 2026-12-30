package com.example

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.screens.MainScreen
import com.example.screens.OnboardingScreen
import com.example.screens.SplashScreen
import com.example.ui.localization.AppLanguageProvider
import com.example.ui.theme.EternoTheme
import com.example.util.AppPreferences
import com.example.util.PreferenceKeys
import com.example.viewmodel.AppSettingsViewModel
import com.example.viewmodel.EternoViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: EternoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val appSettingsViewModel: AppSettingsViewModel = viewModel()

            EternoTheme {
                AppLanguageProvider(appSettingsViewModel) {
                    Surface(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        val context = LocalContext.current
                        LaunchedEffect(context) {
                            AppPreferences.initialize(context)
                            appSettingsViewModel.setLanguage(AppPreferences.selectedLanguage.value)
                        }
                        var isSplashVisible by remember { mutableStateOf(true) }
                        var isOnboardingCompleted by remember {
                            mutableStateOf(
                                context.getSharedPreferences(PreferenceKeys.PREFS_NAME, Context.MODE_PRIVATE)
                                    .getBoolean(PreferenceKeys.KEY_ONBOARDING_COMPLETED, false)
                            )
                        }

                        if (isSplashVisible) {
                            SplashScreen(
                                onSplashFinished = {
                                    isSplashVisible = false
                                }
                            )
                        } else if (!isOnboardingCompleted) {
                            OnboardingScreen(
                                onOnboardingFinished = {
                                    isOnboardingCompleted = true
                                }
                            )
                        } else {
                            MainScreen(viewModel = viewModel, appSettingsViewModel = appSettingsViewModel)
                        }
                    }
                }
            }
        }
    }
}
