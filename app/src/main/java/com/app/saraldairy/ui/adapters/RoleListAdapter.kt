package com.app.saraldairy.ui.adapters

import android.annotation.SuppressLint
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.app.saraldairy.databinding.LayoutRoleListBinding
import com.app.saraldairy.ui.activities.permission_management.role_management.AddRoleActivity
import com.app.saraldairy.ui.activities.permission_management.role_management.RoleUserListActivity
import com.app.saraldairy.ui.activities.permission_management.role_management.model.GetRolesModel
import org.apache.poi.sl.draw.geom.Context

class RoleListAdapter(val activity: AppCompatActivity) : RecyclerView.Adapter<RoleListAdapter.RoleListHolder>() {

    private var list : List<GetRolesModel.Data> = emptyList()

    open inner class RoleListHolder(itemView: View) : ViewHolder(itemView) {
        val binding : LayoutRoleListBinding = LayoutRoleListBinding.bind(itemView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RoleListHolder {
        val binding : LayoutRoleListBinding = LayoutRoleListBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return RoleListHolder(binding.root)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: RoleListHolder, position: Int) {

        holder.binding.tvRoleName.text = list[position].Role
        holder.binding.tvUserCount.text = "${list[position].TotalUsers} users"

        holder.binding.tvRoleName.setOnClickListener {
            activity.startActivity(Intent(activity,AddRoleActivity::class.java)
                .putExtra("type","update")
                .putExtra("role_id",list[position].RoleId.toString()))
        }

        holder.binding.tvUserCount.setOnClickListener {
            activity.startActivity(Intent(activity,RoleUserListActivity::class.java))
        }

    }

    @SuppressLint("NotifyDataSetChanged")
    fun setData(list : List<GetRolesModel.Data>){
        this.list = list
        notifyDataSetChanged()
    }


}