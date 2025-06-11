package components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.ui.tooling.preview.Preview
import utils.Logger

@Composable
fun UpdateBanner(
    isVisible: Boolean,
    title: String = "New Version Available!",
    message: String = "A new version of the app is available.\nYou can update now.",
    modifier: Modifier = Modifier,
    onUpdateClicked: () -> Unit,
    onDismiss: (() -> Unit)? = null,
) {
    var offsetY by remember { mutableStateOf(0f) }

    AnimatedVisibility(
        modifier = modifier
            .graphicsLayer {
                translationY = offsetY
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        Logger.e("onDragEnd: offsetY = $offsetY")
                        if (offsetY < -20 && onDismiss != null) {
                            Logger.e("onDragEnd dissmised: offsetY = $offsetY")
                            onDismiss()
                        }
                        offsetY = 0f
                    }
                ) { _, dragAmount ->
                    val newOffset = offsetY + dragAmount.y
                    offsetY = if (newOffset < 0) newOffset else 0f
                }
            },
        visible = isVisible,
        enter = slideInVertically(initialOffsetY = { -it }),
        exit = slideOutVertically(targetOffsetY = { -it })
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background),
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