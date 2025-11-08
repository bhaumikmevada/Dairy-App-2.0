package com.app.saraldairy.ui.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.app.saraldairy.databinding.LayoutCollectionSettingPrintReceiptBinding
import com.app.saraldairy.models.GetAllDropDownSettingsModel
import com.app.saraldairy.ui.activities.center_info.SettingCollectionDetailActivity

class CollectionReceiptPrintSettingAdapter(
    private val context: Context,
    private val list: ArrayList<GetAllDropDownSettingsModel.Data.ReceiptPrinting>,
    private var selectedReceiptPrintIds: List<String>
) : RecyclerView.Adapter<CollectionReceiptPrintSettingAdapter.CollectionReceiptPrintSettingRecyclerViewHolder>() {


    private val selectedItems = mutableSetOf<GetAllDropDownSettingsModel.Data.ReceiptPrinting>().apply {
        addAll(list.filter { selectedReceiptPrintIds.contains(it.CollectionShiftId.toString()) })
    }

    inner class CollectionReceiptPrintSettingRecyclerViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val binding: LayoutCollectionSettingPrintReceiptBinding = LayoutCollectionSettingPrintReceiptBinding.bind(itemView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CollectionReceiptPrintSettingRecyclerViewHolder {
        val binding = LayoutCollectionSettingPrintReceiptBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CollectionReceiptPrintSettingRecyclerViewHolder(binding.root)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: CollectionReceiptPrintSettingRecyclerViewHolder, position: Int) {
        val item = list[position]
        holder.binding.checkBox.text = item.CollectionShift


        val isChecked = selectedItems.contains(item)
        holder.binding.checkBox.isChecked = isChecked

        holder.binding.checkBox.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                selectedItems.add(item)
            } else {
                selectedItems.remove(item)
            }
            (context as? SettingCollectionDetailActivity)?.onReceiptPrintSelectionChanged()
        }
    }

    fun getSelectedIds(): String {
        return selectedItems.joinToString(",") { it.CollectionShiftId.toString() }
    }

    fun isItemSelected(itemName: String): Boolean {
        return selectedItems.any { it.CollectionShift == itemName }
    }
}