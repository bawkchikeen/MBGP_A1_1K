package com.nyp.scaffoldingapp.ui.fruit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nyp.scaffoldingapp.data.FruitData
import com.nyp.scaffoldingapp.data.FruitComment
import com.nyp.scaffoldingapp.data.FruitApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.net.SocketTimeoutException
import java.time.LocalDate

class FruitViewModel : ViewModel()
{
    private val _state = MutableStateFlow<FruitUiState>(FruitUiState.Loading())
    val state: StateFlow<FruitUiState> = _state

    init
    {
        load()
    }

    // Fetch fruits from API
    fun load()
    {
        viewModelScope.launch {
            //Get previously loaded data
            val previousData = when (val current = _state.value){
                is FruitUiState.Ready -> current.data
                is FruitUiState.Loading -> current.previousData
                is FruitUiState.Failed -> current.previousData
            }
            _state.value = FruitUiState.Loading(previousData)
            try
            {
                val response = FruitApi.fetchFruits()
                val newData = FruitData(
                    fruits = response.fruits,
                    dailyFruitByDate = response.dailyFruitByDate,
                    currentDate = LocalDate.now(),
                    votesByDate = previousData?.votesByDate ?: emptyMap(),
//                    votesByFruit = previousData?.votesByFruit ?: emptyMap()
                )
                _state.value = FruitUiState.Ready(newData)
            }
            catch (e: SocketTimeoutException)
            { // 1. too slow
                _state.value = FruitUiState.Failed(
                    "The server took too long to answer. Try again.",
                    previousData
                )
            }
            catch (e: CancellationException)
            { // 2. the ViewModel is closing
                throw e
            }
            catch (e: Exception)
            { // 3. everything else
                _state.value = FruitUiState.Failed(
                    "Unable to load fruits. Check your connection.",
                    previousData
                )
            }
        }
    }
    //Helper function to update FruitData
    private fun updateData(update: (FruitData) -> FruitData)
    {
        _state.value = when (val current = _state.value)
        {
            is FruitUiState.Ready ->
            {
                current.copy(data = update(current.data))
            }
            is FruitUiState.Loading ->
            {
                current.copy(previousData = current.previousData?.let { update(it) })
            }

            is FruitUiState.Failed ->
            {
                current.copy(previousData = current.previousData?.let { update(it) })
            }
        }
    }

    fun refreshDate()
    {
        val today = LocalDate.now()
        updateData { data ->
            data.copy(
                currentDate = today
            )
        }
    }

    // Vote like or dislike
    fun vote(fruitId: Int, vote: String)
    {
        val current = when (val currentData = _state.value) {
            is FruitUiState.Ready -> currentData.data
            is FruitUiState.Loading -> currentData.previousData
            is FruitUiState.Failed -> currentData.previousData
        } ?: return

        val date = current.currentDate.toString()
        val previousVote = current.votesByDate[date]

        // Dont count the same vote twice
        if (previousVote == vote) return
        // map goes through every item in a list and creates a new list based on what is returned for each item. (foreach loop? kinda)
        val updatedFruits = current.fruits.map { fruit ->
            if (fruit.id == fruitId) // if current fruit is the one selected
            {
                // return a copy with updated votes from user
                fruit.copy( // add a like/dislike as needed (remove previous vote from the calculation so no double votes)
                    likes = fruit.likes + (if (vote == "like") 1 else 0) - (if (previousVote == "like") 1 else 0),
                    dislikes = fruit.dislikes + (if (vote == "dislike") 1 else 0) - (if (previousVote == "dislike") 1 else 0)
                )
            }
            else //else just return same fruit
            {
                fruit
            }
        } //update fruits list with new data, + adds an entry to votesByDate, if date already exists replace entry
        updateData { data ->
            data.copy(
                fruits = updatedFruits,
                votesByDate = data.votesByDate + (date to vote)
            )
        }
    }
    // Vote on any fruit from the detail page (tracked per fruit, not per date)
    fun voteOnFruit(fruitId: Int, vote: String)
    {
        val current = when (val s = _state.value) {
            is FruitUiState.Ready -> s.data
            is FruitUiState.Loading -> s.previousData
            is FruitUiState.Failed -> s.previousData
        } ?: return

        val previousVote = current.votesByFruit[fruitId]
        if (previousVote == vote) return

        val updatedFruits = current.fruits.map { fruit ->
            if (fruit.id == fruitId)
            {
                fruit.copy(
                    likes = fruit.likes + (if (vote == "like") 1 else 0) - (if (previousVote == "like") 1 else 0),
                    dislikes = fruit.dislikes + (if (vote == "dislike") 1 else 0) - (if (previousVote == "dislike") 1 else 0)
                )
            }
            else fruit
        }
        updateData { data ->
            data.copy(
                fruits = updatedFruits,
                votesByFruit = data.votesByFruit + (fruitId to vote)
            )
        }
    }
    // Add a comment to a fruit
    fun addComment(fruitId: Int, text: String)
    {
        updateData { data ->
            val updatedFruits = data.fruits.map { fruit ->
                if (fruit.id == fruitId)
                {
                    val newComment =
                        FruitComment(id = (fruit.comments.maxOfOrNull { it.id } ?: 0) + 1,
                            username = "You",
                            text = text)
                    fruit.copy(
                        comments = fruit.comments + newComment
                    )
                }
                else
                {
                    fruit
                }
            }
            data.copy(
                fruits = updatedFruits
            )
        }
    }
}