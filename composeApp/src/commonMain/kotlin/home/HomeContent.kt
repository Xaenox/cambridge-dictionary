package home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Cambridge Dictionary",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        // TODO: Animation to SearchScreen
        BasicTextField(
            value = "",
            onValueChange = {},
            enabled = false,
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    component.openSearch()
                }
                .background(Color.Gray.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                .padding(12.dp),
            decorationBox = { innerTextField ->
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = "Search Icon"
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Look up a word", color = Color.Gray)
                    innerTextField()
                }
            }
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

        Text(
            text = "Recent Searches",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        with(recentSearches.value) {
            LazyColumn {
                items(this@with) { item ->
                    RecentSearchItem(item)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))


        // TODO: Add daily quiz model
        Text(
            text = "Daily Quiz",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "What does 'dearth' mean?",
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        QuizOptions(options = listOf("abundance", "scarcity", "quantity", "quality"))
    }
}

@Composable
fun WordOfTheDayComposable(word: String, explanation: String, partOfSpeech: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
    ) {
        Text(
            text = "Word of the Day",
            fontSize = 18.sp,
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
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = explanation,
                    fontSize = 16.sp
                )
                Text(
                    text = partOfSpeech,
                    fontSize = 16.sp,
                    fontStyle = FontStyle.Italic
                )
            }
        }
    }
}

@Composable
fun RecentSearchItem(word: String) {
    Text(
        text = word,
        fontSize = 16.sp,
        modifier = Modifier.padding(vertical = 4.dp)
    )
}

@Composable
fun QuizOptions(options: List<String>) {
    options.forEach { option ->
        Text(
            text = option,
            fontSize = 16.sp,
            modifier = Modifier.padding(vertical = 4.dp)
        )
    }
}