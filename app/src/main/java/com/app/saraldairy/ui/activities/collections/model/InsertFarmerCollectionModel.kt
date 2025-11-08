package com.app.saraldairy.ui.activities.collections.model

data class InsertFarmerCollectionModel(
    val `data`: Data,
    val issuccessful: Boolean,
    val message: String
){
    data class Data(
        val summary: Summary
    ){
        data class Summary(
            val TotalAmount: Double,
            val weightLiter: Double
        )
    }
}