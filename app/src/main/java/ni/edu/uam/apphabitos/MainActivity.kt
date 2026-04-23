package ni.edu.uam.apphabitos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import ni.edu.uam.apphabitos.ui.theme.AppHabitosTheme
import ni.edu.uam.apphabitos.ui.theme.screens.HabitsDashboardScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            var darkMode by remember { mutableStateOf(false) }

            AppHabitosTheme(darkTheme = darkMode) {
                HabitsDashboardScreen(
                    isDarkMode = darkMode,
                    onToggleDarkMode = {
                        darkMode = !darkMode
                    }
                )
            }
        }
    }
}