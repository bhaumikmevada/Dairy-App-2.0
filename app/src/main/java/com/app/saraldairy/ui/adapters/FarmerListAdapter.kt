package com.app.saraldairy.ui.adapters

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.app.saraldairy.config.FontConfig
import com.app.saraldairy.databinding.LayoutFarmerListBinding
import com.app.saraldairy.models.GetAllFarmerModel
import com.app.saraldairy.ui.activities.farmers.AddFarmerActivity
import com.app.saraldairy.utils.CommonUtils

class FarmerListAdapter(var context: Context,
    var list : ArrayList<GetAllFarmerModel.Data.FarmersList>) : RecyclerView.Adapter<FarmerListAdapter.FarmerListHolder>() {

    private var filteredList : List<GetAllFarmerModel.Data.FarmersList> = list

    inner class FarmerListHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val binding : LayoutFarmerListBinding = LayoutFarmerListBinding.bind(itemView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FarmerListHolder {
        val binding : LayoutFarmerListBinding = LayoutFarmerListBinding.inflate(LayoutInflater.from(context),parent,false)
        return FarmerListHolder(binding.root)
    }

    override fun getItemCount(): Int {
        return filteredList.size
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: FarmerListHolder, position: Int) {

//        holder.binding.tvWord.text = filteredList[position].FirstName.first().toString()
        holder.binding.tvWord.text = "[${filteredList[position].FarmerCode.toString()}]"
        val name = "${filteredList[position].FirstName} ${filteredList[position].LastName}"
        holder.binding.tvFarmerName.text = name
//        val script = FontConfig.detectScript(name)
//        val typeFace = FontConfig.getFontForScript(script,context)
//        holder.binding.tvFarmerName.typeface = typeFace
        holder.binding.tvFarmerMobileNO.text = filteredList[position].MobileNumber

        holder.binding.ivPhone.setOnClickListener {
            CommonUtils.openDialCall(context,filteredList[position].MobileNumber)
        }
        holder.binding.llFarmer.setOnClickListener {
            context.startActivity(Intent(context,AddFarmerActivity::class.java)
                .putExtra("farmer_type","update")
                .putExtra("farmer_id",filteredList[position].FarmerId.toString()))

        }

        holder.binding.tvWord.setOnClickListener {
            context.startActivity(Intent(context,AddFarmerActivity::class.java)
                .putExtra("farmer_type","update")
                .putExtra("farmer_id",filteredList[position].FarmerId.toString()))
        }
    }

    fun updateFarmers(newFarmers: List<GetAllFarmerModel.Data.FarmersList>) {
        val diffCallback = FarmerDiffCallback(list, newFarmers)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        list.clear()
        list.addAll(newFarmers)
        diffResult.dispatchUpdatesTo(this)
    }

    private class FarmerDiffCallback(
        private val oldList: List<GetAllFarmerModel.Data.FarmersList>,
        private val newList: List<GetAllFarmerModel.Data.FarmersList>
    ) : DiffUtil.Callback() {
        override fun getOldListSize(): Int = oldList.size
        override fun getNewListSize(): Int = newList.size
        override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            return oldList[oldItemPosition].FarmerCode == newList[newItemPosition].FarmerCode
        }
        override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            return oldList[oldItemPosition] == newList[newItemPosition]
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

}