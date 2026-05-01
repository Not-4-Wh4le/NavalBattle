package com.example.navalbattle.domain.models

data class Cell(
    val x: Int = 0,
    val y: Int = 0,
    var status: CellState = CellState.EMPTY
)
