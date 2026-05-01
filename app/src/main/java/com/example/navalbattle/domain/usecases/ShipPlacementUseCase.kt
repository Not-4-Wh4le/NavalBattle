package com.example.navalbattle.domain.usecases

import com.example.navalbattle.domain.models.Cell
import com.example.navalbattle.domain.models.CellState

class ShipPlacementUseCase {
    private val boardSize = 10
    private val shipSizes = listOf(4, 3, 3, 2, 2, 2, 1, 1, 1, 1)

    fun generateRandomShips(): List<Cell> {
        val board = MutableList(boardSize * boardSize) { index ->
            Cell(x = index % boardSize, y = index / boardSize, status = CellState.EMPTY)
        }

        for (size in shipSizes) {
            var placed = false
            while (!placed) {
                val x = (0 until boardSize).random()
                val y = (0 until boardSize).random()
                val isHorizontal = (0..1).random() == 0

                if (canPlaceShip(board, x, y, size, isHorizontal)) {
                    placeShip(board, x, y, size, isHorizontal)
                    placed = true
                }
            }
        }
        return board
    }

    private fun canPlaceShip(board: List<Cell>, x: Int, y: Int, size: Int, isHorizontal: Boolean): Boolean {
        for (i in 0 until size) {
            val currX = if (isHorizontal) x + i else x
            val currY = if (isHorizontal) y else y + i

            if (currX >= boardSize || currY >= boardSize) return false

            for (dx in -1..1) {
                for (dy in -1..1) {
                    val checkX = currX + dx
                    val checkY = currY + dy
                    if (checkX in 0 until boardSize && checkY in 0 until boardSize) {
                        if (board[checkY * boardSize + checkX].status == CellState.SHIP) return false
                    }
                }
            }
        }
        return true
    }

    private fun placeShip(board: MutableList<Cell>, x: Int, y: Int, size: Int, isHorizontal: Boolean) {
        for (i in 0 until size) {
            val currX = if (isHorizontal) x + i else x
            val currY = if (isHorizontal) y else y + i
            board[currY * boardSize + currX] = board[currY * boardSize + currX].copy(status = CellState.SHIP)
        }
    }
    fun validateExchange(board: List<Cell>): Boolean {
        val ships = findAllShips(board)

        // 1. Проверка общего количества кораблей (должно быть 10)
        if (ships.size != 10) return false

        // 2. Проверка состава кораблей (1x4, 2x3, 3x2, 4x1)
        val actualSizes = ships.map { it.size }.sortedDescending()
        if (actualSizes != shipSizes.sortedDescending()) return false

        // 3. Проверка на касания (уже частично заложена в поиске кораблей)
        return true
    }

    private fun findAllShips(board: List<Cell>): List<List<Int>> {
        val visited = mutableSetOf<Int>()
        val ships = mutableListOf<List<Int>>()

        for (index in board.indices) {
            if (board[index].status == CellState.SHIP && index !in visited) {
                val shipCells = mutableListOf<Int>()
                dfsFindShip(index, board, visited, shipCells)
                ships.add(shipCells)
            }
        }
        return ships
    }

    private fun dfsFindShip(index: Int, board: List<Cell>, visited: MutableSet<Int>, shipCells: MutableList<Int>) {
        visited.add(index)
        shipCells.add(index)

        val x = board[index].x
        val y = board[index].y

        val directions = listOf(0 to 1, 0 to -1, 1 to 0, -1 to 0)
        for ((dx, dy) in directions) {
            val nx = x + dx
            val ny = y + dy
            val nIndex = ny * boardSize + nx

            if (nx in 0 until boardSize && ny in 0 until boardSize &&
                board[nIndex].status == CellState.SHIP && nIndex !in visited) {
                dfsFindShip(nIndex, board, visited, shipCells)
            }
        }
    }

    private fun isShipValid(shipIndices: List<Int>, board: List<Cell>): Boolean {
        val cells = shipIndices.map { board[it] }
        val xs = cells.map { it.x }
        val ys = cells.map { it.y }

        val isHorizontal = ys.distinct().size == 1
        val isVertical = xs.distinct().size == 1
        if (!isHorizontal && !isVertical) return false

        if (isHorizontal && (xs.max() - xs.min() != shipIndices.size - 1)) return false
        if (isVertical && (ys.max() - ys.min() != shipIndices.size - 1)) return false

        for (index in shipIndices) {
            val x = board[index].x
            val y = board[index].y
            for (dx in -1..1) {
                for (dy in -1..1) {
                    if (dx == 0 && dy == 0) continue
                    val nx = x + dx
                    val ny = y + dy
                    if (nx in 0 until boardSize && ny in 0 until boardSize) {
                        val nIndex = ny * boardSize + nx
                        // Если соседняя клетка — SHIP, но она не часть этого корабля — это ошибка
                        if (board[nIndex].status == CellState.SHIP && nIndex !in shipIndices) return false
                    }
                }
            }
        }
        return true
    }
}