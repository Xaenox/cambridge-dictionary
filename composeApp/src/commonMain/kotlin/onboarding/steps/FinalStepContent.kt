package onboarding.steps

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import cambridge_dictionary.composeapp.generated.resources.*
import dev.xaenox.uilib.theme.Quire
import dev.xaenox.uilib.theme.QuirePalette
import dev.xaenox.uilib.theme.QuireTheme
import localization.AppStrings
import localization.String
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun FinalStepContent(
    component: FinalStepComponent,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(Quire.spacing.s6),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(Res.drawable.app_icon),
            contentDescription = null,
            modifier = Modifier
                .size(Quire.dimensions.illustration)
                .padding(bottom = Quire.spacing.s7)
        )

        Text(
            text = String(AppStrings.onboarding.finalTitle),
            style = Quire.typography.titleL,
            color = Quire.colors.ink,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = Quire.spacing.s4)
        )

        Text(
            text = String(AppStrings.onboarding.finalSubtitle),
            style = Quire.typography.bodyL,
            textAlign = TextAlign.Center,
            color = Quire.colors.inkSecondary,
            modifier = Modifier.padding(bottom = Quire.spacing.s6)
        )

        FinalFeatureCard(
            emoji = "📱",
            title = String(AppStrings.onboarding.finalSyncTitle),
            description = String(AppStrings.onboarding.finalSyncDesc),
            modifier = Modifier.padding(bottom = Quire.spacing.s6),
        )

        FinalFeatureCard(
            emoji = "🚀",
            title = String(AppStrings.onboarding.finalReadyTitle),
            description = String(AppStrings.onboarding.finalReadyDesc),
            modifier = Modifier.padding(bottom = Quire.spacing.s7),
        )

        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
private fun FinalFeatureCard(
    emoji: String,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(Quire.shapes.lg)
            .background(Quire.colors.bg)
            .border(Quire.dimensions.hairline, Quire.colors.edge, Quire.shapes.lg)
            .padding(Quire.spacing.s4),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = emoji,
            style = Quire.typography.titleL,
            modifier = Modifier.padding(end = Quire.spacing.s3)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = Quire.typography.titleS,
                color = Quire.colors.ink,
                modifier = Modifier.padding(bottom = Quire.spacing.s1)
            )
            Text(
                text = description,
                style = Quire.typography.body,
                color = Quire.colors.inkSecondary
            )
        }
    }
}

@Preview
@Composable
private fun FinalStepContentPreview() {
    QuireTheme(QuirePalette.Navy) {
        FinalStepContent(
            component = EmptyFinalStepComponent(),
        )
    }
}
