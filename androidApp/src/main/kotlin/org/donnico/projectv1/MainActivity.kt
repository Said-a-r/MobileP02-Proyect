package org.donnico.projectv1

import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.os.LocaleList
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            super.attachBaseContext(newBase)
            return
        }

        val language = newBase.getSharedPreferences("app_language", MODE_PRIVATE)
            .getString("language", null)
        val context = if (language == null) {
            newBase
        } else {
            val configuration = Configuration(newBase.resources.configuration).apply {
                setLocale(Locale.forLanguageTag(language))
            }
            newBase.createConfigurationContext(configuration)
        }
        super.attachBaseContext(context)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            App(onLanguageSelected = ::setAppLanguage)
        }
    }

    private fun setAppLanguage(languageTag: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val localeManager = getSystemService(LocaleManager::class.java)
            localeManager?.applicationLocales = LocaleList.forLanguageTags(languageTag)
        } else {
            getSharedPreferences("app_language", MODE_PRIVATE).edit()
                .putString("language", languageTag)
                .apply()
            recreate()
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
