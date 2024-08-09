package word

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import search.SearchTextField

@Composable
fun WordDetailsContent(component: WordDetailsComponent, modifier: Modifier = Modifier) {
    val wordDetails = component.wordDetails.subscribeAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Box(
            modifier = Modifier
                .padding(vertical = 8.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                modifier = Modifier
                    .clickable { component.onBackPressed() }
                    .padding(16.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        SearchTextField(
            "",
            {},
            {},
            isEnabled = false,
            Modifier.clickable { component.openSearch() })

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = wordDetails.value.word,
                fontSize = 32.sp,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            IconButton(
                onClick = { component.onPronounceClicked() },
            ) {
                Icon(
                    Icons.Filled.Call,
                    contentDescription = "Pronunciation",
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = wordDetails.value.type,
            fontSize = 16.sp,
            style = MaterialTheme.typography.bodySmall,
            fontStyle = FontStyle.Italic,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = wordDetails.value.pronounce,
            fontSize = 16.sp,
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = wordDetails.value.explanation,
            style = MaterialTheme.typography.bodyMedium,
            fontSize = 18.sp
        )

        Spacer(modifier = Modifier.height(32.dp))

        ExamplesOfWord(wordDetails.value.word, wordDetails.value.examples)

        Spacer(modifier = Modifier.height(24.dp))

        RelatedWords(wordDetails.value.relatedWords) {
            component.onRelatedWordClicked(it)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Gray.copy(0.1f), shape = RoundedCornerShape(8.dp))
                .clickable { component.onAddToFavoriteClicked() }
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Add to favorites",
                style = MaterialTheme.typography.bodySmall,
                fontSize = 16.sp
            )
        }
    }
}

@Composable
private fun ExamplesOfWord(word: String, examples: List<WordUsageExamples>) {
    Text(
        text = "Examples of $word",
        fontSize = 24.sp,
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold
    )

    Spacer(modifier = Modifier.height(8.dp))

    LazyColumn {
        items(examples) { wordUsage ->
            ExampleSentence(
                sentence = wordUsage.sentence,
                date = wordUsage.formattedDate(),
                source = wordUsage.source
            )
        }
    }
}

@Composable
private fun ExampleSentence(sentence: String, date: String, source: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(
            text = sentence, fontSize = 16.sp, style = MaterialTheme.typography.bodySmall,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = date,
            fontSize = 12.sp,
            color = Color.Gray,
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            text = source,
            fontSize = 12.sp,
            color = Color.Gray,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RelatedWords(relatedWords: List<String>, onRelatedWordClicked: (String) -> Unit) {
    Text(
        text = "Related Words",
        fontSize = 24.sp,
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold
    )

    Spacer(modifier = Modifier.height(8.dp))

    FlowRow(
        Modifier
    ) {
        relatedWords.forEach {
            RelatedWord(word = it) {
                onRelatedWordClicked(it)
            }
        }
    }
}

@Composable
private fun RelatedWord(word: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .padding(end = 8.dp)
            .padding(vertical = 8.dp)
            .background(Color.Gray.copy(alpha = 0.1f), shape = RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Text(text = word, fontSize = 14.sp)
    }
}