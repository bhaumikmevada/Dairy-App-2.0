package com.app.saraldairy.ui.adapters

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.app.saraldairy.R
import com.app.saraldairy.databinding.LayoutLanguageBinding

class LanguageAdapter(val context: Context, val list: ArrayList<String>) : RecyclerView.Adapter<LanguageAdapter.LanguageHolder>() {

    private var lastPosition = 0

    inner class LanguageHolder(itemView: View) : RecyclerView.ViewHolder(itemView){
        val binding : LayoutLanguageBinding=  LayoutLanguageBinding.bind(itemView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LanguageHolder {
        val binding = LayoutLanguageBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return LanguageHolder(binding.root)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: LanguageHolder, @SuppressLint("RecyclerView") position: Int) {

        if(lastPosition == position){
            holder.binding.llRadio.background = context.resources.getDrawable(R.drawable.radio_lang_selected)
            holder.binding.cardLanguage.setCardBackgroundColor(context.resources.getColor(R.color.primary))
            holder.binding.tvLanguage.setTextColor(context.resources.getColor(R.color.white))
        }else{
            holder.binding.llRadio.background = context.resources.getDrawable(R.drawable.radio_lang_unselect)
            holder.binding.cardLanguage.setCardBackgroundColor(context.resources.getColor(R.color.white))
            holder.binding.tvLanguage.setTextColor(context.resources.getColor(R.color.textColor))
        }
        holder.binding.tvLanguage.text = list[position]

//        holder.itemView.setOnClickListener {
//            lastPosition = position
//            notifyDataSetChanged()
//        }
//        holder.binding.llRadio.setOnClickListener {
//            lastPosition = position
//            notifyDataSetChanged()
//        }
    }

}