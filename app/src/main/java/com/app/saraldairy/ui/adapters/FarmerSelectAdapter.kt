package com.app.saraldairy.ui.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.app.saraldairy.databinding.LayoutFarmerListBinding

class FarmerSelectAdapter(var context: Context) : RecyclerView.Adapter<FarmerSelectAdapter.FarmerSelectHolder>() {



    inner class FarmerSelectHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val binding : LayoutFarmerListBinding = LayoutFarmerListBinding.bind(itemView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FarmerSelectHolder {
        val binding = LayoutFarmerListBinding.inflate(LayoutInflater.from(context),parent,false)
        return FarmerSelectHolder(binding.root)
    }

    override fun getItemCount(): Int {
        return 10
    }

    override fun onBindViewHolder(holder: FarmerSelectHolder, position: Int) {
        holder.binding.ivPhone.visibility = View.GONE
    }
}