package components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Text
import androidx.compose.material.contentColorFor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.ui.tooling.preview.Preview
import localization.AppStrings
import localization.String

val colorDirtyWhite = Color(240, 242, 245)

@Composable
fun DictionaryButton(
    text: String,
    backgroundColor: Color = colorDirtyWhite,
    contentColor: Color = Color.Unspecified,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    onClick: () -> Unit
) {
    Button(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            backgroundColor = backgroundColor,
            contentColor = contentColor.takeIf { it != Color.Unspecified } ?: contentColorFor(backgroundColor)
        ),
        onClick = { if (!isLoading) onClick() },
        enabled = !isLoading
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = contentColor.takeIf { it != Color.Unspecified } ?: contentColorFor(backgroundColor)
            )
        } else {
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview
@Composable
fun DictionaryButtonPreview() {
    MaterialTheme {
        DictionaryButton(
            text = String(AppStrings.components.searchWord),
            onClick = { }
        )
    }
}

@Preview
@Composable
fun DictionaryButtonLongTextPreview() {
    MaterialTheme {
        DictionaryButton(
            text = "This is a very long button text to test wrapping of the button text",
            onClick = { }
        )
    }
}

@Preview
@Composable
fun DictionaryButtonMultiplePreview() {
    MaterialTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DictionaryButton(
                text = String(AppStrings.components.translate),
                onClick = { }
            )
            DictionaryButton(
                text = String(AppStrings.components.favorites),
                onClick = { }
            )
            DictionaryButton(
                text = String(AppStrings.components.history),
                onClick = { }
            )
        }
    }
}

@Preview
@Composable
fun DictionaryButtonDarkPreview() {
    MaterialTheme {
        DictionaryButton(
            text = String(AppStrings.components.dictionary),
            onClick = { }
        )
    }
}