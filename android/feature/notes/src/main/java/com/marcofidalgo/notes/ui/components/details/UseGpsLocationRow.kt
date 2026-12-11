package com.marcofidalgo.notes.ui.components.details

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marcofidalgo.designsystem.theme.AwesomeNotesTheme
import com.marcofidalgo.localisation.R as LR

@Composable
fun UseGpsLocationRow(
    useCurrentLocation: Boolean,
    onUseCurrentLocationChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onUseCurrentLocationChange(!useCurrentLocation) },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = useCurrentLocation,
            onCheckedChange = onUseCurrentLocationChange
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stringResource(LR.string.use_gps_location),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Preview(name = "Light Mode - Unchecked", showBackground = true)
@Composable
private fun UseGpsLocationRowLightPreview() {
    AwesomeNotesTheme(darkTheme = false) {
        Box(modifier = Modifier.padding(16.dp)) {
            UseGpsLocationRow(
                useCurrentLocation = false,
                onUseCurrentLocationChange = {}
            )
        }
    }
}

@Preview(
    name = "Dark Mode - Checked",
    showBackground = false,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun UseGpsLocationRowDarkPreview() {
    AwesomeNotesTheme(darkTheme = true) {
        Box(modifier = Modifier.padding(16.dp)) {
            UseGpsLocationRow(
                useCurrentLocation = true,
                onUseCurrentLocationChange = {}
            )
        }
    }
}
