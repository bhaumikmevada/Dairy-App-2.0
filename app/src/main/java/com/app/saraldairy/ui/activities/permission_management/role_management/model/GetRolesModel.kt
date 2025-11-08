package com.app.saraldairy.ui.activities.permission_management.role_management.model

data class GetRolesModel(
    val `data`: List<Data>,
    val issuccessful: Boolean,
    val message: String
){
    data class Data(
        val CompanyId: Int,
        val Role: String,
        val RoleId: Int,
        val SDID: Int,
        val TotalUsers: Int,
    )
}