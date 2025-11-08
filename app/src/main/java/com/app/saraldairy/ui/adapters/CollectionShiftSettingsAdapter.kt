package com.app.saraldairy.ui.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.app.saraldairy.databinding.LayoutRadioRecyclerBinding
import com.app.saraldairy.models.GetAllDropDownSettingsModel
import com.app.saraldairy.ui.adapters.listeners.RadioListeners

class CollectionShiftSettingsAdapter(val context: Context, val list: ArrayList<GetAllDropDownSettingsModel.Data.CollectionShift>,
    val listeners : RadioListeners
)
    : RecyclerView.Adapter<CollectionShiftSettingsAdapter.CollectionShiftSettingHolder>() {

        var selectedIndex : Int = -1

    inner class CollectionShiftSettingHolder(itemView: View) : RecyclerView.ViewHolder(itemView){
        val binding : LayoutRadioRecyclerBinding = LayoutRadioRecyclerBinding.bind(itemView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CollectionShiftSettingHolder {
        val binding = LayoutRadioRecyclerBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return CollectionShiftSettingHolder(binding.root)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: CollectionShiftSettingHolder, position: Int) {

        holder.binding.tvName.text = list[position].CollectionShift
        holder.binding.radioSelect.isChecked = list[position].isSelected

        holder.binding.radioSelect.setOnClickListener {
            updateSelection(position)

        }
        holder.itemView.setOnClickListener {
            updateSelection(position)
        }

    }
    private fun updateSelection(position: Int){

        list.forEach {
            it.isSelected = false
        }

        list[position].isSelected = !list[position].isSelected
        listeners.onRadioSelect(position)
        notifyDataSetChanged()
    }
}