package favorites

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import search.SearchTextField

@Composable
fun FavoritesContent(component: FavoritesComponent, modifier: Modifier = Modifier) {
    val favoritesData = component.favoritesWord.subscribeAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                modifier = Modifier
                    .clickable { component.onBackPressed() }
                    .padding(16.dp)
                    .align(Alignment.CenterStart)
            )

            Text(
                "Favorites",
                Modifier.align(Alignment.Center),
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        SearchTextField(
            "",
            {},
            {},
            isEnabled = false,
            Modifier.clickable { component.openSearch() })

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn {
            favoritesData.value.symbolToFavourites.let {
                it.keys.forEach { symbol ->
                    item {
                        Text(
                            symbol,
                            style = MaterialTheme.typography.headlineMedium,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(it[symbol]!!) {
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .clickable { component.onWordClicked(it.word) },
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier
                                    .padding(vertical = 16.dp)
                            ) {
                                Text(
                                    it.word,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    it.type,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontSize = 16.sp,
                                )
                            }

                            IconButton(
                                onClick = { component.onPronounceClicked(it) },
                            ) {
                                androidx.compose.material3.Icon(
                                    Icons.Default.Call,
                                    contentDescription = "Play"
                                )
                            }
                        }
                    }
                }
            }
        }

    }

}