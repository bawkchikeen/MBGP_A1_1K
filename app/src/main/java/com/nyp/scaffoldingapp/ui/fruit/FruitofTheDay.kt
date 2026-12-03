package com.nyp.scaffoldingapp.ui.fruit

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.app.PendingIntentCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nyp.scaffoldingapp.data.Fruit
import com.nyp.scaffoldingapp.data.FruitData
import java.time.format.DateTimeFormatter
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
    val voteError by viewModel.voteError.collectAsState()
    val pendingVote by viewModel.pendingVote.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        Spacer(Modifier.height(12.dp))

        //Display Vote error first, if not display State error
        val errorMessage = voteError ?: (state as? FruitUiState.Failed)?.message

        errorMessage?.let { message ->
            ErrorMessage(
                message = message,
                onRetry = viewModel::load
            )
        }

        when (val current = state) {

            is FruitUiState.Loading -> {
                if (current.previousData == null) {
                    Skeleton()
                }
                else {
                    FOTDContent(
                        data = current.previousData,
                        viewModel = viewModel,
                        pendingVote = pendingVote
                    )
                }
            }

            is FruitUiState.Ready -> {
                Log.d("FruitDebug", "FruitUiState Ready")
                FOTDContent(
                    data = current.data,
                    viewModel = viewModel,
                    pendingVote = pendingVote
                )
            }

            is FruitUiState.Failed ->
            {
                Log.d("FruitDebug", "FruitUiState Failed")
                if (current.previousData != null)
                {
                    FOTDContent(
                        data = current.previousData,
                        viewModel = viewModel,
                        pendingVote = pendingVote
                    )

                }
            }
        }
    }
}

@Composable
private fun FOTDContent(
    data: FruitData,
    viewModel: FruitViewModel,
    pendingVote: String? = null,
) {
    // Get the selected date
    val dateKey = data.currentDate.toString()
    val formattedDate = data.currentDate.format(
        DateTimeFormatter.ofPattern("d MMM yyyy")
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            formattedDate,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
    }
    HorizontalDivider(Modifier.padding(vertical = 16.dp))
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

        val selectedVote = data.votesByFruit[fruitId]

        VoteSection(
            fruit = fruit,
            selectedVote = selectedVote,
            pendingVote = pendingVote,
            onLike = {viewModel.voteOnFruit(fruit.id, "like")},
            onDislike = {viewModel.voteOnFruit(fruit.id, "dislike")}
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
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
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
                text = fruit.emoji,
                style = MaterialTheme.typography.displayLarge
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
    pendingVote: String?,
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
                enabled = pendingVote == null,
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
                onClick = onDislike,
                enabled = pendingVote == null,
                modifier = Modifier.weight(1f),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("👎 Dislike")
                    Text("${fruit.dislikes}")
                }
            }
        }

        if (pendingVote != null) {
            Text(
                "Loading...",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        else if (selectedVote != null)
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