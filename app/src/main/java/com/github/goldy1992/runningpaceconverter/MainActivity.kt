package com.github.goldy1992.runningpaceconverter

import android.content.Context
import android.content.ContextWrapper
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.github.goldy1992.runningpaceconverter.ui.theme.RunningpaceconverterTheme
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : ComponentActivity() {
    private lateinit var languageManager: LanguageManager

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        languageManager = LanguageManager(this)
        enableEdgeToEdge()
        setContent {
            val scope = rememberCoroutineScope()
            val languageCode by languageManager.languageFlow.collectAsState(initial = "en")
            
            val systemTheme = isSystemInDarkTheme()
            var userThemePreference by rememberSaveable { mutableStateOf<Boolean?>(null) }
            val useDarkTheme = userThemePreference ?: systemTheme

            CompositionLocalProvider(LocalContext provides updateResources(LocalContext.current, languageCode)) {
                RunningpaceconverterTheme(darkTheme = useDarkTheme) {
                    Scaffold(
                        topBar = {
                            TopAppBar(
                                title = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
//                                        Icon(
//                                            painter = painterResource(id = R.drawable.ic_running_logo),
//                                            contentDescription = null,
//                                            modifier = Modifier.size(32.dp),
//                                            tint = MaterialTheme.colorScheme.primary
//                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = stringResource(R.string.app_name),
                                            style = MaterialTheme.typography.headlineSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                },
                                actions = {
                                    IconButton(onClick = {
                                        userThemePreference = !useDarkTheme
                                    }) {
                                        Icon(
                                            imageVector = if (useDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                            contentDescription = stringResource(R.string.toggle_dark_mode)
                                        )
                                    }

                                    IconButton(onClick = {
                                        scope.launch { languageManager.setLanguage("en") }
                                    }) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.gb_circle),
                                            contentDescription = "English",
                                            modifier = Modifier
                                                .size(24.dp)
                                                .then(
                                                    if (languageCode == "en") Modifier.border(
                                                        2.dp,
                                                        MaterialTheme.colorScheme.onSurface,
                                                        CircleShape
                                                    ) else Modifier
                                                ),
                                            tint = Color.Unspecified
                                        )
                                    }

                                    IconButton(onClick = {
                                        scope.launch { languageManager.setLanguage("th") }
                                    }) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.th_circle),
                                            contentDescription = "Thai",
                                            modifier = Modifier
                                                .size(24.dp)
                                                .then(
                                                    if (languageCode == "th") Modifier.border(
                                                        2.dp,
                                                        MaterialTheme.colorScheme.onSurface,
                                                        CircleShape
                                                    ) else Modifier
                                                ),
                                            tint = Color.Unspecified
                                        )
                                    }
                                }
                            )
                        },
                        modifier = Modifier.fillMaxSize()
                    ) { innerPadding ->
                        PaceConverterScreen(modifier = Modifier.padding(innerPadding))
                    }
                }
            }
        }
    }

    private fun updateResources(context: Context, language: String): Context {
        val locale = Locale(language)
        Locale.setDefault(locale)
        val configuration = context.resources.configuration
        configuration.setLocale(locale)
        configuration.setLayoutDirection(locale)
        return context.createConfigurationContext(configuration)
    }
}
