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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nyp.scaffoldingapp.data.Fruit
import com.nyp.scaffoldingapp.data.FruitData
import java.time.format.DateTimeFormatter
import kotlin.collections.get

@Preview(showBackground = true)
@Composable
fun FruitOfTheDay(
    modifier: Modifier = Modifier,
    viewModel: FruitViewModel = viewModel()
)
{
    //collect states
    val state by viewModel.state.collectAsState()
    val voteError by viewModel.voteError.collectAsState()
    val pendingVote by viewModel.pendingVote.collectAsState()
    val pendingComment by viewModel.pendingComment.collectAsState()
    val commentError by viewModel.commentError.collectAsState()


    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {


        //Display Vote error first, then comment error, then State error
        val errorMessage = voteError
            ?: commentError
            ?: (state as? FruitUiState.Failed)?.message

        errorMessage?.let { message ->
            ErrorMessage(
                message = message,
                onRetry = viewModel::load
            )
        }

        when (val current = state) {

            is FruitUiState.Loading -> {
                if (current.previousData == null) {
                    FruitSkeleton()
                }
                else {
                    FOTDContent(
                        data = current.previousData,
                        viewModel = viewModel,
                        pendingVote = pendingVote,
                        pendingComment = pendingComment,
                        commentError = commentError,
                        state = state,
                    )
                }
            }

            is FruitUiState.Ready -> {
                Log.d("FruitDebug", "FruitUiState Ready")
                FOTDContent(
                    data = current.data,
                    viewModel = viewModel,
                    pendingVote = pendingVote,
                    pendingComment = pendingComment,
                    commentError = commentError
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
                        pendingVote = pendingVote,
                        pendingComment = pendingComment,
                        commentError = commentError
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
    pendingComment: PendingComment? = null,
    commentError: String? = null,
    state: FruitUiState? = null,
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
        if (state is FruitUiState.Loading){
            CircularProgressIndicator()
        }
        else
        {
            Text(
                formattedDate,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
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
            pendingComment = pendingComment,
            commentError = commentError,
            onAddComment = { comment ->
                viewModel.addComment(fruit.id, comment)
            }
        )
    }
    else
    {
        Text("No fruit available for this date.")
    }
}


@Composable
internal fun FruitSkeleton(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()

        Spacer(Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(Modifier.height(16.dp))

        // Fruit card placeholder
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Emoji
                SkeletonPlaceholder(
                    modifier = Modifier.size(80.dp)
                )

                Spacer(Modifier.height(16.dp))

                // Fruit name
                SkeletonPlaceholder(
                    modifier = Modifier
                        .width(160.dp)
                        .height(28.dp)
                )

                Spacer(Modifier.height(8.dp))

                // Category
                SkeletonPlaceholder(
                    modifier = Modifier
                        .width(90.dp)
                        .height(18.dp)
                )

                Spacer(Modifier.height(16.dp))

                // Description
                SkeletonPlaceholder(
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .height(16.dp)
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // Voting section
        SkeletonPlaceholder(
            modifier = Modifier
                .fillMaxWidth(0.5f)
                .height(24.dp)
        )

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SkeletonPlaceholder(
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
            )

            SkeletonPlaceholder(
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
            )
        }

        Spacer(Modifier.height(24.dp))

        // Comment input placeholder
        SkeletonPlaceholder(
            modifier = Modifier
                .fillMaxWidth(0.6f)
                .height(24.dp)
        )

        Spacer(Modifier.height(12.dp))

        SkeletonPlaceholder(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
        )

        Spacer(Modifier.height(8.dp))

        SkeletonPlaceholder(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        )

        Spacer(Modifier.height(24.dp))

        // Existing comments placeholder
        SkeletonPlaceholder(
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .height(24.dp)
        )

        Spacer(Modifier.height(12.dp))

        repeat(3) {
            SkeletonPlaceholder(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(75.dp)
            )

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun SkeletonPlaceholder(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(8.dp)
            )
    )
}


@Composable
internal fun ErrorMessage(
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
    Card(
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
    modifier: Modifier = Modifier,
    pendingComment: PendingComment? = null,
    commentError: String? = null,
) {
    var commentText by rememberSaveable(fruit.id) {mutableStateOf("") }
    var wasSubmitting by remember(fruit.id) {mutableStateOf(false) }

    val isSubmitting = pendingComment?.fruitId == fruit.id

    // Clear the input only after a successful submission
    LaunchedEffect(pendingComment, commentError) {
        if (isSubmitting)
        {
            wasSubmitting = true
        }
        else if (wasSubmitting)
        {
            if (commentError == null) {
                commentText = ""
            }
            wasSubmitting = false
        }
    }

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            "Leave a comment",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = commentText,
            onValueChange = { commentText = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("What do you think about this fruit?")
            },
            minLines = 3,
            enabled = !isSubmitting && pendingComment == null
        )

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = {onAddComment(commentText.trim())},
            modifier = Modifier.fillMaxWidth(),
            enabled = commentText.isNotBlank() && pendingComment == null
        ) {
            Text(
                if (isSubmitting) "Posting..." else "Post Comment"
            )
        }

        if (commentError != null) {
            Spacer(Modifier.height(8.dp))

            Text(
                commentError,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(Modifier.height(24.dp))

        Text(
            "Community Comments (${fruit.comments.size})",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(Modifier.height(12.dp))

        // Temporary grey comment while the POST is running
        if (isSubmitting) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "You",
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.width(8.dp))

                        Text(
                            "Posting...",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }

                    Spacer(Modifier.height(4.dp))

                    Text(
                        pendingComment.text,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (fruit.comments.isEmpty() && !isSubmitting) {
            Text(
                "No comments yet. Be the first to comment!",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            // Reverse the order so the newest comment appears first
            fruit.comments.asReversed().forEach { comment ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(
                            comment.username,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(4.dp))

                        Text(comment.text)
                    }
                }
            }
        }
    }
}
