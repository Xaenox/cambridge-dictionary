package favorites

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                modifier = Modifier
                    .clickable { component.onBackPressed() }
                    .padding(16.dp)
            )

            Text("Favorites")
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
                        Text(symbol)
                    }
                    items(it[symbol]!!) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Text(it.word)
                        }
                    }
                }
            }
        }

    }

}