package com.app.saraldairy.ui.adapters

import android.content.Context
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Filter
import android.widget.Filterable
import com.app.saraldairy.R
import com.app.saraldairy.databinding.LayoutDropdownItemBinding
import com.app.saraldairy.models.SearchableSpinnerModel
import java.util.Locale


class SpinnerSimpleAdapter(val appContext: Context, val list: List<SearchableSpinnerModel>) :
    ArrayAdapter<SearchableSpinnerModel>(appContext, 0, list), Filterable {

    private var filteredList: List<SearchableSpinnerModel> = list

    override fun getCount(): Int {
        return filteredList.size
    }

    override fun getItem(position: Int): SearchableSpinnerModel {
        return filteredList[position]
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(android.R.layout.simple_spinner_dropdown_item, parent, false)
        val binding = LayoutDropdownItemBinding.bind(view)
       try{
           binding.tvDropdown.text = getItem(position).name
           binding.tvDropdown.textSize = 14f
           binding.tvDropdown.setTextColor(context.getColor(R.color.textColor))
           binding.tvDropdown.setHintTextColor(context.getColor(R.color.textColor))

       }catch (ex : Exception){
           ex.printStackTrace()
       }
        return view
    }

    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
        return getView(position,convertView, parent)
    }
    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(constraints: CharSequence?): FilterResults {
                val filterResults = FilterResults()
                if (TextUtils.isEmpty(constraints)) {
                    filterResults.values = list
                    filterResults.count = list.size
                } else {
                    val query = constraints.toString().toLowerCase(Locale.getDefault())
                    val filtered = list.filter {
                        it.name.toLowerCase(Locale.getDefault()).contains(query)
                    }
                    filterResults.values = filtered
                    filterResults.count = filtered.size
                }
                return filterResults
            }

            override fun publishResults(constraint: CharSequence?, result: FilterResults?) {
                filteredList = result?.values as? List<SearchableSpinnerModel> ?: list
                notifyDataSetChanged()
            }

        }
    }

}