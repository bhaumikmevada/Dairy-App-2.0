package com.app.saraldairy.ui.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.app.saraldairy.databinding.LayoutCheckboxRecyclerBinding
import com.app.saraldairy.databinding.LayoutRadioRecyclerBinding
import com.app.saraldairy.models.GetAllDropDownSettingsModel
import com.app.saraldairy.ui.adapters.listeners.CheckBoxListeners
import com.app.saraldairy.ui.adapters.listeners.RadioListeners

class MilkTypeSettingAdapter(val context: Context, val list: ArrayList<GetAllDropDownSettingsModel.Data.MilkType>,
                             val listeners: RadioListeners
) :
    RecyclerView.Adapter<MilkTypeSettingAdapter.CheckBoxRecyclerViewHolder>() {

    inner class CheckBoxRecyclerViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val binding : LayoutRadioRecyclerBinding = LayoutRadioRecyclerBinding.bind(itemView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CheckBoxRecyclerViewHolder {
        val binding = LayoutRadioRecyclerBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return CheckBoxRecyclerViewHolder(binding.root)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: CheckBoxRecyclerViewHolder, position: Int) {

        holder.binding.tvName.text = list[position].MilkType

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