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
fun UpdateRequiredBanner(
    isRequired: Boolean,
    isVisible: Boolean,
    title: String = "Update Required",
    message: String = "A new version of the app is available. Please update to continue using the app.",
    buttonText: String = "Update Now",
    negativeButtonText: String = "Not Now",
    onUpdateClicked: () -> Unit,
    onNegativeClicked: () -> Unit,
    onDismissed: () -> Unit = onNegativeClicked
) {
    if (isVisible) {
        Dialog(
            onDismissRequest = {
                if (!isRequired) onDismissed()
            },
            properties = DialogProperties(
                dismissOnBackPress = !isRequired,
                dismissOnClickOutside = !isRequired
            )
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = title,
                        fontSize = 24.sp,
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

                    DictionaryButton(
                        text = buttonText,
                        onClick = onUpdateClicked,
                        backgroundColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary,
                        modifier = Modifier,
                    )

                    if (!isRequired) {
                        Spacer(modifier = Modifier.height(16.dp))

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

@Preview
@Composable
fun UpdateRequiredBannerPreview() {
    MaterialTheme {
        UpdateRequiredBanner(
            isVisible = true,
            isRequired = false,
            onUpdateClicked = { },
            onNegativeClicked = { },
        )
    }
}

@Preview
@Composable
fun UpdateRequiredBannerCustomTextPreview() {
    MaterialTheme {
        UpdateRequiredBanner(
            isVisible = true,
            isRequired = true,
            title = "Обновление обязательно",
            message = "Доступна новая версия приложения с важными исправлениями. Пожалуйста, обновите приложение для продолжения работы.",
            buttonText = "Обновить сейчас",
            onUpdateClicked = { },
            onNegativeClicked = { },
        )
    }
}

@Preview
@Composable
fun UpdateRequiredBannerLongMessagePreview() {
    MaterialTheme {
        UpdateRequiredBanner(
            isVisible = true,
            isRequired = true,
            title = "Critical Update Required",
            message = "This is a critical security update that fixes several important vulnerabilities. Your current version is no longer supported and may pose security risks. Please update immediately to ensure your data remains safe and secure.",
            buttonText = "Update Immediately",
            onUpdateClicked = { },
            onNegativeClicked = { },
        )
    }
}

@Preview
@Composable
fun UpdateRequiredBannerDarkPreview() {
    MaterialTheme {
        UpdateRequiredBanner(
            isVisible = true,
            isRequired = false,
            onUpdateClicked = { },
            onNegativeClicked = { }
        )
    }
}