package root

import androidx.compose.animation.*
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import message.presentation.MessageComponent

@Composable
fun BoxScope.MessageWithAnimation(
    messageState: MessageComponent.State,
    state: RootComponent.RootState
) {
    AnimatedVisibility(
        visible = messageState is MessageComponent.State.Showing,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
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
            Surface(
                modifier = Modifier.Companion
                    .padding(16.dp)
                    .padding(bottom = if (state.isBottomBarEnabled) 80.dp else 16.dp),
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                tonalElevation = 2.dp
            ) {
                Text(
                    text = msg.message.message,
                    modifier = Modifier.Companion.padding(horizontal = 16.dp, vertical = 12.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        is MessageComponent.State.NotShowing -> {}
    }
}