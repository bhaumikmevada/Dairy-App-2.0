package com.app.saraldairy.ui.adapters


import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import androidx.recyclerview.widget.RecyclerView
import com.app.saraldairy.R
import com.app.saraldairy.databinding.LayoutDashboardBinding
import com.app.saraldairy.models.DashboardModel
import com.app.saraldairy.ui.activities.advance_loan.AdvanceListActivity
import com.app.saraldairy.ui.activities.collections.CollectionsActivity
import com.app.saraldairy.ui.activities.farmers.FarmerListActivity
import com.app.saraldairy.ui.activities.invoice.InvoiceActivity
import com.app.saraldairy.ui.activities.rate_chart.RateChartActivity
import com.app.saraldairy.ui.activities.reports.ReportActivity


class DashboardAdapter(
    val context: Context, var listDashboard: MutableList<DashboardModel>,

    ) : RecyclerView.Adapter<DashboardAdapter.ViewHolder>() {

    private val animatedPositions = HashSet<Int>()


    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val binding = LayoutDashboardBinding.bind(itemView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = LayoutDashboardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding.root)
    }

    override fun getItemCount(): Int {
       return listDashboard.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {


        if(listDashboard[position].title.isEmpty()){
            holder.itemView.visibility = View.INVISIBLE
            holder.itemView.setBackgroundColor(Color.TRANSPARENT)
        }

       if (!animatedPositions.contains(position)) {

            val animation = AnimationUtils.loadAnimation(holder.itemView.context, R.anim.scale)
            holder.itemView.startAnimation(animation)

            animatedPositions.add(position)
        }

        holder.binding.ivIcon.setImageResource(listDashboard[position].image)
        holder.binding.tvTitle.text = listDashboard[position].title


        holder.binding.tvTitle.post {
            val lineCount = holder.binding.tvTitle.lineCount

            val layoutParams = holder.binding.ivIcon.layoutParams as ViewGroup.MarginLayoutParams
            if (lineCount > 1) {
                layoutParams.topMargin = 30
            } else {
                layoutParams.topMargin = 8
            }
            holder.binding.ivIcon.layoutParams = layoutParams
        }

        holder.itemView.setOnClickListener {

            when(listDashboard[position].title){

                context.getString(R.string.collection) -> {
                    context.startActivity(Intent(context,CollectionsActivity::class.java))
                }

                context.getString(R.string.farmer) -> {
                    context.startActivity(Intent(context,FarmerListActivity::class.java))
                }

                context.getString(R.string.rate_chart) -> {
//                    PreferenceUtils.saveString(AppConstants.PREF_RATE_TYPE_DD_ID,"0")
//                    PreferenceUtils.removeKey(AppConstants.PREF_RATE_TYPE_DD_NAME)
                    context.startActivity(Intent(context, RateChartActivity::class.java))
                }

                context.getString(R.string.report) -> {
                    context.startActivity(Intent(context, ReportActivity::class.java))
                }

                context.getString(R.string.invoice) ->{
                    context.startActivity(Intent(context,InvoiceActivity::class.java))
                }

                context.getString(R.string.advance) ->{
                    context.startActivity(Intent(context,AdvanceListActivity::class.java))
                }

            }
        }

    }
}