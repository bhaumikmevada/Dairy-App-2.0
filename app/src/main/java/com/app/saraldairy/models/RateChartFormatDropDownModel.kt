package com.app.saraldairy.models

data class RateChartFormatDropDownModel(
    val `data`: List<Data>,
    val issuccessful: Boolean,
    val message: String
){
    data class Data(
        val RateCardFormat: String,
        val RateCardFormatId: Int
    )
}