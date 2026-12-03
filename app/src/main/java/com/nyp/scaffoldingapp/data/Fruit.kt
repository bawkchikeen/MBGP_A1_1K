package com.nyp.scaffoldingapp.data

import java.time.LocalDate
//Api Call Data
data class FruitData(
    val fruits: List<Fruit> = emptyList(),
    val dailyFruitByDate: Map<String, Int> = emptyMap(),
    val currentDate: LocalDate = LocalDate.now(),
    val votesByDate: Map<String, String> = emptyMap(),
    val votesByFruit: Map<Int, String> = emptyMap()
)


data class FruitComment (
    val id:Int,
    val username:String,
    val text:String
)

data class Fruit (
    val id:Int,
    val name:String,
    val category:String,
    val description:String,
    val likes:Int,
    val dislikes:Int,
    val emoji:String,
    val comments:List<FruitComment>
)