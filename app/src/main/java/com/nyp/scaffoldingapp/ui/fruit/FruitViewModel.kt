package com.nyp.scaffoldingapp.ui.fruit

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nyp.scaffoldingapp.data.Fruit
import com.nyp.scaffoldingapp.data.FruitData
import com.nyp.scaffoldingapp.data.FruitComment
import com.nyp.scaffoldingapp.data.FruitApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.net.SocketTimeoutException
import java.time.LocalDate

data class PendingComment(
    val fruitId: Int,
    val text: String
)

class FruitViewModel : ViewModel()
{
    // Private and mutable inside; public and read-only outside.
    private val _state = MutableStateFlow<FruitUiState>(FruitUiState.Loading())
    val state: StateFlow<FruitUiState> = _state

    private val _voteError = MutableStateFlow<String?>(null)
    val voteError: StateFlow<String?> = _voteError

    private val _pendingVote = MutableStateFlow<String?>(null)
    val pendingVote: StateFlow<String?> = _pendingVote

    private val _pendingComment = MutableStateFlow<PendingComment?>(null)
    val pendingComment: StateFlow<PendingComment?> = _pendingComment

    private val _commentError = MutableStateFlow<String?>(null)
    val commentError: StateFlow<String?> = _commentError

    init { load() }
    private var loadJob: Job? = null
    // Fetch fruits from API
    fun load()
    {
        // Prevent multiple requests from running simultaneously
        if (loadJob?.isActive == true) return
        // Clear vote error
        _voteError.value = null

        loadJob = viewModelScope.launch {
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

                val savedVotes = previousData?.votesByFruit ?: emptyMap()

                //Apply locally saved votes (remove when using real server)
                val updatedFruits = applyLocalVotes(
                    fruits = response.fruits,
                    votesByFruit = savedVotes
                )

                val newData = FruitData(
                    fruits = updatedFruits,
                    dailyFruitByDate = response.dailyFruitByDate,
                    currentDate = LocalDate.now(),
                    votesByFruit = savedVotes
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
    {//Get current FruitData, modify it and pass the updated FruitData back into FruitUiState
        _state.value = when (val current = _state.value)
        {
            is FruitUiState.Ready ->
            {
                current.copy(data = update(current.data))
            }
            is FruitUiState.Loading ->
            {// ?.let = if previousData is not null, pass it to the update function. otherwise null
                current.copy(previousData = current.previousData?.let { update(current.previousData) })
            }
            is FruitUiState.Failed ->
            {
                current.copy(previousData = current.previousData?.let { update(current.previousData) })
            }
        }
    }

    fun refreshDate()
    {
        Log.d("FruitDebug", "refreshDate called")
        val today = LocalDate.now()
        updateData { data ->
            data.copy(
                currentDate = today
            )
        }
    }

    // Vote on any fruit tracked per fruit
    fun voteOnFruit(fruitId: Int, vote: String)
    {
        val current = when (val s = _state.value) {
            is FruitUiState.Ready -> s.data
            is FruitUiState.Loading -> s.previousData
            is FruitUiState.Failed -> s.previousData
        } ?: return

        val previousVote = current.votesByFruit[fruitId]

        // Don't submit the same vote again
        if (previousVote == vote) return
        // If still trying to vote return
        if (_pendingVote.value != null) return

        viewModelScope.launch {
            _pendingVote.value = vote
            _voteError.value = null

            try {
                // Submit the vote to the API first
                FruitApi.submitVote(
                    userId = "user_001",
                    fruitId = fruitId,
                    date = current.currentDate.toString(),
                    vote = vote
                )

                // Only update local counts if the POST succeeds
                updateData { data ->
                    val oldVote = data.votesByFruit[fruitId]
                    // map goes through every item in a list and creates a new list based on what is returned for each item.
                    // (foreach loop? kinda)
                    val updatedFruits = data.fruits.map { fruit ->
                        if (fruit.id == fruitId) {// if current fruit is the one selected
                            // return a copy with updated votes from user
                            fruit.copy(// add a like/dislike as needed (remove previous vote from the calculation so no double votes)
                                likes = fruit.likes + (if (vote == "like") 1 else 0) - (if (oldVote == "like") 1 else 0),
                                dislikes = fruit.dislikes + (if (vote == "dislike") 1 else 0) - (if (oldVote == "dislike") 1 else 0)
                            )
                        } else { //else just return same fruit
                            fruit
                        }
                    }

                    data.copy(//update fruits list with new data, + adds an entry to votesByFruit, if vote already exists replace entry
                        fruits = updatedFruits,
                        votesByFruit = data.votesByFruit + (fruitId to vote)
                    )
                }

            }
            catch (e: SocketTimeoutException)
            {
                Log.e("FruitVote", "Took too long to submit vote", e)
                _voteError.value = "Server took too long to respond. Try again."
            }
            catch (e: CancellationException)
            {
                throw e
            }
            catch (e: Exception)
            {
                Log.e("FruitVote", "Failed to submit vote", e)
                _voteError.value = "Unable to submit your vote. Check your connection."
            }
            finally
            {
                _pendingVote.value = null
            }
        }
    }

    // Add a comment to a fruit
    fun addComment(fruitId: Int, comment: String)
    {
        //remove whitespace
        val trimmedComment = comment.trim()
        //if comment blank return
        if (trimmedComment.isBlank()) return
        //if another comment still pending return
        if (_pendingComment.value != null) return

        viewModelScope.launch {
            _pendingComment.value = PendingComment(fruitId = fruitId, text = trimmedComment)
            _commentError.value = null

            try
            {
                // Send the comment to the API first
                FruitApi.submitComment(
                    userId = "user_001",
                    fruitId = fruitId,
                    username = "You",
                    text = trimmedComment
                )

                updateData { data ->
                    // map: perform operations on data and produce new list
                    val updatedFruits = data.fruits.map { fruit ->
                        if (fruit.id == fruitId)
                        {
                            //find next available id for comment (probably let the database do it irl)
                            val nextId = (fruit.comments.maxOfOrNull { it.id } ?: 0) + 1
                            //add newComment to selected fruit
                            fruit.copy(
                                comments = fruit.comments + FruitComment(
                                    id = nextId,
                                    username = "You",
                                    text = trimmedComment
                                )
                            )
                        }
                        else
                        {
                            fruit
                        }
                    }
                    //apply updatedFruits to FruitsData
                    data.copy(fruits = updatedFruits)
                }
            }
            catch (e: SocketTimeoutException)
            {
                Log.e("FruitComment", "Took too long to submit comment", e)
                _commentError.value = "Server took too long to respond. Try again."
            }
            catch (e: CancellationException)
            {
                throw e
            }
            catch (e: Exception)
            {
                Log.e("FruitComment", "Failed to submit comment", e)
                _commentError.value = "Unable to submit your comment. Check your connection."
            }
            finally
            {
                _pendingComment.value = null
            }
        }
    }

    //Temporary Helper function to apply local votes, remove when using actual server
    private fun applyLocalVotes(
        fruits: List<Fruit>,
        votesByFruit: Map<Int, String>
    ): List<Fruit> {

        return fruits.map { fruit ->
            val vote = votesByFruit[fruit.id]

            when (vote) {
                "like" -> fruit.copy(likes = fruit.likes + 1)
                "dislike" -> fruit.copy(dislikes = fruit.dislikes + 1)
                else -> fruit
            }
        }
    }
}