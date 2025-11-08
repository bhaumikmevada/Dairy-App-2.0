package com.app.saraldairy.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.app.saraldairy.databinding.ItemExcelRowBinding

class ExcelPreviewAdapter(private val list : List<List<String>>) :
RecyclerView.Adapter<ExcelPreviewAdapter.ExcelPreviewHolder>(){

    inner class ExcelPreviewHolder(itemView: View) : ViewHolder(itemView){
        val binding : ItemExcelRowBinding = ItemExcelRowBinding.bind(itemView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExcelPreviewHolder {
        val binding = ItemExcelRowBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return ExcelPreviewHolder(binding.root)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: ExcelPreviewHolder, position: Int) {
//        holder.binding.tvPreviewExcel.text = list[position].joinToString(" | ")
    }

}