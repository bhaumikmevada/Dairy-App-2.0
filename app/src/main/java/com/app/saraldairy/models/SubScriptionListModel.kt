package com.app.saraldairy.models

data class SubScriptionListModel(
    val `data`: List<Data>,
    val issuccessful: Boolean,
    val message: String
){
    data class Data(
        val EndDate: String,
        val PlanId: Int,
        val PlanName: String,
        val StartDate: String,
        val SubscriptionId: Int
    )
}