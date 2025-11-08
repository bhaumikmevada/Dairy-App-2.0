package com.app.saraldairy.ui.activities.permission_management.user_management.model

data class GetUserWiseRightsModel(
    val `data`: Data,
    val issuccessful: Boolean,
    val message: String
){
    data class Data(
        val societies: List<Society>,
        val userDetails: UserDetails
    ){
        data class Society(
            val SOciety: String,
            val SocietyId: Int
        )

        data class UserDetails(
            val ContactNo: Long,
            val FirstName: String,
            val LastName: String,
            val Role: String,
            val UserId: Int,
            val RoleId: Int,
        )

    }
}