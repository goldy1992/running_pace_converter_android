package com.github.goldy1992.runningpaceconverter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.github.goldy1992.runningpaceconverter.ui.theme.RunningpaceconverterTheme

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val systemTheme = isSystemInDarkTheme()
            var userThemePreference by rememberSaveable { mutableStateOf<Boolean?>(null) }
            val useDarkTheme = userThemePreference ?: systemTheme

            RunningpaceconverterTheme(darkTheme = useDarkTheme) {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = {
                                Text("Running Pace Converter",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                    ) },
                            actions = {
                                IconButton(onClick = {
                                    userThemePreference = !useDarkTheme
                                }) {
                                    Icon(
                                        imageVector = if (useDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                        contentDescription = "Toggle Dark Mode"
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
