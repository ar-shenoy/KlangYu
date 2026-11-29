package app.klangyu.feature.onboarding.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun OnboardingScreen(
    onRequestPermission: () -> Unit,
    onContinue: () -> Unit,
    permissionGranted: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("Klangyu", style = MaterialTheme.typography.displaySmall)
        Spacer(Modifier.height(8.dp))
        Text("Your realm of sound", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(32.dp))
        Text(
            "Klangyu is local-first. Your music never leaves the device. We only need permission to read audio files so we can build your library.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(32.dp))
        if (!permissionGranted) {
            Button(onClick = onRequestPermission, modifier = Modifier.fillMaxWidth()) { Text("Allow access to music") }
        } else {
            Button(onClick = onContinue, modifier = Modifier.fillMaxWidth()) { Text("Scan library") }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "No accounts. No tracking. Optional Pro is a one-time unlock.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
