package root

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import dev.xaenox.uilib.theme.Quire
import message.presentation.MessageComponent

@Composable
fun BoxScope.MessageWithAnimation(
    messageState: MessageComponent.State,
    state: RootComponent.RootState
) {
    AnimatedVisibility(
        visible = messageState is MessageComponent.State.Showing,
        enter = slideInVertically(animationSpec = Quire.motion.offsetSpec, initialOffsetY = { it }) + fadeIn(Quire.motion.revealSpec),
        exit = slideOutVertically(animationSpec = Quire.motion.offsetSpec, targetOffsetY = { it }) + fadeOut(Quire.motion.revealSpec),
        modifier = Modifier.Companion
            .align(Alignment.Companion.BottomCenter)
            .imePadding()
            .navigationBarsPadding()
    ) {
        MessageContent(messageState, state)
    }
}

@Composable
private fun MessageContent(
    messageState: MessageComponent.State,
    state: RootComponent.RootState
) {
    when (val msg = messageState) {
        is MessageComponent.State.Showing -> {
            Box(
                modifier = Modifier.Companion
                    .padding(Quire.spacing.s4)
                    .padding(bottom = if (state.isBottomBarEnabled) Quire.dimensions.bottomBarClearance else Quire.spacing.s4)
                    .clip(Quire.shapes.md)
                    .background(Quire.colors.ink)
            ) {
                Text(
                    text = msg.message.message,
                    modifier = Modifier.Companion.padding(horizontal = Quire.spacing.s4, vertical = Quire.spacing.s3),
                    style = Quire.typography.body,
                    color = Quire.colors.bg
                )
            }
        }

        is MessageComponent.State.NotShowing -> {}
    }
}
