package app.klangyu.player.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import app.klangyu.core.designsystem.theme.KlangyuTheme
import app.klangyu.player.R

/**
 * S02 Home — empty library state for M0 (SPEC 9.3).
 * Real sections (Continue listening, Mixes, Recently added…) arrive with M1/M2.
 */
@Composable
fun HomeScreen(
    onAddMusic: () -> Unit = {},
    onAddFolder: () -> Unit = {},
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.home_empty_title),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.home_empty_body),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = onAddMusic) {
            Text(stringResource(R.string.home_empty_add))
        }
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(onClick = onAddFolder) {
            Text(stringResource(R.string.home_empty_folder))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    KlangyuTheme {
        HomeScreen()
    }
}
