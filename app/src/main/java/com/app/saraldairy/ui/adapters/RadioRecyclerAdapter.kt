package com.app.saraldairy.ui.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.app.saraldairy.databinding.LayoutRadioRecyclerBinding

class RadioRecyclerAdapter(val context: Context, val list: Array<String>,)
    : RecyclerView.Adapter<RadioRecyclerAdapter.CollectionTypeSettingHolder>() {

        var selectedIndex : Int = -1

    inner class CollectionTypeSettingHolder(itemView: View) : RecyclerView.ViewHolder(itemView){
        val binding : LayoutRadioRecyclerBinding = LayoutRadioRecyclerBinding.bind(itemView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CollectionTypeSettingHolder {
        val binding = LayoutRadioRecyclerBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return CollectionTypeSettingHolder(binding.root)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: CollectionTypeSettingHolder, position: Int) {

        holder.binding.tvName.text = list[position]

        if(selectedIndex == position){
            holder.binding.radioSelect.isChecked = true
        }else{
            holder.binding.radioSelect.isChecked = false
        }

        holder.binding.radioSelect.setOnClickListener {
            selectedIndex = position
            notifyItemChanged(selectedIndex)
            notifyDataSetChanged()
        }
        holder.itemView.setOnClickListener {
            selectedIndex = position
            notifyItemChanged(selectedIndex)
            notifyDataSetChanged()
        }


    }
}