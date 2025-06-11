package components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun UpdateBanner(
    isVisible: Boolean,
    title: String = "New Version Available!",
    message: String = "A new version of the app is available.\nYou can update now.",
    modifier: Modifier = Modifier,
    onUpdateClicked: () -> Unit,
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = slideInVertically(),
        exit = slideOutVertically()
    ) {
        Box(
            modifier = modifier,
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onUpdateClicked),
                shape = RoundedCornerShape(0.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = message,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun UpdateRequiredBannerPreview() {
    MaterialTheme {
        UpdateBanner(
            isVisible = true,
            onUpdateClicked = { },
        )
    }
}

@Preview
@Composable
fun UpdateRequiredBannerCustomTextPreview() {
    MaterialTheme {
        UpdateBanner(
            isVisible = true,
            title = "Обновление обязательно",
            message = "Доступна новая версия приложения с важными исправлениями. Пожалуйста, обновите приложение для продолжения работы.",
            onUpdateClicked = { },
        )
    }
}

@Preview
@Composable
fun UpdateRequiredBannerLongMessagePreview() {
    MaterialTheme {
        UpdateBanner(
            isVisible = true,
            title = "Critical Update Required",
            message = "This is a critical security update that fixes several important vulnerabilities. Your current version is no longer supported and may pose security risks. Please update immediately to ensure your data remains safe and secure.",
            onUpdateClicked = { },
        )
    }
}

@Preview
@Composable
fun UpdateRequiredBannerDarkPreview() {
    MaterialTheme {
        UpdateBanner(
            isVisible = true,
            onUpdateClicked = { },
        )
    }
}