package favorites

import IconBack
import IconSound
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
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

@ExperimentalSharedTransitionApi
@Composable
fun FavoritesContent(
    component: FavoritesComponent,
    modifier: Modifier = Modifier,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope
) {
    val favoritesData = component.favoritesWord.subscribeAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Toolbar {
            component.onBackPressed()
        }

        with(sharedTransitionScope) {
            SearchTextField(
                searchQuery = "",
                onValueChange = {},
                onSearchCleared = {},
                isEnabled = false,
                placeholder = "Search",
                modifier = Modifier.clickable { component.openSearch() }.sharedBounds(
                    rememberSharedContentState(key = "search"),
                    animatedVisibilityScope = animatedVisibilityScope,
                    resizeMode = SharedTransitionScope.ResizeMode.ScaleToBounds()
                )
            )
        }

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
                    items(it[symbol]!!) { favoriteWord ->
                        FavoriteWord(
                            favoriteWord = favoriteWord,
                            onPronounceClicked = { component.onPronounceClicked(favoriteWord) },
                            onWordClicked = { component.onWordClicked(favoriteWord.word) })
                    }
                }
            }
        }

    }

}

@Composable
private fun FavoriteWord(
    favoriteWord: Favorites,
    onPronounceClicked: () -> Unit,
    onWordClicked: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .clickable(onClick = onWordClicked),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .padding(vertical = 16.dp)
        ) {
            Text(
                favoriteWord.word,
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                favoriteWord.type,
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 16.sp,
            )
        }

        IconButton(
            onClick = onPronounceClicked,
        ) {
            Icon(
                IconSound,
                contentDescription = "Play word"
            )
        }
    }
}

@Composable
private fun Toolbar(onBackPressed: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = IconBack,
            contentDescription = "Back",
            modifier = Modifier
                .clickable(onClick = onBackPressed)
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
}