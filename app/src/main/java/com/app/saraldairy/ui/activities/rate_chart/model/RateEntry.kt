package com.app.saraldairy.ui.activities.rate_chart.model

import com.google.gson.annotations.SerializedName

data class RateEntry(
    @SerializedName("Fat") val fat: Double,
    @SerializedName("SNF") val snf: Double,
    @SerializedName("LR") val lr: Double,
    @SerializedName("Rate") val rate: Double
)

data class ApiResponse(
    val rates: List<RateEntry>
)