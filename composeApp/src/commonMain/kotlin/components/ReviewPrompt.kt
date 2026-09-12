package components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import dev.xaenox.uilib.components.QButton
import dev.xaenox.uilib.components.QButtonVariant
import dev.xaenox.uilib.theme.Quire
import dev.xaenox.uilib.theme.QuirePalette
import dev.xaenox.uilib.theme.QuireTheme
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
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Quire.spacing.s4)
                    .clip(Quire.shapes.lg)
                    .background(Quire.colors.bg)
                    .border(0.5.dp, Quire.colors.edge, Quire.shapes.lg)
                    .padding(Quire.spacing.s6),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    style = Quire.typography.titleM,
                    color = Quire.colors.ink,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(Quire.spacing.s4))

                Text(
                    text = message,
                    style = Quire.typography.bodyL,
                    color = Quire.colors.inkSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(Quire.spacing.s6))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(Quire.spacing.s3)
                ) {
                    DictionaryButton(
                        text = positiveButtonText,
                        onClick = onPositiveClicked,
                    )

                    QButton(
                        onClick = onNegativeClicked,
                        variant = QButtonVariant.Secondary,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(text = negativeButtonText, style = Quire.typography.label)
                    }
                }
            }
        }
    }
}

@Preview()
@Composable
fun ReviewPromptPreview() {
    QuireTheme(QuirePalette.Navy) {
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
    QuireTheme(QuirePalette.Navy) {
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
    QuireTheme(QuirePalette.Ink) {
        ReviewPrompt(
            isVisible = true,
            onPositiveClicked = { },
            onNegativeClicked = { },
            onDismissed = { }
        )
    }
}
