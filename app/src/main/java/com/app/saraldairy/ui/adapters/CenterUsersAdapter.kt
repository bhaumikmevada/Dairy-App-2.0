package com.app.saraldairy.ui.adapters

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.app.saraldairy.databinding.LayoutCenterUsersBinding
import com.app.saraldairy.models.GetSettingsModel
import com.app.saraldairy.ui.activities.center_info.AddCenterUserActivity
import com.app.saraldairy.ui.activities.permission_management.user_management.AddUserManagementActivity
import com.app.saraldairy.utils.AppConstants

class CenterUsersAdapter(val context: Context,val list: List<GetSettingsModel.Data.UserList>) : RecyclerView.Adapter<CenterUsersAdapter.CenterUsersHolder>() {

    inner class CenterUsersHolder(itemView: View) : RecyclerView.ViewHolder(itemView){
        val binding : LayoutCenterUsersBinding = LayoutCenterUsersBinding.bind(itemView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CenterUsersHolder {
        val binding = LayoutCenterUsersBinding.inflate(LayoutInflater.from(context),parent,false)
        return CenterUsersHolder(binding.root)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: CenterUsersHolder, position: Int) {

        holder.binding.tvUserName.text = list[position].FullName
        holder.binding.tvUserMobile.text = list[position].UserName
        holder.binding.tvOwner.text = list[position].Role


        holder.itemView.setOnClickListener {

            context.startActivity(Intent(context,AddUserManagementActivity::class.java)
                .putExtra("type","update")
                .putExtra("user_id",list[position].UserId.toString()))

            /*if(!holder.binding.tvOwner.isVisible){
                context.startActivity(Intent(context, AddCenterUserActivity::class.java)
                    .putExtra(AppConstants.USER_PERMISSION_SETTING,AppConstants.TYPE_USER_PERMISSION_UPDATE))
            }else{
                context.startActivity(Intent(context, AddCenterUserActivity::class.java)
                    .putExtra(AppConstants.USER_PERMISSION_SETTING,AppConstants.TYPE_USER_PERMISSION_OWNER_DETAIL))
            }*/
        }
    }
}