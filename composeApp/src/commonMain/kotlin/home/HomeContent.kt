package home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cambridge_dictionary.composeapp.generated.resources.Res
import cambridge_dictionary.composeapp.generated.resources.worldoftheday
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
@Preview
fun HomeContent(component: HomeComponent, modifier: Modifier = Modifier) {

    val worldOfTheDay = component.wordOfTheDay.subscribeAsState()
    val recentSearches = component.recentSearch.subscribeAsState()
    val dailyQuiz = component.dailyQuiz.subscribeAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Cambridge Dictionary",
            fontSize = 18.sp,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Add SharedTransition animation, Unify this element with search Ui
        TextField(
            value = "",
            onValueChange = { },
            leadingIcon = {
                Icon(
                    Icons.Default.Search,
                    modifier = Modifier.size(36.dp),
                    contentDescription = "Search Icon"
                )
            },
            shape = RoundedCornerShape(16.dp),
            placeholder = {
                Text(
                    text = "Look up a word",
                    color = Color.Gray,
                    fontSize = 16.sp,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            colors = TextFieldDefaults.colors(
                unfocusedIndicatorColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                disabledContainerColor = Color.Gray.copy(alpha = 0.1f),
                unfocusedContainerColor = Color.Gray.copy(alpha = 0.1f),
                focusedContainerColor = Color.Gray.copy(alpha = 0.1f)
            ),
            enabled = false,
            modifier = Modifier.fillMaxWidth()
                .clickable {
                    component.openSearch()
                }
                .background(Color.Gray.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
        )

        Spacer(modifier = Modifier.height(16.dp))

        with(worldOfTheDay.value) {
            WordOfTheDayComposable(
                word = word,
                explanation = explanation,
                partOfSpeech = type
            )
        }


        Spacer(modifier = Modifier.height(16.dp))

        RecentSearches(recentSearches.value)

        Spacer(modifier = Modifier.height(16.dp))

        DailyQuiz(dailyQuiz)
    }
}


@Composable
private fun WordOfTheDayComposable(word: String, explanation: String, partOfSpeech: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
    ) {
        Text(
            text = "Word of the Day",
            fontSize = 18.sp,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.Top) {
            Image(
                painter = painterResource(resource = Res.drawable.worldoftheday),
                contentDescription = "Word of the Day Image",
                modifier = Modifier.size(70.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = word,
                    fontSize = 16.sp,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray,
                    fontSize = 14.sp

                )
                Text(
                    text = partOfSpeech,
                    fontSize = 14.sp,
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodySmall,
                    fontStyle = FontStyle.Italic
                )
            }
        }
    }
}

@Composable
private fun DailyQuiz(dailyQuiz: State<DailyQuiz>) {
    Text(
        text = "Daily Quiz",
        style = MaterialTheme.typography.headlineMedium,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold
    )

    Spacer(modifier = Modifier.height(8.dp))

    Text(
        text = dailyQuiz.value.question,
        fontSize = 16.sp,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Bold
    )

    Spacer(modifier = Modifier.height(8.dp))

    QuizOptions(options = dailyQuiz.value.answers)
}

@Composable
private fun RecentSearches(recentSearches: List<String>) {
    Text(
        text = "Recent Searches",
        style = MaterialTheme.typography.headlineMedium,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold
    )

    Spacer(modifier = Modifier.height(8.dp))

    with(recentSearches) {
        LazyColumn {
            items(this@with) { searchQuery ->
                Text(
                    text = searchQuery,
                    fontSize = 16.sp,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }
        }
    }
}

@Composable
private fun QuizOptions(options: List<String>) {
    LazyRow {
        items(options) { option ->
            Text(
                text = option,
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray,
                fontSize = 14.sp,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}