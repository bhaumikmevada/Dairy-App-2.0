package com.app.saraldairy.ui.activities.rate_chart.model

data class ImportRateDetail(
    val FAT: Double,
    val LR: Double,
    val Rate: Double,
    val SNF: Double
)

data class RequestRateJsonModel(
    val EffectiveDate: String,
    val EffectiveShift: String,
    val ImportRateDetails: List<ImportRateDetail>,
    val CompanyId: String,
    val UserId: String,
    val SDID: String,
    val CattelType: String
)