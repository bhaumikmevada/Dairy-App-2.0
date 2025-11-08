package com.app.saraldairy.ui.adapters

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.app.saraldairy.databinding.LayoutCollectionAdjustmentChildBinding
import com.app.saraldairy.ui.activities.collections.UpdateCollectionActivity
import com.app.saraldairy.ui.activities.collections.model.CollectionAdjustmentModel

class CollectionAdjustmentChildAdapter(
    val context: Context,
    val list: List<CollectionAdjustmentModel.Data.CollectionAdjustment.Collection>,
    val formattedDate: String
) : RecyclerView.Adapter<CollectionAdjustmentChildAdapter.CollectionAdjustmentChildHolder>() {

    inner class CollectionAdjustmentChildHolder(itemView: View) : RecyclerView.ViewHolder(itemView){
        val binding = LayoutCollectionAdjustmentChildBinding.bind(itemView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CollectionAdjustmentChildHolder {
       val binding = LayoutCollectionAdjustmentChildBinding.inflate(LayoutInflater.from(context),parent,false)
        return CollectionAdjustmentChildHolder(binding.root)
    }
    override fun onBindViewHolder(holder: CollectionAdjustmentChildHolder, position: Int) {
        holder.binding.tvShift.text = list[position].shift
        holder.binding.tvMilkType.text = list[position].cattelType
        holder.binding.tvLiter.text = "${list[position].weight}"
        holder.binding.tvFat.text = "${list[position].fat}"
        holder.binding.tvSnf.text = "${list[position].snf}"
        holder.binding.tvCLR.text = "${list[position].lr}"
        holder.binding.tvRate.text = "${list[position].rate}"
        holder.binding.tvAmount.text = "${list[position].totalAmount}"

        holder.itemView.setOnClickListener {
            context.startActivity(Intent(context,UpdateCollectionActivity::class.java)
                .putExtra("type","update_collection_adjustment")
                .putExtra("collection_data",list[position])
                .putExtra("date",formattedDate))
        }

    }
    override fun getItemCount(): Int {
        return list.size
    }


}