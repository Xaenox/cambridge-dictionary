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
import search.SearchTextField

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordDetailsContent(component: WordDetailsComponent, modifier: Modifier = Modifier) {
    Column(
        modifier = Modifier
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
            text = "euphoria",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "noun",
            fontSize = 16.sp,
            fontStyle = FontStyle.Italic,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "/juːˈfɔː.ri.ə/",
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
            text = "a feeling of great happiness, confidence, or well-being",
            fontSize = 18.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Examples of euphoria",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        ExampleSentence(
            sentence = "I was in a state of euphoria when I heard the news.",
            date = "Sep 20, 2021",
            source = "The Guardian"
        )

        ExampleSentence(
            sentence = "There was an air of euphoria as people celebrated their victory.",
            date = "Dec 2, 2021",
            source = "Financial Times"
        )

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
            RelatedWord(word = "happiness")
            RelatedWord(word = "joy")
            RelatedWord(word = "elation")
            RelatedWord(word = "exhilaration")
            RelatedWord(word = "euphoria")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { /* Handle add to favorites */ },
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
fun RelatedWord(word: String) {
    Box(
        modifier = Modifier
            .background(Color.Gray.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp))
            .padding(8.dp)
    ) {
        Text(text = word, fontSize = 14.sp)
    }
}