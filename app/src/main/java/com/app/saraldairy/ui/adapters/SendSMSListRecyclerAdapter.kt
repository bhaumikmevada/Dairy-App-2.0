package com.app.saraldairy.ui.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.app.saraldairy.databinding.LayoutCheckboxRecyclerBinding
import com.app.saraldairy.models.GetAllDropDownSettingsModel

class SendSMSListRecyclerAdapter(
    val context: Context,
    var list: ArrayList<GetAllDropDownSettingsModel.Data.SendSMSFor>,
    var selectedIds: List<String>
) :
    RecyclerView.Adapter<SendSMSListRecyclerAdapter.SendSMSListRecyclerViewHolder>() {

    private val checkedStates = mutableSetOf<String>().apply {
        addAll(selectedIds)
    }

    inner class SendSMSListRecyclerViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val binding : LayoutCheckboxRecyclerBinding = LayoutCheckboxRecyclerBinding.bind(itemView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SendSMSListRecyclerViewHolder {
        val binding = LayoutCheckboxRecyclerBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return SendSMSListRecyclerViewHolder(binding.root)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: SendSMSListRecyclerViewHolder, position: Int) {

        holder.binding.tvName.text = list[position].SendSMS
        val isChecked = selectedIds.contains(list[position].SendSMSId.toString())
        holder.binding.checkBox.isChecked = isChecked

        holder.binding.checkBox.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                checkedStates.add(list[position].SendSMSId.toString()) // Add to checked states
            } else {
                checkedStates.remove(list[position].SendSMSId.toString()) // Remove from checked states
            }
        }
    }

    fun getSelectedIds() : String{
        return checkedStates.joinToString(",") { it.toString() }
    }
}