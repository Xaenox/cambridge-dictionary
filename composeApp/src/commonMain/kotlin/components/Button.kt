package components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.xaenox.uilib.components.QButton
import dev.xaenox.uilib.components.QButtonSize
import dev.xaenox.uilib.components.QButtonVariant
import dev.xaenox.uilib.theme.Quire
import dev.xaenox.uilib.theme.QuirePalette
import dev.xaenox.uilib.theme.QuireTheme
import localization.AppStrings
import localization.String
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * Full-width primary call-to-action — a thin wrapper over the Quire DS [QButton]
 * (Primary variant) so the whole app shares one button implementation.
 */
@Composable
fun DictionaryButton(
    text: String,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    onClick: () -> Unit,
) {
    QButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        variant = QButtonVariant.Primary,
        loading = isLoading,
        size = QButtonSize.Large,
    ) {
        Text(text = text, style = Quire.typography.label)
    }
}

@Preview
@Composable
fun DictionaryButtonPreview() {
    QuireTheme(QuirePalette.Navy) {
        DictionaryButton(
            text = String(AppStrings.components.searchWord),
            onClick = { },
        )
    }
}

@Preview
@Composable
fun DictionaryButtonLongTextPreview() {
    QuireTheme(QuirePalette.Navy) {
        DictionaryButton(
            text = "This is a very long button text to test wrapping of the button text",
            onClick = { },
        )
    }
}

@Preview
@Composable
fun DictionaryButtonMultiplePreview() {
    QuireTheme(QuirePalette.Navy) {
        Column(
            modifier = Modifier.padding(Quire.spacing.s4),
            verticalArrangement = Arrangement.spacedBy(Quire.spacing.s2),
        ) {
            DictionaryButton(
                text = String(AppStrings.components.translate),
                onClick = { },
            )
            DictionaryButton(
                text = String(AppStrings.components.favorites),
                onClick = { },
            )
            DictionaryButton(
                text = String(AppStrings.components.history),
                onClick = { },
            )
        }
    }
}

@Preview
@Composable
fun DictionaryButtonLoadingPreview() {
    QuireTheme(QuirePalette.Navy) {
        DictionaryButton(
            text = String(AppStrings.components.dictionary),
            isLoading = true,
            onClick = { },
        )
    }
}
