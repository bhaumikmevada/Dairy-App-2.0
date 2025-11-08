package com.app.saraldairy.ui.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.app.saraldairy.databinding.LayoutRadioRecyclerBinding
import com.app.saraldairy.models.GetAllDropDownSettingsModel
import com.app.saraldairy.ui.activities.rate_chart.model.GetRateChartHistoryModel
import com.app.saraldairy.ui.adapters.listeners.RadioListeners
import com.app.saraldairy.utils.AppConstants.Companion.PREF_RATE_TYPE_DD_ID
import com.app.saraldairy.utils.PreferenceUtils

class RateChartDropDownAdapter(val context: Context,
                               val list: ArrayList<GetRateChartHistoryModel.Data>,
                               val listeners: RadioListeners
)
    : RecyclerView.Adapter<RateChartDropDownAdapter.RateChartDropDownHolder>() {

        var selectedIndex : Int = -1

    init {
        val savedRateCode = PreferenceUtils.getString(PREF_RATE_TYPE_DD_ID)
        selectedIndex = list.indexOfFirst { it.RateCode.toString() == savedRateCode }
    }
    inner class RateChartDropDownHolder(itemView: View) : RecyclerView.ViewHolder(itemView){
        val binding : LayoutRadioRecyclerBinding = LayoutRadioRecyclerBinding.bind(itemView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RateChartDropDownHolder {
        val binding = LayoutRadioRecyclerBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return RateChartDropDownHolder(binding.root)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: RateChartDropDownHolder, position: Int) {

        holder.binding.tvName.text = list[position].Rates

        val savedRateCode = PreferenceUtils.getString(PREF_RATE_TYPE_DD_ID)

        val isSelected = list[position].RateCode.toString() == savedRateCode
        holder.binding.radioSelect.isChecked = isSelected

        holder.binding.radioSelect.setOnClickListener {
            updateSelection(position)

        }
        holder.itemView.setOnClickListener {
            updateSelection(position)
        }

    }

    private fun updateSelection(position: Int){


        list.forEach {
            it.isSelected = false
        }
        PreferenceUtils.saveString(PREF_RATE_TYPE_DD_ID, list[position].RateCode.toString())

        list[position].isSelected = !list[position].isSelected
        listeners.onRadioSelect(position)
        notifyDataSetChanged()
    }
}