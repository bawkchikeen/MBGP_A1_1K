package com.nyp.scaffoldingapp.ui.fruit

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun FruitDetail(
    fruitId: Int,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FruitViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()
    val pendingVote by viewModel.pendingVote.collectAsState()
    val pendingComment by viewModel.pendingComment.collectAsState()
    val commentError by viewModel.commentError.collectAsState()
    val voteError by viewModel.voteError.collectAsState()

    val errorMessage = voteError
        ?: commentError
        ?: (state as? FruitUiState.Failed)?.message

    // Phone back button/gesture returns to the rankings
    BackHandler(onBack = onBack)

    val data = when (val s = state) {
        is FruitUiState.Ready -> s.data
        is FruitUiState.Loading -> s.previousData
        is FruitUiState.Failed -> s.previousData
    }
    val fruit = data?.fruits?.find { it.id == fruitId }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        errorMessage?.let { message ->
            ErrorMessage(
                message = message,
                onRetry = viewModel::load
            )
        }
        Spacer(Modifier.height(8.dp))
        if (state is FruitUiState.Loading){
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
                Spacer(Modifier.height(8.dp))
            }
        }
        else
        {
            TextButton(onClick = onBack) { Text("Back to rankings") }
        }
        Spacer(Modifier.height(8.dp))

        if (fruit == null) {
            when (state) {
                is FruitUiState.Loading -> FruitSkeleton()
                is FruitUiState.Failed -> Text("Unable to load fruit.")
                is FruitUiState.Ready -> Text("Fruit not found.")
            }
        } else {
            FruitCard(fruit)
            Spacer(Modifier.height(24.dp))

            VoteSection(
                fruit = fruit,
                selectedVote = data?.votesByFruit?.get(fruit.id),
                pendingVote = pendingVote,
                onLike = { viewModel.voteOnFruit(fruit.id, "like") },
                onDislike = { viewModel.voteOnFruit(fruit.id, "dislike") }
            )
            Spacer(Modifier.height(24.dp))
            CommentSection(
                fruit = fruit,
                pendingComment = pendingComment,
                commentError = commentError,
                onAddComment = { comment -> viewModel.addComment(fruit.id, comment) }
            )
        }
    }
}