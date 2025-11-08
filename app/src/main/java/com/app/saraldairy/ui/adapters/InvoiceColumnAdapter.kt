package com.app.saraldairy.ui.adapters

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.recyclerview.widget.RecyclerView
import com.app.saraldairy.R
import com.app.saraldairy.databinding.LayoutCheckboxRecyclerBinding
import com.app.saraldairy.databinding.LayoutCollectionSettingPrintReceiptBinding
import com.app.saraldairy.models.GetAllDropDownSettingsModel


class InvoiceColumnAdapter(
    val context: Context,
    val list: ArrayList<GetAllDropDownSettingsModel.Data.InvoiceColumn>,
    var selectedReceiptPrintIds: List<String>,
    ) :
    RecyclerView.Adapter<InvoiceColumnAdapter.InvoiceColumnViewHolder>() {

    private val checkedStates = mutableSetOf<String>().apply {
        addAll(selectedReceiptPrintIds)
    }

    inner class InvoiceColumnViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val binding : LayoutCollectionSettingPrintReceiptBinding = LayoutCollectionSettingPrintReceiptBinding.bind(itemView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InvoiceColumnViewHolder {
        val binding = LayoutCollectionSettingPrintReceiptBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return InvoiceColumnViewHolder(binding.root)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: InvoiceColumnViewHolder, position: Int) {

        holder.binding.checkBox.text = list[position].InvoiceColumns

        val isChecked = selectedReceiptPrintIds.contains(list[position].InvoiceColumnsId.toString())
        holder.binding.checkBox.isChecked = isChecked

        Log.d("TAG", "onBindViewHolder getSelectedId : ${getSelectedIds()}")

        holder.binding.checkBox.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                checkedStates.add(list[position].InvoiceColumnsId.toString()) // Add to checked states
            } else {
                checkedStates.remove(list[position].InvoiceColumnsId.toString()) // Remove from checked states
            }
        }
    }

    fun getSelectedIds() : String{
        return checkedStates.joinToString(",") { it.toString() }
    }

    fun getSelectedText() : List<String>{
        return list.filter {
            checkedStates.contains(it.InvoiceColumnsId.toString())
        }.map {
            it.InvoiceColumns
        }
    }
}