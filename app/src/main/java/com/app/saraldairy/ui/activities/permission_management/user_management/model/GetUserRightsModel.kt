package com.app.saraldairy.ui.activities.permission_management.user_management.model

data class GetUserRightsModel(
    val `data`: Data,
    val issuccessful: Boolean,
    val message: String
){
    data class Data(
        val userRights: List<UserRight>
    ){
        data class UserRight(
            val Name: String,
            val Role: String,
            val Society: String,
            val UserId: Int,
            val UserType: String,
            val ContactNo: String,
            val ProfilePicture: String,
        )
    }
}