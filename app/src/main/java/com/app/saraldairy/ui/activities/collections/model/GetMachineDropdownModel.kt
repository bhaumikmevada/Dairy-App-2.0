package com.app.saraldairy.ui.activities.collections.model


import kotlinx.parcelize.Parcelize
import android.os.Parcelable

@Parcelize
data class GetMachineDropdownModel(
    val `data`: Data,
    val issuccessful: Boolean,
    val message: String
) : Parcelable{
    @Parcelize
    data class Data(
        val milkAnalyzer: List<MilkAnalyzer>,
        val weighingScale: List<WeighingScale>
    ) : Parcelable{

        @Parcelize
        data class MilkAnalyzer(
            val MilkAnalyzer: String,
            val MilkAnalyzerId: Int
        ) : Parcelable

        @Parcelize
        data class WeighingScale(
            val WeighingScale: String,
            val WeighingScaleId: Int
        ) : Parcelable
    }



}