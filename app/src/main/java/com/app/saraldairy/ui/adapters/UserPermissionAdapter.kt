package com.app.saraldairy.ui.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.app.saraldairy.R
import com.app.saraldairy.databinding.LayoutUserPermissionChildBinding
import com.app.saraldairy.databinding.LayoutUserPermissionHeaderBinding
import com.app.saraldairy.ui.activities.permission_management.role_management.model.GetAllMenuModel

class UserPermissionAdapter(
    private val context: Context,
    private val originalList: List<GetAllMenuModel.Data.RoleRight>,
    private val isDisable : Boolean = false,

) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        const val VIEW_TYPE_HEADER = 0
        const val VIEW_TYPE_CHILD = 1
    }

    private val flatList = flattenList(originalList)
    private val selectedPermissionIds = mutableListOf<Int>()
    private val childToParentMap = mutableMapOf<GetAllMenuModel.Data.RoleRight.Item, GetAllMenuModel.Data.RoleRight>()

    init {
//        originalList.forEach { parent ->
//            parent.items.forEach { child ->
//                childToParentMap[child] = parent
//            }
//        }
        originalList.forEach { parent ->
            parent.items.forEach { child ->
                // Initialize selection from isChecked
                child.isChildSelected = child.isChecked == 1
                childToParentMap[child] = parent
            }

            // Initialize parent's selection based on all children
            parent.isParentSelected = parent.items.all { it.isChildSelected }
        }
        updateSelectedPermissionIds()
    }

    override fun getItemViewType(position: Int): Int {
        return if (flatList[position] is GetAllMenuModel.Data.RoleRight) VIEW_TYPE_HEADER else VIEW_TYPE_CHILD
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(context)
        return if (viewType == VIEW_TYPE_HEADER) {
            val view = inflater.inflate(R.layout.layout_user_permission_header, parent, false)
            HeaderViewHolder(view)
        } else {
            val view = inflater.inflate(R.layout.layout_user_permission_child, parent, false)
            ChildViewHolder(view)
        }
    }

    override fun getItemCount(): Int = flatList.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = flatList[position]

        if (holder is HeaderViewHolder && item is GetAllMenuModel.Data.RoleRight) {

            val binding = holder.binding
            binding.tvName.text = item.title

            binding.checkBox.setOnCheckedChangeListener(null)
            binding.checkBox.isChecked = item.items.all { it.isChildSelected }

            binding.checkBox.isEnabled = !isDisable
            binding.root.alpha = if (isDisable) 0.5f else 1.0f

            binding.checkBox.setOnCheckedChangeListener { _, isChecked ->
                item.isParentSelected = isChecked
                item.items.forEach { it.isChildSelected = isChecked }

                // Update children
                val startIndex = position + 1
                val count = item.items.size
                notifyItemRangeChanged(startIndex, count)

                updateSelectedPermissionIds()
            }
        }

        else if (holder is ChildViewHolder && item is GetAllMenuModel.Data.RoleRight.Item) {
            val binding = holder.binding


            binding.tvName.text = item.path

            binding.checkBox.setOnCheckedChangeListener(null)
            binding.checkBox.isChecked = item.isChildSelected

            binding.checkBox.isEnabled = !isDisable
            binding.root.alpha = if (isDisable) 0.5f else 1.0f


            binding.checkBox.setOnCheckedChangeListener { _, isChecked ->
                item.isChildSelected = isChecked

                val parent = childToParentMap[item]
                parent?.let {
                    it.isParentSelected = it.items.all { child -> child.isChildSelected }
                    val parentIndex = flatList.indexOf(it)
                    if (parentIndex != -1) notifyItemChanged(parentIndex)
                }

                updateSelectedPermissionIds()
            }
        }
    }

    fun getSelectedChildIds(): List<Int> = selectedPermissionIds.toList()



    private fun updateSelectedPermissionIds() {
        selectedPermissionIds.clear()

        originalList.forEach { parent ->
            val selectedChildren = parent.items.filter { it.isChildSelected }
            selectedChildren.forEach { child ->
                child.childId?.let { selectedPermissionIds.add(it) }
            }

            // Update parent checkbox state
            parent.isParentSelected = parent.items.all { it.isChildSelected }

            // Optionally refresh UI
            val parentIndex = flatList.indexOf(parent)
            if (parentIndex != -1) notifyItemChanged(parentIndex)
        }
    }

    private fun flattenList(data: List<GetAllMenuModel.Data.RoleRight>): List<Any> {
        val result = mutableListOf<Any>()
        data.forEach { parent ->
            result.add(parent)
            result.addAll(parent.items)
        }
        return result
    }

    inner class HeaderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val binding: LayoutUserPermissionHeaderBinding = LayoutUserPermissionHeaderBinding.bind(view)
    }

    inner class ChildViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val binding: LayoutUserPermissionChildBinding = LayoutUserPermissionChildBinding.bind(view)
    }
}