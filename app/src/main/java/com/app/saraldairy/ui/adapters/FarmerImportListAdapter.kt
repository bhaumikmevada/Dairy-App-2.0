package com.app.saraldairy.ui.adapters

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.app.saraldairy.databinding.LayoutFarmerListBinding
import com.app.saraldairy.databinding.LayoutImportFarmerBinding
import com.app.saraldairy.models.GetAllFarmerModel
import com.app.saraldairy.ui.activities.farmers.AddFarmerActivity
import com.app.saraldairy.ui.activities.farmers.model.ImportFarmerModel
import com.app.saraldairy.utils.CommonUtils

class FarmerImportListAdapter(var context: Context,
                              var list : List<ImportFarmerModel.Data>) :
    RecyclerView.Adapter<FarmerImportListAdapter.FarmerImportListHolder>() {

    inner class FarmerImportListHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val binding : LayoutImportFarmerBinding = LayoutImportFarmerBinding.bind(itemView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FarmerImportListHolder {
        val binding : LayoutImportFarmerBinding = LayoutImportFarmerBinding.inflate(LayoutInflater.from(context),parent,false)
        return FarmerImportListHolder(binding.root)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: FarmerImportListHolder, position: Int) {

        holder.binding.tvFarmerCode.text = list[position].FarmerNumber.toString()
        holder.binding.tvFarmerName.text = list[position].FarmerName
        holder.binding.tvMobileNo.text = list[position].Mobile
        holder.binding.tvErrorMessage.text = list[position].ErrorMessage

    }


}