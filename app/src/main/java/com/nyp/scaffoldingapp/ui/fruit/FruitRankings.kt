package com.nyp.scaffoldingapp.ui.fruit

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nyp.scaffoldingapp.data.Fruit
import com.nyp.scaffoldingapp.data.FruitData
import practice.wk03.MockScreen

@Composable
fun FruitRankings(
    modifier: Modifier = Modifier,
    onFruitClick: (Int) -> Unit = {},
    viewModel: FruitViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "FruitForum",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(16.dp))

        Text(
            "Fruit of the Day",
            style = MaterialTheme.typography.headlineSmall
        )
        HorizontalDivider(Modifier.padding(vertical = 16.dp))

        when (val current = state) {
            is FruitUiState.Loading -> {
                if (current.previousData == null) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    RankingList(current.previousData, onFruitClick)
                }
            }

            is FruitUiState.Ready -> RankingList(current.data, onFruitClick)

            is FruitUiState.Failed -> {
                Text(current.message, color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(8.dp))
                Button(onClick = viewModel::load) { Text("Refresh") }
                Spacer(Modifier.height(16.dp))
                if (current.previousData != null) {
                    RankingList(current.previousData, onFruitClick)
                }
            }
        }
    }
}

@Composable
private fun RankingList(
    data: FruitData,
    onFruitClick: (Int) -> Unit
) {
    // Highest net score first. Ties are broken by most likes, then name.
    val ranked = remember(data.fruits) {
        data.fruits.sortedWith(
            compareByDescending<Fruit> { it.likes - it.dislikes }
                .thenByDescending { it.likes }
                .thenBy { it.name }
        )
    }

    if (ranked.isEmpty()) {
        Text("No fruits to rank yet.")
        return
    }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        itemsIndexed(ranked, key = { _, fruit -> fruit.id }) { index, fruit ->
            RankingRow(
                rank = index + 1,
                fruit = fruit,
                onClick = { onFruitClick(fruit.id) }
            )
        }
    }
}


//@Composable
//private fun RankingRow(rank: Int, fruit: Fruit) {
//    Card(
//        modifier = Modifier.fillMaxWidth(),
//        shape = RoundedCornerShape(12.dp)
//    ) {
//        Row(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(12.dp),
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            Text(
//                "#$rank",
//                style = MaterialTheme.typography.titleLarge,
//                fontWeight = FontWeight.Bold,
//                color = MaterialTheme.colorScheme.primary,
//                modifier = Modifier.width(48.dp)
//            )
//
//            Text(fruitEmoji(fruit.name), style = MaterialTheme.typography.headlineMedium)
//            Spacer(Modifier.width(12.dp))
//
//            Column(modifier = Modifier.weight(1f)) {
//                Text(fruit.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
//                Text(
//                    fruit.category,
//                    style = MaterialTheme.typography.labelMedium,
//                    color = MaterialTheme.colorScheme.onSurfaceVariant
//                )
//            }
//
//            Column(horizontalAlignment = Alignment.End) {
//                Text("👍 ${fruit.likes}", color = Color(0xFF2E7D32))
//                Text("👎 ${fruit.dislikes}", color = MaterialTheme.colorScheme.error)
//            }
//        }
//    }
//}

@Composable
private fun RankingRow(
    rank: Int,
    fruit: Fruit,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "#$rank",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.width(48.dp)
            )

            Text(fruitEmoji(fruit.name), style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    fruit.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    fruit.category,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text("👍 ${fruit.likes}", color = Color(0xFF2E7D32))
                Text("👎 ${fruit.dislikes}", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun FruitApp() {
    val fruitViewModel: FruitViewModel = viewModel()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var selectedFruitId by rememberSaveable { mutableStateOf<Int?>(null) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = tab == 0,
                    onClick = { tab = 0; selectedFruitId = null },
                    icon = { Text("🍎") }, label = { Text("Today") }
                )
                NavigationBarItem(
                    selected = tab == 1,
                    onClick = { tab = 1; selectedFruitId = null },
                    icon = { Text("🏆") }, label = { Text("Rankings") }
                )
            }
        }
    ) { padding ->
        when {
            tab == 0 -> FruitOfTheDay(Modifier.padding(padding), fruitViewModel)

            selectedFruitId != null -> FruitDetail(
                fruitId = selectedFruitId!!,
                onBack = { selectedFruitId = null },
                modifier = Modifier.padding(padding),
                viewModel = fruitViewModel
            )

            else -> FruitRankings(
                modifier = Modifier.padding(padding),
                onFruitClick = { selectedFruitId = it },
                viewModel = fruitViewModel
            )
        }
    }
}

// Same emoji mapping as FruitCard. Move FruitCard to use this too so there is one copy.
internal fun fruitEmoji(name: String): String = when (name) {
    "Strawberry" -> "🍓"
    "Mango" -> "🥭"
    "Watermelon" -> "🍉"
    "Pineapple" -> "🍍"
    "Apple" -> "🍎"
    "Dragon Fruit" -> "🐉"
    else -> "🍇"
}