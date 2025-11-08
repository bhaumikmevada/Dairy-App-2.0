package com.app.saraldairy.ui.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.app.saraldairy.databinding.LayoutCheckboxRecyclerBinding
import com.app.saraldairy.models.GetAllDropDownSettingsModel

class SMSTypeSettingListRecyclerAdapter(
    val context: Context,
    var list: ArrayList<GetAllDropDownSettingsModel.Data.SmsType>,
    var selectedListId: List<String>,) :
    RecyclerView.Adapter<SMSTypeSettingListRecyclerAdapter.SMSTypeSettingRecyclerViewHolder>() {

    private val checkedStates = mutableSetOf<String>().apply {
        addAll(selectedListId)
    }

    inner class SMSTypeSettingRecyclerViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val binding : LayoutCheckboxRecyclerBinding = LayoutCheckboxRecyclerBinding.bind(itemView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SMSTypeSettingRecyclerViewHolder {
        val binding = LayoutCheckboxRecyclerBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return SMSTypeSettingRecyclerViewHolder(binding.root)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: SMSTypeSettingRecyclerViewHolder, position: Int) {

        holder.binding.tvName.text = list[position].SMSType
        val isChecked = selectedListId.contains(list[position].SMSTypeId.toString())
        holder.binding.checkBox.isChecked = isChecked

        holder.binding.checkBox.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                checkedStates.add(list[position].SMSTypeId.toString()) // Add to checked states
            } else {
                checkedStates.remove(list[position].SMSTypeId.toString()) // Remove from checked states
            }
        }
    }

    fun getSelectedIds() : String{
        return checkedStates.joinToString(",") { it.toString() }
    }
}