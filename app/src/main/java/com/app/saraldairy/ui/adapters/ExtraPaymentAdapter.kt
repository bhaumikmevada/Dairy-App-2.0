package com.app.saraldairy.ui.adapters

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.app.saraldairy.databinding.LayoutExtraPaymentBinding
import com.app.saraldairy.ui.activities.center_info.UpdateExtraPaymentActivity

class ExtraPaymentAdapter(val context: Context) : RecyclerView.Adapter<ExtraPaymentAdapter.ExtraPaymentHolder>() {

    inner class ExtraPaymentHolder(itemView: View) : RecyclerView.ViewHolder(itemView){
        val binding : LayoutExtraPaymentBinding = LayoutExtraPaymentBinding.bind(itemView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExtraPaymentHolder {
        val binding = LayoutExtraPaymentBinding.inflate(LayoutInflater.from(context),parent,false)

        return ExtraPaymentHolder(binding.root)
    }

    override fun getItemCount(): Int {
        return 2
    }

    override fun onBindViewHolder(holder: ExtraPaymentHolder, position: Int) {

        holder.itemView.setOnClickListener {
            context.startActivity(Intent(context,UpdateExtraPaymentActivity::class.java))
        }
    }

}