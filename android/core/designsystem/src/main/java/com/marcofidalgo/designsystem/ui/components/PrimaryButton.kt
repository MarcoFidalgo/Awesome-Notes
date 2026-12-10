package com.marcofidalgo.designsystem.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marcofidalgo.designsystem.theme.AwesomeNotesTheme

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.dp
            )
        } else {
            Text(text = text)
        }
    }
}

@Preview(name = "PrimaryButton - Normal", showBackground = true)
@Composable
private fun PrimaryButtonPreview() {
    AwesomeNotesTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            PrimaryButton(text = "Save", onClick = {})
        }
    }
}

@Preview(name = "PrimaryButton - Loading", showBackground = true)
@Composable
private fun PrimaryButtonLoadingPreview() {
    AwesomeNotesTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            PrimaryButton(text = "Saving", onClick = {}, isLoading = true)
        }
    }
}
