package com.app.saraldairy.ui.adapters

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.app.saraldairy.databinding.LayoutInvoiceListBinding
import com.app.saraldairy.ui.activities.invoice.PendingInvoiceActivity
import org.apache.poi.sl.draw.geom.Context

class InvoiceListAdapter(val activity : AppCompatActivity) : RecyclerView.Adapter<InvoiceListAdapter.InvoiceListHolder>() {

    inner class InvoiceListHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val binding = LayoutInvoiceListBinding.bind(itemView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InvoiceListHolder {
        val binding = LayoutInvoiceListBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return InvoiceListHolder(binding.root)
    }

    override fun getItemCount(): Int {
        return 10
    }

    override fun onBindViewHolder(holder: InvoiceListHolder, position: Int) {

        holder.itemView.setOnClickListener {
            activity.startActivity(Intent(activity, PendingInvoiceActivity::class.java))
        }
    }


}