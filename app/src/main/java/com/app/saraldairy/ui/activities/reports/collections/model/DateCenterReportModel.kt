package com.app.saraldairy.ui.activities.reports.collections.model

data class DateCenterReportModel(
    val `data`: Data,
    val issuccessful: Boolean,
    val message: String
){
    data class Data(
        val societyCollection: List<SocietyCollection>,
        val societyCollectionSummary: SocietyCollectionSummary
    ){
        data class SocietyCollection(
            val Fat: Double,
            val Liter: Double,
            val Rate: Double,
            val SNF: Double,
            val Society: String,
            val TotalAmount: Double
        )

        data class SocietyCollectionSummary(
            val Fat: Double,
            val Liter: Double,
            val Rate: Double,
            val SNF: Double,
            val TotalAmount: Double
        )

    }
}