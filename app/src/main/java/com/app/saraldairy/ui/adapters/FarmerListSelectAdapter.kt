package com.app.saraldairy.ui.adapters

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import androidx.recyclerview.widget.RecyclerView
import com.app.saraldairy.R
import com.app.saraldairy.databinding.LayoutFarmerListBinding
import com.app.saraldairy.models.GetAllFarmerModel
import com.app.saraldairy.ui.activities.farmers.AddFarmerActivity
import com.app.saraldairy.utils.CommonUtils

class FarmerListSelectAdapter(var context: Context,
                              var list : ArrayList<GetAllFarmerModel.Data.FarmersList>,
                              private val onSelectionChanged: (Int, List<GetAllFarmerModel.Data.FarmersList>) -> Unit
) : RecyclerView.Adapter<FarmerListSelectAdapter.FarmerListSelectHolder>() {

    private var filteredList : List<GetAllFarmerModel.Data.FarmersList> = list

    inner class FarmerListSelectHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val binding : LayoutFarmerListBinding = LayoutFarmerListBinding.bind(itemView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FarmerListSelectHolder {
        val binding : LayoutFarmerListBinding = LayoutFarmerListBinding.inflate(LayoutInflater.from(context),parent,false)
        return FarmerListSelectHolder(binding.root)
    }

    override fun getItemCount(): Int {
        return filteredList.size
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: FarmerListSelectHolder, position: Int) {

//        holder.binding.tvWord.text = filteredList[position].FirstName.first().toString()
        holder.binding.tvWord.text = "[${filteredList[position].FarmerCode.toString()}]"
        holder.binding.tvFarmerName.text = "${filteredList[position].FirstName} ${filteredList[position].LastName}"
        holder.binding.tvFarmerMobileNO.text = filteredList[position].MobileNumber
        holder.binding.ivPhone.visibility = View.GONE

        if(filteredList[position].isSelected){
            holder.itemView.setBackgroundColor(context.getColor(R.color.ColorGrayCc))
        }else{
            holder.itemView.setBackgroundColor(context.getColor(R.color.white))
        }

        holder.binding.ivPhone.setOnClickListener {
            CommonUtils.openDialCall(context,filteredList[position].MobileNumber)
        }

        holder.itemView.setOnClickListener {
            filteredList[position].isSelected = !filteredList[position].isSelected
            notifyItemChanged(position)
            notifyDataSetChanged()
            onSelectionChanged(getSelectedFarmers().size,getSelectedFarmers())
        }

//        holder.binding.llFarmer.setOnClickListener {
//            context.startActivity(Intent(context,AddFarmerActivity::class.java)
//                .putExtra("farmer_type","update")
//                .putExtra("farmer_id",filteredList[position].FarmerId.toString()))
//        }

        holder.binding.tvWord.setOnClickListener {
            context.startActivity(Intent(context,AddFarmerActivity::class.java)
                .putExtra("farmer_type","update")
                .putExtra("farmer_id",filteredList[position].FarmerId.toString()))
        }
    }

    fun filterList(query : String){

        if(query.isEmpty()){
            filteredList = list
        }else{
            filteredList = list.filter { farmer ->
                farmer.FirstName.contains(query, ignoreCase = true) ||
                        farmer.MobileNumber.contains(query, ignoreCase = true) ||
                        farmer.FarmerCode.contains(query, ignoreCase = true)
            }.toMutableList()
        }
        notifyDataSetChanged()
    }

    fun selectAll(){
        filteredList.forEach { it.isSelected = true }
        notifyDataSetChanged()
        onSelectionChanged(filteredList.count { it.isSelected },filteredList)
    }

    fun clearAll(){
        filteredList.forEach { it.isSelected = false }
        notifyDataSetChanged()
        onSelectionChanged(getSelectedFarmers().size,filteredList)
    }

    fun getSelectedFarmers(): List<GetAllFarmerModel.Data.FarmersList> {
        return filteredList.filter { it.isSelected }
    }

}