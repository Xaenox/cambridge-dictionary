package word

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import search.SearchTextField

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordDetailsContent(component: WordDetailsComponent, modifier: Modifier = Modifier) {
    val wordDetails = component.wordDetails.subscribeAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        TopAppBar(
            title = {
                Text(text = "Word Details", fontSize = 18.sp)
            },
            navigationIcon = {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    modifier = Modifier
                        .clickable { /* Handle back navigation */ }
                        .padding(horizontal = 16.dp)
                )
            },
            backgroundColor = Color.White,
            contentColor = Color.Black,
            elevation = 0.dp
        )

        Spacer(modifier = Modifier.height(16.dp))

        SearchTextField(
            "",
            {},
            {},
            isEnabled = false,
            Modifier.clickable { component.openSearch() })

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = wordDetails.value.word,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = wordDetails.value.type,
            fontSize = 16.sp,
            fontStyle = FontStyle.Italic,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = wordDetails.value.pronounce,
            fontSize = 16.sp,
            color = Color.Gray
        )

        Icon(
            Icons.Filled.Call,
            contentDescription = "Pronunciation",
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = wordDetails.value.explanation,
            fontSize = 18.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Examples of " + wordDetails.value.word,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn {
            items(wordDetails.value.examples) { wordUsage ->
                ExampleSentence(
                    sentence = wordUsage.sentence,
                    date = wordUsage.date.toString(), // FIXME: MMM dd, yyyy
                    source = wordUsage.source
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Related Words",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
            Modifier
        ) {
            wordDetails.value.relatedWords.forEach {
                RelatedWord(word = it) {
                    component.onRelatedWordClicked(it)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { component.onAddToFavoriteClicked() },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(backgroundColor = Color.LightGray)
        ) {
            Text(text = "Add to favorites")
        }
    }
}

@Composable
fun ExampleSentence(sentence: String, date: String, source: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(text = sentence, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = date, fontSize = 12.sp, color = Color.Gray)
        Text(text = source, fontSize = 12.sp, color = Color.Gray)
    }
}

@Composable
fun RelatedWord(word: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .background(Color.Gray.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Text(text = word, fontSize = 14.sp)
    }
}