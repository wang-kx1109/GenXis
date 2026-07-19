package com.genxis.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.genxis.app.data.ProfileRepository
import com.genxis.app.onboarding.OnboardingScript
import com.genxis.app.ui.AppNavHost
import com.genxis.app.ui.theme.GenXisTheme

class MainActivity : ComponentActivity() {

    private val appViewModel: AppViewModel by viewModels {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val script = OnboardingScript.load(applicationContext)
                val repo = ProfileRepository(applicationContext)
                return AppViewModel(script, repo) as T
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GenXisTheme {
                AppNavHost(appViewModel)
            }
        }
    }
}
