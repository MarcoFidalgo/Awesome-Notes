package com.marcofidalgo.designsystem.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marcofidalgo.designsystem.UiText
import com.marcofidalgo.designsystem.theme.AwesomeNotesTheme

@Composable
fun ErrorMessage(
    message: UiText,
    modifier: Modifier = Modifier
) {
    Text(
        text = message.asString(),
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodySmall,
        modifier = modifier
    )
}

@Composable
fun ErrorMessage(
    message: String,
    modifier: Modifier = Modifier
) {
    ErrorMessage(
        message = UiText.Dynamic(message),
        modifier = modifier
    )
}

@Preview(name = "ErrorMessage", showBackground = true)
@Composable
private fun ErrorMessagePreview() {
    AwesomeNotesTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            ErrorMessage(message = "This is an error message.")
        }
    }
}
