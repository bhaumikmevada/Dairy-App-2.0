package com.app.saraldairy.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.app.saraldairy.databinding.LayoutAdvanceUserBinding

class AdvanceUserListAdapter(var activity: AppCompatActivity) :
    RecyclerView.Adapter<AdvanceUserListAdapter.AdvanceUserListHolder>() {

    inner class AdvanceUserListHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdvanceUserListHolder {
        val binding : LayoutAdvanceUserBinding = LayoutAdvanceUserBinding.inflate(LayoutInflater.from(activity),parent,false)
        return AdvanceUserListHolder(binding.root)
    }

    override fun getItemCount(): Int {
        return 5
    }

    override fun onBindViewHolder(holder: AdvanceUserListHolder, position: Int) {

    }
}