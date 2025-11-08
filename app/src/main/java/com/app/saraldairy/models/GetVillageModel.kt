package com.app.saraldairy.models

data class GetVillageModel(
    val `data`: List<Data>,
    val issuccessful: Boolean,
    val message: String
){
    data class Data(
        val Village: String,
        val VillageId: Int
    )
}