package com.seatech.mybudgettracker

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ViewModelProvider
import com.seatech.mybudgettracker.navigation.AppNavigation
import com.seatech.mybudgettracker.presentation.auth.AuthScreen
import com.seatech.mybudgettracker.presentation.auth.AuthViewModel
import com.seatech.mybudgettracker.presentation.theme.MyBudgetTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    private val authViewModel: AuthViewModel by lazy {
        ViewModelProvider(this)[AuthViewModel::class.java]
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContent {
            val settings by authViewModel.settings.collectAsState()
            MyBudgetTheme(settings.themeMode) {
                val locked by authViewModel.locked.collectAsState()
                if (locked) {
                    AuthScreen(authViewModel)
                } else {
                    AppNavigation(onLockNow = { authViewModel.lockOnBackground() })
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        authViewModel.lockOnBackground()
    }
}
