package com.app.saraldairy.ui.adapters

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.app.saraldairy.databinding.LayoutCollectionDateWiseReportBinding
import com.app.saraldairy.ui.activities.reports.collections.CollectionDayWiseReportActivity
import com.app.saraldairy.ui.activities.reports.collections.model.DateWiseReportModel
import com.app.saraldairy.ui.activities.reports.collections.model.DayWiseReportModel

class CollectionReportDayWiseAdapter(var context: Context,
                                     val list : List<DayWiseReportModel.Data.FarmerCollection>)
    : RecyclerView.Adapter<CollectionReportDayWiseAdapter.CollectionDayWiseReportDateWiseHolder>() {

        var filteredList : List<DayWiseReportModel.Data.FarmerCollection> = list

    inner class CollectionDayWiseReportDateWiseHolder(itemView: View) : RecyclerView.ViewHolder(itemView){
        val binding = LayoutCollectionDateWiseReportBinding.bind(itemView)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): CollectionDayWiseReportDateWiseHolder {
        val binding = LayoutCollectionDateWiseReportBinding.inflate(LayoutInflater.from(parent.context))
        return CollectionDayWiseReportDateWiseHolder(binding.root)
    }

    override fun getItemCount(): Int {
        return filteredList.size
    }

    override fun onBindViewHolder(holder: CollectionDayWiseReportDateWiseHolder, position: Int) {

        holder.binding.tvDate.visibility = View.GONE
        holder.binding.tvName.visibility = View.VISIBLE
        holder.binding.tvName.text = "${position+1} - ${filteredList[position].Farmer}"
        holder.binding.tvFat.text = "${filteredList[position].Fat}"
        holder.binding.tvSnf.text = "${filteredList[position].SNF}"
        holder.binding.tvLiter.text = "${filteredList[position].Liter}"
        holder.binding.tvCLR.text = "0.0"
        holder.binding.tvRate.text = "${filteredList[position].Rate}"

    }

    fun filterList(query : String){

        if(query.isEmpty()){
            filteredList = list
        }else{
            filteredList = list.filter { farmer ->
                farmer.Farmer.contains(query, ignoreCase = true) ||
                        farmer.Code.contains(query, ignoreCase = true)
            }.toMutableList()
        }
        notifyDataSetChanged()
    }
}