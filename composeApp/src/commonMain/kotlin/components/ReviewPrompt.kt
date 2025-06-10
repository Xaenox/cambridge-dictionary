package components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun ReviewPrompt(
    isVisible: Boolean,
    title: String = "Rate Our App",
    message: String = "If you're enjoying the Cambridge Dictionary app, would you mind taking a moment to rate us? It helps us improve and reach more people.",
    positiveButtonText: String = "Rate App",
    negativeButtonText: String = "Not Now",
    onPositiveClicked: () -> Unit,
    onNegativeClicked: () -> Unit,
    onDismissed: () -> Unit = onNegativeClicked
) {
    if (isVisible) {
        Dialog(
            onDismissRequest = onDismissed,
            properties = DialogProperties(
                dismissOnBackPress = true,
                dismissOnClickOutside = true
            )
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = title,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = message,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center,
                        lineHeight = 24.sp
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DictionaryButton(
                            text = positiveButtonText,
                            onClick = onPositiveClicked,
                            backgroundColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary,
                            modifier = Modifier,
                        )

                        OutlinedButton(
                            onClick = onNegativeClicked,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        ) {
                            Text(
                                text = negativeButtonText,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview()
@Composable
fun ReviewPromptPreview() {
    MaterialTheme {
        ReviewPrompt(
            isVisible = true,
            onPositiveClicked = { },
            onNegativeClicked = { },
            onDismissed = { }
        )
    }
}

@Preview()
@Composable
fun ReviewPromptCustomTextPreview() {
    MaterialTheme {
        ReviewPrompt(
            isVisible = true,
            title = "Оцените наше приложение",
            message = "Если вам нравится приложение, пожалуйста, оставьте отзыв в магазине приложений. Это поможет нам стать лучше!",
            positiveButtonText = "Оценить",
            negativeButtonText = "Позже",
            onPositiveClicked = { },
            onNegativeClicked = { },
            onDismissed = { }
        )
    }
}

@Preview()
@Composable
fun ReviewPromptDarkPreview() {
    MaterialTheme {
        ReviewPrompt(
            isVisible = true,
            onPositiveClicked = { },
            onNegativeClicked = { },
            onDismissed = { }
        )
    }
}