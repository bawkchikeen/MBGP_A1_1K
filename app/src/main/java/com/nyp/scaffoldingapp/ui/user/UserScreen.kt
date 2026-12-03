package com.nyp.scaffoldingapp.ui.user

import android.R
import android.graphics.Paint
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.contentType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nyp.scaffoldingapp.data.User

@Preview(showBackground = true)
@Composable
fun UserScreen(
    modifier: Modifier = Modifier,
    viewModel: UserViewModel = viewModel()          // the same ViewModel survives rotation
) {
    // Subscribe: whenever the ViewModel sets a new state, this screen recomposes.
    val state by viewModel.state.collectAsState()

    Box(modifier.fillMaxSize().padding(24.dp)) {
        // "val current = state" is needed: Kotlin cannot smart-cast a delegated property.
        when (val current = state) {
            is UiState.Loading -> Skeleton()
            is UiState.Ready -> UserContent(current.user)
            is UiState.Failed -> ErrorMessage(current.message, onRetry = viewModel::load)
        }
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
private fun UserContent(user: User) {
    Column(modifier =  Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally)
    {
        Row(Modifier.fillMaxWidth(),) {
            Column(modifier =  Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    user.name,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    user.email,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    user.city,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun ErrorMessage(message: String, onRetry: () -> Unit) {
    // TODO 12: show the message, and a Retry button that calls onRetry.
    Column(modifier =  Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally)
    {
        Button(onClick = onRetry
        )
        {
            Text("Refresh")
        }
        Text(message)
    }
}

