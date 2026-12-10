package org.donnico.projectv1

import android.app.LocaleManager
import android.os.Build
import android.os.Bundle
import android.os.LocaleList
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            App(
                onLanguageSelected = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    ::setAppLanguage
                } else {
                    null
                },
            )
        }
    }

    private fun setAppLanguage(languageTag: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val localeManager = getSystemService(LocaleManager::class.java)
            localeManager?.applicationLocales = LocaleList.forLanguageTags(languageTag)
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}