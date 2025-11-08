package com.app.saraldairy.ui.adapters

import android.app.Activity
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.app.saraldairy.databinding.LayoutUserManagementListBinding
import com.app.saraldairy.ui.activities.permission_management.user_management.AddUserManagementActivity
import com.app.saraldairy.ui.activities.permission_management.user_management.model.GetUserRightsModel

class UserManagementListAdapter(var activity : Activity,var listUser : List<GetUserRightsModel.Data.UserRight>) :
    RecyclerView.Adapter<UserManagementListAdapter.UserManagementListHolder>() {

    private var filteredList : List<GetUserRightsModel.Data.UserRight> = listUser

    inner class UserManagementListHolder(itemView: View) : RecyclerView.ViewHolder(itemView){
        val binding : LayoutUserManagementListBinding = LayoutUserManagementListBinding.bind(itemView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserManagementListHolder {
        val binding : LayoutUserManagementListBinding =
            LayoutUserManagementListBinding.inflate(LayoutInflater.from(activity),parent,false)
        return UserManagementListHolder(binding.root)
    }

    override fun getItemCount(): Int {
        return filteredList.size
    }

    override fun onBindViewHolder(holder: UserManagementListHolder, position: Int) {

//        if(position % 2 == 0){
//            holder.binding.tvPermission.visibility = View.VISIBLE
//            holder.binding.tvUserType.visibility = View.GONE
//        }else{
//            holder.binding.tvPermission.visibility = View.GONE
//            holder.binding.tvUserType.visibility = View.VISIBLE
//        }
        holder.binding.tvName.text = filteredList[position].Name
        holder.binding.tvMobileNo.text = filteredList[position].ContactNo
        holder.binding.tvCenterName.text = filteredList[position].Society
        holder.binding.tvUserType.text = filteredList[position].UserType

        holder.itemView.setOnClickListener {
            activity.startActivity(Intent(activity,AddUserManagementActivity::class.java)
                .putExtra("type","update")
                .putExtra("user_id",listUser[position].UserId.toString()))
        }
    }

    fun filterList(query : String){

        if(query.isEmpty()){
            filteredList = listUser
        }else{
            filteredList = listUser.filter { farmer ->
                farmer.Name.contains(query, ignoreCase = true)
            }.toMutableList()
        }
        notifyDataSetChanged()
    }

}