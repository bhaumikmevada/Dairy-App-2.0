package com.app.saraldairy.models

data class GetUserByIdModel(
    val `data`: Data,
    val issuccessful: Boolean,
    val message: String
){
    data class Data(
        val CountryId: Int,
        val DistrictId: Int,
        val FirstName: String,
        val Gender: String,
        val LastName: String,
        val StateId: Int,
        val SubDistrictId: Int,
        val VillageId: Int
    )
}