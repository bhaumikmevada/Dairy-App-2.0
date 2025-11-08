package com.app.saraldairy.ui.activities.rate_chart.model

data class GetRateChartModel(
    val `data`: Data,
    val issuccessful: Boolean,
    val message: String,
    val rateType: String,
    val effectiveDate: String,
    val effectiveShift: String,
    val cattelType: String,
){
    data class Data(
        val rates: List<Rate>
    ){
        data class Rate(
            val Fat: Double,
            val LR: Double,
            val Rate: Double,
            val SNF: Double
        )
    }
}