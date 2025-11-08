package com.app.saraldairy.ui.adapters

import android.app.Activity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.app.saraldairy.databinding.LayoutRoleListBinding
import com.app.saraldairy.databinding.LayoutUserManagementListBinding

class RoleUserListAdapter(val activity: Activity) : RecyclerView.Adapter<RoleUserListAdapter.RoleUserListHolder>() {

    inner class RoleUserListHolder(itemView: View) : RecyclerView.ViewHolder(itemView){
        val binding : LayoutRoleListBinding = LayoutRoleListBinding.bind(itemView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RoleUserListHolder {
        val binding : LayoutRoleListBinding = LayoutRoleListBinding.inflate(LayoutInflater.from(activity),parent,false)
        return RoleUserListHolder(binding.root)
    }

    override fun getItemCount(): Int {
        return 10
    }

    override fun onBindViewHolder(holder: RoleUserListHolder, position: Int) {
        holder.binding.tvUserCount.visibility = View.GONE
        holder.binding.tvRoleName.text = "Bhaumik Mevada"
    }
}