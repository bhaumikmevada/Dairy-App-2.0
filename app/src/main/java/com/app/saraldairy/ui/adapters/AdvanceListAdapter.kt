package com.app.saraldairy.ui.adapters

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.app.saraldairy.databinding.LayoutAdvanceListBinding
import com.app.saraldairy.ui.activities.advance_loan.UserWiseAdvanceListActivity

class AdvanceListAdapter(val activity : AppCompatActivity) : RecyclerView.Adapter<AdvanceListAdapter.AdvanceListHolder>() {

    inner class AdvanceListHolder(itemView: View) : RecyclerView.ViewHolder(itemView){
        val binding : LayoutAdvanceListBinding = LayoutAdvanceListBinding.bind(itemView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdvanceListHolder {
        val binding : LayoutAdvanceListBinding = LayoutAdvanceListBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return AdvanceListHolder(binding.root)
    }

    override fun getItemCount(): Int {
       return 10
    }

    override fun onBindViewHolder(holder: AdvanceListHolder, position: Int) {

        holder.itemView.setOnClickListener {
            activity.startActivity(Intent(activity,UserWiseAdvanceListActivity::class.java))
        }

    }

}