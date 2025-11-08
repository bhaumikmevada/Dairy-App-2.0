package com.app.saraldairy.ui.adapters

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.app.saraldairy.databinding.LayoutFatBinding
import com.app.saraldairy.ui.activities.rate_chart.model.BonusEntryModel
import com.app.saraldairy.ui.activities.rate_chart.model.FatEntryModel

class BonusRateAdapter(
    private val fatEntries: MutableList<BonusEntryModel>,
    private val onGenerateTable: (BonusEntryModel) -> Unit,
    private val onRemoveItem: (position: Int) -> Unit
) : RecyclerView.Adapter<BonusRateAdapter.BonusRateViewHolder>() {

    inner class BonusRateViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView){
        var binding = LayoutFatBinding.bind(itemView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BonusRateViewHolder {
        val binding = LayoutFatBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return BonusRateViewHolder(binding.root)
    }

    override fun getItemCount(): Int {
        return fatEntries.size
    }

    @SuppressLint("DefaultLocale")
    override fun onBindViewHolder(holder: BonusRateViewHolder, position: Int) {
        holder.binding.tvFrom.text = String.format("%.1f", fatEntries[position].from)
        holder.binding.tvTo.text = String.format("%.1f", fatEntries[position].to)
        holder.binding.tvPrice.text = String.format("%.2f", fatEntries[position].rate)

//        onGenerateTable(fatEntries[position])

        holder.binding.ivClose.setOnClickListener {
            onRemoveItem(position)
            notifyDataSetChanged()
        }

        if(fatEntries.size == 1){
            holder.binding.ivClose.visibility = View.VISIBLE
        }else{
            holder.binding.ivClose.visibility = if (position == fatEntries.size - 1) View.VISIBLE else View.GONE
        }
    }

    fun addFatEntry(entry: BonusEntryModel) {
        fatEntries.add(entry)
        notifyItemInserted(fatEntries.size - 1)
    }

    fun removeItem(position: Int) {
        fatEntries.removeAt(position)
        notifyItemRemoved(position)
    }

}