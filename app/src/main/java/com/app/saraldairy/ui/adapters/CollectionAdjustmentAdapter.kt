package com.app.saraldairy.ui.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.saraldairy.databinding.LayoutCollectionAdjustmentParentBinding
import com.app.saraldairy.ui.activities.collections.model.CollectionAdjustmentModel
import com.app.saraldairy.utils.CommonUtils

class CollectionAdjustmentAdapter(
    val context: Context,
    val list: ArrayList<CollectionAdjustmentModel.Data.CollectionAdjustment>
) : RecyclerView.Adapter<CollectionAdjustmentAdapter.CollectionAdjustmentHolder>() {

    inner class CollectionAdjustmentHolder(itemView: View) : RecyclerView.ViewHolder(itemView){
        val binding = LayoutCollectionAdjustmentParentBinding.bind(itemView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CollectionAdjustmentHolder {
       val binding = LayoutCollectionAdjustmentParentBinding.inflate(LayoutInflater.from(context),parent,false)
        return CollectionAdjustmentHolder(binding.root)
    }
    override fun onBindViewHolder(holder: CollectionAdjustmentHolder, position: Int) {

        holder.binding.tvDate.text = CommonUtils.getFormattedDate(list[position].dumpDate,
            "yyyy-MM-dd","dd")

        holder.binding.rvAdjustmentChild.layoutManager = LinearLayoutManager(context,LinearLayoutManager.VERTICAL,false)
        holder.binding.rvAdjustmentChild.adapter = CollectionAdjustmentChildAdapter(context,list[position].collection,
            CommonUtils.getFormattedDate(list[position].dumpDate,
                "yyyy-MM-dd","dd-MM-yyyy"))

    }
    override fun getItemCount(): Int {
        return list.size
    }


}