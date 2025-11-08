package com.app.saraldairy.ui.activities.permission_management.user_management.model

data class RequestUserInsertRightsModel(
    val companyId : String,
    val cUserId : String,
    val mobileNo : String,
    val RoleId : String,
    val firstName : String,
    val lastName : String,
    val menuIds : String,
    val sdid : String,
    val remark : String,
    val accessId : String,
    val fromDate : String,
    val toDate : String,
    val uT_Societies : List<Societies>,
)

data class Societies(
    val societyId: String
)
