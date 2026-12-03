package com.nyp.scaffoldingapp.ui.fruit

import com.nyp.scaffoldingapp.data.FruitData
sealed interface FruitUiState {

    //Check if there is prevData provided, else fallback to null
    data class Loading(val previousData: FruitData? = null) : FruitUiState

    data class Ready(val data: FruitData) : FruitUiState

    data class Failed(val message: String, val previousData: FruitData? = null) : FruitUiState
}