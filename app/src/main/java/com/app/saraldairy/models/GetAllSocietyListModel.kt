package com.app.saraldairy.models

import java.io.Serializable

data class GetAllSocietyListModel(
    val `data`: List<GetAllSocietyData>,
    val issuccessful: Boolean,
    val message: String
){
    data class GetAllSocietyData(
        val SDId: Int,
        val Society: String,
        val StateId: Int,
        val StateName: String,
        val SubDistrictId: Int,
        val SubDistrict: String,
        val DistrictId: Int,
        val District: String,
        val VillageId: Int,
        val Village: String,
        val SubscriptionExpired: String,
        val IsSubscriptionExpired: Int,
        var isSelected : Boolean = false
    ) : Serializable
}