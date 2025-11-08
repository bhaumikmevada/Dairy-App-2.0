package com.app.saraldairy.ui.adapters

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity.RESULT_OK
import androidx.recyclerview.widget.RecyclerView
import com.app.saraldairy.R
import com.app.saraldairy.databinding.LayoutCollectionCenterBinding
import com.app.saraldairy.models.GetAllSocietyListModel
import com.app.saraldairy.ui.activities.center_info.CenterInfoActivity
import com.app.saraldairy.utils.AppConstants
import com.app.saraldairy.utils.PreferenceUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CollectionCenterAdapter(
    val context: Activity,
    val list: ArrayList<GetAllSocietyListModel.GetAllSocietyData>,
    val type : String,
    val isSelection: Boolean = false,
    private val onSelectionChanged: (Int, List<GetAllSocietyListModel.GetAllSocietyData>) -> Unit
) : RecyclerView.Adapter<CollectionCenterAdapter.CollectionCenterHolder>() {

    private var filteredList : List<GetAllSocietyListModel.GetAllSocietyData> = list

    inner class CollectionCenterHolder(itemView: View) : RecyclerView.ViewHolder(itemView){
        val binding = LayoutCollectionCenterBinding.bind(itemView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CollectionCenterHolder {
       val binding = LayoutCollectionCenterBinding.inflate(LayoutInflater.from(context),parent,false)
        return CollectionCenterHolder(binding.root)
    }
    override fun onBindViewHolder(holder: CollectionCenterHolder, position: Int) {

        try {

            holder.binding.tvCenterName.text = filteredList[position].Society
            if(filteredList[position].District.isNotEmpty() &&
                filteredList[position].SubDistrict.isNotEmpty() &&
                filteredList[position].Village.isNotEmpty()){
                holder.binding.tvCenterDetail.text = "${filteredList[position].District}, ${filteredList[position].SubDistrict}, ${filteredList[position].Village}"
                holder.binding.tvCenterSubscription.text = filteredList[position].SubscriptionExpired
            }else{
                holder.binding.tvCenterDetail.visibility = View.GONE
            }

            holder.itemView.setOnClickListener {
                if(isSelection){
                    filteredList[position].isSelected = !filteredList[position].isSelected
                    notifyItemChanged(position)
                    notifyDataSetChanged()
                    onSelectionChanged(getSelectedItems().size,getSelectedItems())
                }else{

                    if(type == "center_select"){
                        val resultIntent = Intent()
                        resultIntent.putExtra("center_name",filteredList[position].Society)
                        resultIntent.putExtra("subscription",filteredList[position].SubscriptionExpired)
                        PreferenceUtils.saveString(AppConstants.PREF_SD_ID,filteredList[position].SDId.toString())
                        PreferenceUtils.saveString(AppConstants.PREF_COMPANY_ADDRESS,holder.binding.tvCenterDetail.text.toString())
                        PreferenceUtils.saveString(AppConstants.PREF_COMPANY_NAME,holder.binding.tvCenterName.text.toString())
                        context.setResult(RESULT_OK,resultIntent)
                        context.finish()
                    }else{
                        context.startActivity(Intent(context,CenterInfoActivity::class.java)
                            .putExtra("title",filteredList[position].Society.substring(filteredList[position].Society.indexOf("]") + 1))
                            .putExtra("center_sd_id",filteredList[position].SDId.toString()))
                    }

                }
            }

            if(isSelection){
                if(filteredList[position].isSelected){
                    holder.itemView.setBackgroundColor(context.getColor(R.color.ColorGrayCc))
                }else{
                    holder.itemView.setBackgroundColor(context.getColor(R.color.white))
                }
            }


            val targetDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                .parse(filteredList[position].SubscriptionExpired)

            val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                .parse(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()))

            val daysDifference = (targetDate.time - currentDate.time) / (1000 * 60 * 60 * 24)

            if(daysDifference < 0){
                holder.binding.tvCenterSubscription.text = "Subscription expired ${-daysDifference} days ago"
            }else{
                holder.binding.tvCenterSubscription.text = "Subscription will expire in $daysDifference days"
            }



        }catch (ex : Exception){
            ex.printStackTrace()
        }

    }

    fun selectAll(){
        filteredList.forEach { it.isSelected = true }
        notifyDataSetChanged()
        onSelectionChanged(filteredList.count { it.isSelected },filteredList)
    }

    fun clearAll(){
        filteredList.forEach { it.isSelected = false }
        notifyDataSetChanged()
        onSelectionChanged(getSelectedItems().size,filteredList)
    }

    fun getSelectedItems(): List<GetAllSocietyListModel.GetAllSocietyData> {
        return filteredList.filter { it.isSelected }
    }

    override fun getItemCount(): Int {
        return filteredList.size
    }

    fun filterList(query : String){

        if(query.isEmpty()){
            filteredList = list
        }else{
            filteredList = list.filter { farmer ->
                farmer.Society.contains(query, ignoreCase = true)
            }.toMutableList()
        }
        notifyDataSetChanged()
    }

}