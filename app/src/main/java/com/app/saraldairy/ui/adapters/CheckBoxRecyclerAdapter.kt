package com.app.saraldairy.ui.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.app.saraldairy.databinding.LayoutCheckboxRecyclerBinding

class CheckBoxRecyclerAdapter (val context: Context, val list : Array<String>,) :
    RecyclerView.Adapter<CheckBoxRecyclerAdapter.CheckBoxRecyclerViewHolder>() {

    inner class CheckBoxRecyclerViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val binding : LayoutCheckboxRecyclerBinding = LayoutCheckboxRecyclerBinding.bind(itemView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CheckBoxRecyclerViewHolder {
        val binding = LayoutCheckboxRecyclerBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return CheckBoxRecyclerViewHolder(binding.root)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: CheckBoxRecyclerViewHolder, position: Int) {

        holder.binding.tvName.text = list[position]

        holder.binding.checkBox.setOnCheckedChangeListener { buttonView, isChecked ->

        }
    }
}