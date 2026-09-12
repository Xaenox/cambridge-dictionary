package onboarding.steps

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cambridge_dictionary.composeapp.generated.resources.*
import dev.xaenox.uilib.theme.Quire
import localization.AppStrings
import localization.String
import org.jetbrains.compose.resources.painterResource

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun WelcomeStepContent(
    component: WelcomeStepComponent,
    modifier: Modifier = Modifier,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope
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
            painter = painterResource(Res.drawable.worldoftheday),
            contentDescription = null,
            modifier = Modifier
                .size(120.dp)
                .padding(bottom = Quire.spacing.s7)
        )

        Text(
            text = String(AppStrings.onboarding.welcomeTitle),
            style = Quire.typography.titleL,
            color = Quire.colors.ink,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = Quire.spacing.s4)
        )

        Text(
            text = String(AppStrings.onboarding.welcomeSubtitle),
            style = Quire.typography.bodyL,
            textAlign = TextAlign.Center,
            color = Quire.colors.inkSecondary,
            modifier = Modifier.padding(bottom = Quire.spacing.s7)
        )

        // Key value propositions
        Column(
            modifier = Modifier.padding(bottom = Quire.spacing.s7),
            verticalArrangement = Arrangement.spacedBy(Quire.spacing.s4)
        ) {
            ValuePropositionItem(
                emoji = "\uD83C\uDFAF",
                title = String(AppStrings.onboarding.featureDefinitionsTitle),
                description = String(AppStrings.onboarding.featureDefinitionsDesc)
            )

            ValuePropositionItem(
                emoji = "\uD83D\uDD0A",
                title = String(AppStrings.onboarding.featurePronunciationTitle),
                description = String(AppStrings.onboarding.featurePronunciationDesc)
            )

            ValuePropositionItem(
                emoji = "❤️",
                title = String(AppStrings.onboarding.featureCollectionTitle),
                description = String(AppStrings.onboarding.featureCollectionDesc)
            )
        }

        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
private fun ValuePropositionItem(
    emoji: String,
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = emoji,
            style = Quire.typography.titleL,
            modifier = Modifier.padding(end = Quire.spacing.s3)
        )

        Column(
            modifier = Modifier.weight(1f)
        ) {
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