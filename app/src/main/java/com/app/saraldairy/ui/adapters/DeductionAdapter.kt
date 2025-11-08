package com.app.saraldairy.ui.adapters

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.app.saraldairy.databinding.LayoutDeductionBinding
import com.app.saraldairy.ui.activities.center_info.UpdateDeductionActivity

class DeductionAdapter(val context: Context) : RecyclerView.Adapter<DeductionAdapter.DeductionHolder>() {

    inner class DeductionHolder(itemView: View) : RecyclerView.ViewHolder(itemView){
        val binding : LayoutDeductionBinding = LayoutDeductionBinding.bind(itemView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DeductionHolder {
        val binding = LayoutDeductionBinding.inflate(LayoutInflater.from(context),parent,false)

        return DeductionHolder(binding.root)
    }

    override fun getItemCount(): Int {
        return 2
    }

    override fun onBindViewHolder(holder: DeductionHolder, position: Int) {
        holder.binding.tvAdvanceDeduction.text = ""

        holder.itemView.setOnClickListener {
            context.startActivity(Intent(context,UpdateDeductionActivity::class.java))
        }
    }

}