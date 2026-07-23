package com.example.vulnmemo.ui.main

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.vulnmemo.R
import com.example.vulnmemo.data.local.MemoEntity


class MemoAdapter (
    private val onItemClick: (MemoEntity) -> Unit
) : ListAdapter<MemoEntity, MemoAdapter.MemoViewHolder>(DIFF_CALLBACK) {

    inner class MemoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)
    {
        private val tvTitle: TextView = itemView.findViewById(R.id.tvMemoTitle)
        private val tvPreview: TextView = itemView.findViewById(R.id.tvMemoPreview)

        fun bind(memo: MemoEntity) {
            tvTitle.text = memo.title
            tvPreview.text = memo.content
            itemView.setOnClickListener { onItemClick(memo) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MemoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_memo, parent, false)
        return MemoViewHolder(view)
    }

    override fun onBindViewHolder(holder: MemoViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<MemoEntity>() {
            override fun areItemsTheSame(oldItem: MemoEntity, newItem: MemoEntity) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: MemoEntity, newItem: MemoEntity) = oldItem == newItem
        }
    }
}