package com.app.saraldairy.ui.adapters

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.app.saraldairy.R
import com.app.saraldairy.databinding.LayoutCollectionBinding
import com.app.saraldairy.databinding.LayoutFarmerListBinding
import com.app.saraldairy.models.GetAllFarmerModel
import com.app.saraldairy.ui.activities.collections.CollectionFarmerActivity
import com.app.saraldairy.ui.activities.collections.UpdateCollectionActivity
import com.app.saraldairy.ui.activities.collections.model.GetFarmerCollectionModel
import com.app.saraldairy.ui.activities.collections.model.GetFarmerListCollectionModel

class FarmerCollectionListAdapter(val activity: Activity, val farmerList :
ArrayList<GetAllFarmerModel.Data.FarmersList>)
    : RecyclerView.Adapter<FarmerCollectionListAdapter.FarmerCollectionListHolder>() {

    private var filteredList : List<GetAllFarmerModel.Data.FarmersList> = farmerList

    inner class FarmerCollectionListHolder(itemView: View) : RecyclerView.ViewHolder(itemView){
        val binding : LayoutFarmerListBinding = LayoutFarmerListBinding.bind(itemView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FarmerCollectionListHolder {
        val binding : LayoutFarmerListBinding = LayoutFarmerListBinding.inflate(LayoutInflater.from(activity),parent,false)
        return FarmerCollectionListHolder(binding.root)
    }

    override fun getItemCount(): Int {
        return filteredList.size
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: FarmerCollectionListHolder, position: Int) {
        holder.binding.tvFarmerName.text = "${filteredList[position].FirstName} ${filteredList[position].LastName}"
        holder.binding.tvWord.text = filteredList[position].FarmerCode.toString()
        holder.binding.tvFarmerMobileNO.text = filteredList[position].MobileNumber
        holder.binding.ivPhone.visibility = View.GONE

        holder.itemView.setOnClickListener {
            (activity as CollectionFarmerActivity).onFarmerSelected(filteredList[position])
        }
    }

    fun filterList(query : String){

        if(query.isEmpty()){
            filteredList = farmerList
        }else{
            filteredList = farmerList.filter { farmer ->
                farmer.FirstName.contains(query, ignoreCase = true) ||
                farmer.LastName.contains(query, ignoreCase = true) ||
                        farmer.FarmerCode.contains(query, ignoreCase = true) ||
                        farmer.MobileNumber.contains(query, ignoreCase = true)
            }.toMutableList()
        }
        notifyDataSetChanged()
    }

}