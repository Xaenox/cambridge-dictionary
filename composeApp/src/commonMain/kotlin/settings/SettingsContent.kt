package settings

import IconArrowRight
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Composable
fun SettingsContent(component: SettingsComponent, modifier: Modifier = Modifier) {

}

@Composable
fun AccountContent(account: Account) {
    Column {
        // Image, use account.avatarURL
        Text(
            account.name, style = MaterialTheme.typography.bodyMedium,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            account.email, style = MaterialTheme.typography.bodyMedium,
            fontSize = 14.sp,
        )
    }
}

@Composable
fun Title(text: String) {
    Text(
        text, style = MaterialTheme.typography.bodyMedium,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold
    )
}

@Composable
fun ItemWithInfo(text: String, info: String) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text, style = MaterialTheme.typography.bodyMedium,
            fontSize = 16.sp,
        )

        Text(
            info, style = MaterialTheme.typography.bodyMedium,
            fontSize = 16.sp,
        )
    }
}

@Composable
fun ItemWithAction(text: String, onClick: () -> Unit) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text, style = MaterialTheme.typography.bodyMedium,
            fontSize = 16.sp,
        )

        IconButton(onClick = onClick) {
            Icon(
                imageVector = IconArrowRight,
                contentDescription = "Arrow right"
            )
        }
    }
}