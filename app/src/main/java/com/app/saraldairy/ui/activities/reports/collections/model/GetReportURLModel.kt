package com.app.saraldairy.ui.activities.reports.collections.model

data class GetReportURLModel(
    val `data`: Data,
    val issuccessful: Boolean,
    val message: String
){
    data class Data(
        val ReportURL: String
    )
}