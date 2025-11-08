package com.app.saraldairy.ui.adapters

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.app.saraldairy.R
import com.app.saraldairy.databinding.LayoutCollectionBinding
import com.app.saraldairy.models.GetAllFarmerModel
import com.app.saraldairy.ui.activities.collections.UpdateCollectionActivity
import com.app.saraldairy.ui.activities.collections.model.GetFarmerCollectionModel

class CollectionListAdapter(val context: Context,val collectionList :
ArrayList<GetFarmerCollectionModel.Data.Collection>)
    : RecyclerView.Adapter<CollectionListAdapter.CollectionListHolder>() {

    private var filteredList : List<GetFarmerCollectionModel.Data.Collection> = collectionList

    inner class CollectionListHolder(itemView: View) : RecyclerView.ViewHolder(itemView){
        val binding : LayoutCollectionBinding = LayoutCollectionBinding.bind(itemView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CollectionListHolder {
        val binding : LayoutCollectionBinding = LayoutCollectionBinding.inflate(LayoutInflater.from(context),parent,false)
        return CollectionListHolder(binding.root)
    }

    override fun getItemCount(): Int {
        return filteredList.size
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: CollectionListHolder, position: Int) {
        holder.binding.tvFarmerCode.text = filteredList[position].FarmerCode
        holder.binding.tvFarmerName.text = filteredList[position].Farmer
        holder.binding.tvAmount.text = filteredList[position].TotalAmount.toString()
        holder.binding.tvFat.text = "Fat: ${filteredList[position].Fat}"
        holder.binding.tvSnf.text = "Snf: ${filteredList[position].SNF}"
        holder.binding.tvRate.text = "${filteredList[position].Rate} X ${filteredList[position].Weight}"

        if(filteredList[position].CattelType == "COW"){
            holder.binding.ivMilkType.setImageResource(R.drawable.cow)
        }else{
            holder.binding.ivMilkType.setImageResource(R.drawable.buffalo)
        }

        if(filteredList[position].Shift == "Morning"){
            holder.binding.ivShift.setImageResource(R.drawable.ic_morning)
        }else{
            holder.binding.ivShift.setImageResource(R.drawable.ic_evening)
        }

        holder.itemView.setOnClickListener {

            context.startActivity(Intent(context,UpdateCollectionActivity::class.java)
                .putExtra("collection_id",collectionList[position].FarmerCollectionId.toString())
                .putExtra("farmer_id",collectionList[position].FarmerId.toString())
                .putExtra("type","update"))
        }
    }

    fun updateFarmers(newFarmers: List<GetFarmerCollectionModel.Data.Collection>) {
        val diffCallback = FarmerDiffCallback(collectionList, newFarmers)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        collectionList.clear()
        collectionList.addAll(newFarmers)
        diffResult.dispatchUpdatesTo(this)
    }

    private class FarmerDiffCallback(
        private val oldList: List<GetFarmerCollectionModel.Data.Collection>,
        private val newList: List<GetFarmerCollectionModel.Data.Collection>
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

    fun getItem(position: Int): GetFarmerCollectionModel.Data.Collection {
        return filteredList[position]
    }

    fun filterList(query : String){

        if(query.isEmpty()){
            filteredList = collectionList
        }else{
            filteredList = collectionList.filter { farmer ->
                farmer.Farmer.contains(query, ignoreCase = true) ||
                        farmer.FarmerCode.contains(query, ignoreCase = true)
            }.toMutableList()
        }
        notifyDataSetChanged()
    }

}