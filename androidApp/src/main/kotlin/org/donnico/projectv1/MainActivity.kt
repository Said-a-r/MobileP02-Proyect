package org.donnico.projectv1

import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.os.LocaleList
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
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
                setLocale(Locale.forLanguageTag(if (language == "es") "es-BO" else language))
            }
            newBase.createConfigurationContext(configuration)
        }
        super.attachBaseContext(context)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        val darkTheme = getSharedPreferences(THEME_PREFERENCES, MODE_PRIVATE).getBoolean(DARK_THEME_KEY, false)
        applySystemBars(darkTheme)
        super.onCreate(savedInstanceState)

        setContent {
            App(
                onLanguageSelected = ::setAppLanguage,
                initialDarkTheme = darkTheme,
                onDarkThemeChanged = ::saveDarkTheme,
            )
        }
    }

    private fun saveDarkTheme(darkTheme: Boolean) {
        getSharedPreferences(THEME_PREFERENCES, MODE_PRIVATE).edit()
            .putBoolean(DARK_THEME_KEY, darkTheme)
            .apply()
        applySystemBars(darkTheme)
    }

    // Iconos claros de la barra de estado en modo oscuro y oscuros en modo claro.
    private fun applySystemBars(darkTheme: Boolean) {
        val style = if (darkTheme) {
            SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        } else {
            SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
        }
        enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
    }

    private companion object {
        const val THEME_PREFERENCES = "app_theme"
        const val DARK_THEME_KEY = "dark_theme"
    }

    private fun setAppLanguage(languageTag: String) {
        val regionalTag = if (languageTag == "es") "es-BO" else languageTag
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val localeManager = getSystemService(LocaleManager::class.java)
            localeManager?.applicationLocales = LocaleList.forLanguageTags(regionalTag)
        } else {
            getSharedPreferences("app_language", MODE_PRIVATE).edit()
                .putString("language", regionalTag)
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
