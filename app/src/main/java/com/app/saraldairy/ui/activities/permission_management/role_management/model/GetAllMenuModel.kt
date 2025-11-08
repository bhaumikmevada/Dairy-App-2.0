package com.app.saraldairy.ui.activities.permission_management.role_management.model

data class GetAllMenuModel(
    val `data`: Data,
    val issuccessful: Boolean,
    val message: String
){
    data class Data(
        val roleRight: List<RoleRight>,
        val roles: Roles
    ){
        data class Roles(
            val CompanyId: Int,
            val Role: String,
            val RoleId: Int,
            val SDID: Int
        )

        data class RoleRight(
            val icon: String,
            val items: List<Item>,
            val key: String,
            val title: String,
            var isParentSelected : Boolean = false,
        ){
            data class Item(
                val icon: String,
                val isChecked: Int,
                val label: String,
                val path: String,
                val childId: Int,
                var isChildSelected : Boolean = false,
            )
        }
    }
}