package com.app.saraldairy.ui.activities.permission_management.user_management.model

data class GetDataAccessDropDownModel(
    val `data`: List<Data>,
    val issuccessful: Boolean,
    val message: String
){
    data class Data(
        val DataAccess: String,
        val DataAccessId: Int
    )
}