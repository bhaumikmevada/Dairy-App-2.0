package com.app.saraldairy.ui.activities.rate_chart.model

data class GetRateChartHistoryModel(
    val `data`: List<Data>,
    val issuccessful: Boolean,
    val message: String
){
    data class Data(
        val RateCode: Int,
        val Rates: String,
        var isSelected : Boolean = false
    )
}