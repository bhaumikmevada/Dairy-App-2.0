package com.app.saraldairy.ui.adapters

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.app.saraldairy.databinding.LayoutCollectionDateWiseReportBinding
import com.app.saraldairy.ui.activities.reports.collections.CollectionDateWiseReportActivity
import com.app.saraldairy.ui.activities.reports.collections.model.DateCenterReportModel
import com.app.saraldairy.utils.CommonUtils

class CollectionReportCenterDateWiseAdapter(
    var context: Context,
    var shift: String,
    var milkType: String,
    var list : ArrayList<DateCenterReportModel.Data.SocietyCollection>
) : RecyclerView.Adapter<CollectionReportCenterDateWiseAdapter.CollectionReportCenterDateWiseHolder>() {

    inner class CollectionReportCenterDateWiseHolder(itemView: View) : RecyclerView.ViewHolder(itemView){
        val binding = LayoutCollectionDateWiseReportBinding.bind(itemView)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): CollectionReportCenterDateWiseHolder {
        val binding = LayoutCollectionDateWiseReportBinding.inflate(LayoutInflater.from(parent.context))
        return CollectionReportCenterDateWiseHolder(binding.root)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: CollectionReportCenterDateWiseHolder, position: Int) {
        holder.binding.tvDate.visibility = View.GONE
        holder.binding.tvName.visibility = View.VISIBLE
        holder.binding.tvName.text = list[position].Society
        holder.itemView.setOnClickListener {
            context.startActivity(Intent(context,CollectionDateWiseReportActivity::class.java)
                .putExtra("center_name",list[position].Society))
        }
//        holder.binding.tvDate.text = CommonUtils.getFormattedDate(list[position].DumpDate,"yyyy-MM-dd","dd-MM-yyyy")
        holder.binding.tvFat.text = "${list[position].Fat}"
        holder.binding.tvSnf.text = "${list[position].SNF}"
        holder.binding.tvCLR.text = "0.0"
        holder.binding.tvRate.text = "${list[position].Rate}"
        holder.binding.tvLiter.text = "${list[position].Liter}"
//
//        holder.itemView.setOnClickListener {
//            context.startActivity(Intent(context, CollectionDayWiseReportActivity::class.java)
//                .putExtra("shift",shift)
//                .putExtra("milk_type",milkType))
//            PreferenceUtils.saveString("date_report","${holder.binding.tvDate.text.toString()}")
//        }
    }
}