package app.klangyu.player

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import app.klangyu.core.designsystem.theme.KlangyuTheme
import app.klangyu.player.ui.HomeScreen
import app.klangyu.player.ui.PlayerHost
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KlangyuTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PlayerHost {
                        HomeScreen()
                    }
                }
            }
        }
    }
}
