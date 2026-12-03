package com.nyp.scaffoldingapp.ui.fruit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.nyp.scaffoldingapp.data.Fruit
import com.nyp.scaffoldingapp.data.FruitData
import kotlin.collections.get
import kotlin.text.get

@Preview(showBackground = true)
@Composable
fun FruitOfTheDay(
    modifier: Modifier = Modifier,
    viewModel: FruitViewModel = viewModel()
)
{
    val state by viewModel.state.collectAsState()

    // Update date when app is first opened/return to app/resume after being in bg
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshDate()
    }
    LaunchedEffect(Unit) { //when page is reopened
        viewModel.refreshDate()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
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

        Spacer(Modifier.height(12.dp))

        HorizontalDivider(Modifier.padding(vertical = 16.dp))

        when (val current = state) {

            is FruitUiState.Loading -> {
                if (current.previousData == null) {
                    Skeleton()
                }
                else {
                    FOTDContent(
                        data = current.previousData,
                        viewModel = viewModel
                    )
                }
            }

            is FruitUiState.Ready -> {
                FOTDContent(
                    data = current.data,
                    viewModel = viewModel
                )
            }

            is FruitUiState.Failed -> {
                Column {
                    ErrorMessage(
                        message = current.message,
                        onRetry = viewModel::load
                    )

                    if (current.previousData != null) {
                        FOTDContent(
                            data = current.previousData,
                            viewModel = viewModel
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FOTDContent(
    data: FruitData,
    viewModel: FruitViewModel
) {
    // Get the selected date
    val dateKey = data.currentDate.toString()
    // Find which fruit belongs to this date
    val fruitId = data.dailyFruitByDate[dateKey]
        ?: if (data.fruits.isNotEmpty())
        {// set fruitId to dailyFruitByDate, failing that, check if the list of fruits is not empty and fall back to if/else statement
            val index = Math.floorMod( // Calc Remainder
                data.currentDate.toEpochDay(), //Convert date to how many days since epoch 01011970
                data.fruits.size.toLong()  // Convert fruits.size to Long
            ).toInt()

            data.fruits[index].id // Get fruit of te day for that day
        }
        else
        {
            null
        }

    val fruit = data.fruits.find { it.id == fruitId }

    if (fruit != null)
    {
        FruitCard(fruit)
        Spacer(Modifier.height(24.dp))

        val selectedVote = data.votesByDate[dateKey]

        VoteSection(
            fruit = fruit,
            selectedVote = selectedVote,
            onLike = {viewModel.vote(fruit.id, "like")},
            onDislike = {viewModel.vote(fruit.id, "dislike")}
        )
        Spacer(Modifier.height(24.dp))
        CommentSection(
            fruit = fruit,
            onAddComment = { comment -> viewModel.addComment(
                fruit.id,
                comment)
            }
        )
    }
    else
    {
        Text("No fruit available for this date.")
    }
}

@Composable
private fun Skeleton() {
    Column(modifier =  Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally)
    {
        Row(Modifier.fillMaxWidth()) {
            Column(modifier =  Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Loading",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.headlineSmall
                )
                Text("",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodySmall
                )
                Text("",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun ErrorMessage(
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            message,
            color = MaterialTheme.colorScheme.error
        )
        Spacer(Modifier.height(8.dp))
        Button(onClick = onRetry)
        {
            Text("Refresh")
        }
    }
}
// Components
@Composable
internal fun FruitCard(
    fruit: Fruit, modifier: Modifier = Modifier
)
{
    Card( //CHECK what is a card
        modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Temporary fruit illustration
            Text(
                text = when (fruit.name)
                {
                    "Strawberry" -> "🍓"
                    "Mango" -> "🥭"
                    "Watermelon" -> "🍉"
                    "Pineapple" -> "🍍"
                    "Apple" -> "🍎"
                    "Dragon Fruit" -> "🐉"
                    else -> "🍇"
                }, style = MaterialTheme.typography.displayLarge
            )

            Spacer(Modifier.height(12.dp))

            Text(
                fruit.name,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                fruit.category,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelLarge
            )

            Spacer(Modifier.height(8.dp))

            Text(
                fruit.description, style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}


// VOTING SECTION
@Composable
internal fun VoteSection(
    fruit: Fruit,
    selectedVote: String?,
    onLike: () -> Unit,
    onDislike: () -> Unit,
    modifier: Modifier = Modifier
)
{
    Column(modifier = modifier.fillMaxWidth()) {

        Text(
            "What do you think?", style = MaterialTheme.typography.titleLarge
        )

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // Like button
            Button(
                onClick = onLike,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedVote == "like") Color(0xFF2E7D32)
                    else MaterialTheme.colorScheme.primary
                )
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("👍 Like")
                    Text("${fruit.likes}")
                }
            }

            // Dislike button
            OutlinedButton(
                onClick = onDislike, modifier = Modifier.weight(1f)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("👎 Dislike")
                    Text("${fruit.dislikes}")
                }
            }
        }

        if (selectedVote != null)
        {
            Text(
                "You voted: $selectedVote",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}


// COMMENT SECTION
@Composable
internal fun CommentSection(
    fruit: Fruit,
    onAddComment: (String) -> Unit,
    modifier: Modifier = Modifier
)
{

    var commentText by rememberSaveable(fruit.id) {
        mutableStateOf("")
    }

    Column(
        modifier = modifier.fillMaxWidth()
    ) {

        Text(
            "Leave a comment", style = MaterialTheme.typography.titleLarge
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = commentText,
            onValueChange = { commentText = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("What do you think about this fruit?")
            },
            minLines = 3
        )

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = {
                onAddComment(commentText.trim())
                commentText = ""
            }, modifier = Modifier.fillMaxWidth(), enabled = commentText.isNotBlank()
        ) {
            Text("Post Comment")
        }

        Spacer(Modifier.height(24.dp))

        Text(
            "Community Comments (${fruit.comments.size})",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(Modifier.height(12.dp))

        if (fruit.comments.isEmpty())
        {

            Text(
                "No comments yet. Be the first to comment!",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

        }
        else
        {

            fruit.comments.forEach { comment ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {

                        Text(
                            comment.username, fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(4.dp))

                        Text(comment.text)
                    }
                }
            }
        }
    }
}