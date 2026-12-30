package com.procraftkrd.zhmyrar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.procraftkrd.zhmyrar.ui.i18n.AppLanguage
import com.procraftkrd.zhmyrar.ui.screens.MainScreen
import com.procraftkrd.zhmyrar.ui.theme.AppColorPalette
import com.procraftkrd.zhmyrar.ui.theme.AppDisplayScale
import com.procraftkrd.zhmyrar.ui.theme.ThemeMode
import com.procraftkrd.zhmyrar.ui.theme.ZhmyrarTheme
import com.procraftkrd.zhmyrar.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val paletteKey by viewModel.colorPaletteKey.collectAsState()
            val themeModeKey by viewModel.themeMode.collectAsState()
            val languageCode by viewModel.languageCode.collectAsState()
            val displayScaleKey by viewModel.displayScaleKey.collectAsState()

            ZhmyrarTheme(
                colorPalette = AppColorPalette.fromKey(paletteKey),
                themeMode = ThemeMode.fromKey(themeModeKey),
                language = AppLanguage.fromCode(languageCode),
                displayScale = AppDisplayScale.fromKey(displayScaleKey)
            ) {
                MainScreen(viewModel = viewModel)
            }
        }
    }
}
