package com.nyp.scaffoldingapp.ui.forum

import com.nyp.scaffoldingapp.data.ForumData

sealed interface ForumUiState {
    data class Loading(
        val previousData: ForumData? = null
    ) : ForumUiState

    data class Ready(
        val data: ForumData
    ) : ForumUiState

    data class Failed(
        val message: String,
        val previousData: ForumData? = null
    ) : ForumUiState
}

data class ForumValidationErrors(
    val title: String? = null,
    val description: String? = null,
    val tag: String? = null,
    val comment: String? = null
)

enum class ForumSortOrder {
    NEWEST,
    POPULAR
}
