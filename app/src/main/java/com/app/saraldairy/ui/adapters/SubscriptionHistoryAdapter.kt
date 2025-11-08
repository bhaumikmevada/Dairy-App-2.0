package com.app.saraldairy.ui.adapters

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.app.saraldairy.databinding.LayoutSubscriptionHistoryBinding
import com.app.saraldairy.models.SubScriptionListModel
import com.app.saraldairy.ui.activities.center_info.SubscriptionHistoryActivity
import com.app.saraldairy.utils.CommonUtils

class SubscriptionHistoryAdapter(
    val context: Context, val list: List<SubScriptionListModel.Data>
) :
    RecyclerView.Adapter<SubscriptionHistoryAdapter.SubscriptionHistoryHolder>() {

    inner class SubscriptionHistoryHolder(itemView: View) : RecyclerView.ViewHolder(itemView){
        val binding : LayoutSubscriptionHistoryBinding = LayoutSubscriptionHistoryBinding.bind(itemView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SubscriptionHistoryHolder {
        val binding : LayoutSubscriptionHistoryBinding = LayoutSubscriptionHistoryBinding.inflate(
            LayoutInflater.from(parent.context),parent,false)
        return SubscriptionHistoryHolder(binding.root)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: SubscriptionHistoryHolder, position: Int) {
        holder.binding.tvPlanName.text = list[position].PlanName
        holder.binding.tvDate.text = "${CommonUtils.getFormattedDate(list[position].StartDate,"yyyy-MM-dd","dd-MM-yyyy")}" +
                " - ${CommonUtils.getFormattedDate(list[position].EndDate,"yyyy-MM-dd","dd-MM-yyyy")}"
        holder.binding.tvPurchaseDate.text = CommonUtils.getFormattedDate(list[position].StartDate,"yyyy-MM-dd","dd-MM-yyyy")
    }
}