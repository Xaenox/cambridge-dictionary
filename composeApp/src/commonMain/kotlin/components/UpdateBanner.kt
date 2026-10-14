package components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import dev.xaenox.uilib.components.QDivider
import dev.xaenox.uilib.foundation.qClickable
import dev.xaenox.uilib.theme.Quire
import dev.xaenox.uilib.theme.QuirePalette
import dev.xaenox.uilib.theme.QuireTheme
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
        enter = slideInVertically(animationSpec = Quire.motion.offsetSpec, initialOffsetY = { -it }),
        exit = slideOutVertically(animationSpec = Quire.motion.offsetSpec, targetOffsetY = { -it })
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Quire.colors.bg)
                .qClickable(onClick = onUpdateClicked),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Quire.spacing.s6, vertical = (Quire.spacing.s2 + Quire.spacing.s0)),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    style = Quire.typography.titleS,
                    color = Quire.colors.ink,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(Quire.spacing.s1))

                Text(
                    text = message,
                    style = Quire.typography.body,
                    color = Quire.colors.inkSecondary,
                    textAlign = TextAlign.Center
                )
            }
            QDivider(color = Quire.colors.edge)
        }
    }
}

@Preview
@Composable
fun UpdateRequiredBannerPreview() {
    QuireTheme(QuirePalette.Navy) {
        UpdateBanner(
            isVisible = true,
            onUpdateClicked = { },
        )
    }
}

@Preview
@Composable
fun UpdateRequiredBannerCustomTextPreview() {
    QuireTheme(QuirePalette.Navy) {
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
    QuireTheme(QuirePalette.Navy) {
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
    QuireTheme(QuirePalette.Ink) {
        UpdateBanner(
            isVisible = true,
            onUpdateClicked = { },
        )
    }
}
