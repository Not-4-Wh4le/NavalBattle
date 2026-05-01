package com.example.navalbattle.presentation.game

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.navalbattle.R
import com.example.navalbattle.domain.models.Cell
import com.example.navalbattle.domain.models.CellState

class BoardAdapter(private val onCellClick: (Int, Int) -> Unit) :
    ListAdapter<Cell, BoardAdapter.CellViewHolder>(CellDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CellViewHolder {
        val displayMetrics = parent.context.resources.displayMetrics
        val screenWidth = displayMetrics.widthPixels
        val availableWidth = screenWidth * 0.8
        val cellSize = (availableWidth / 10).toInt()

        val view = View(parent.context).apply {
            layoutParams = ViewGroup.LayoutParams(cellSize, cellSize)
        }
        return CellViewHolder(view)
    }

    override fun onBindViewHolder(holder: CellViewHolder, position: Int) {
        val cell = getItem(position)
        holder.bind(cell)
        holder.itemView.setOnClickListener { onCellClick(cell.x, cell.y) }
    }

    class CellViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        fun bind(cell: Cell) {
            itemView.setBackgroundResource(when (cell.status) {
                CellState.EMPTY -> R.drawable.bg_cell_empty
                CellState.SHIP -> R.drawable.bg_cell_ship
                CellState.MISS -> R.drawable.bg_cell_miss
                CellState.HIT -> R.drawable.bg_cell_hit
            })
        }
    }
}

class CellDiffCallback : DiffUtil.ItemCallback<Cell>() {
    override fun areItemsTheSame(oldItem: Cell, newItem: Cell): Boolean {
        return oldItem.x == newItem.x && oldItem.y == newItem.y
    }

    override fun areContentsTheSame(oldItem: Cell, newItem: Cell): Boolean {
        return oldItem == newItem
    }
}