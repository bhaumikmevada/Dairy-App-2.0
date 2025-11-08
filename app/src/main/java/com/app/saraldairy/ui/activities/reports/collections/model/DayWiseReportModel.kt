package com.app.saraldairy.ui.activities.reports.collections.model


import kotlinx.parcelize.Parcelize
import android.os.Parcelable

@Parcelize
data class DayWiseReportModel(
    val `data`: Data,
    val issuccessful: Boolean,
    val message: String
) : Parcelable{

    @Parcelize
    data class Data(
        val farmerCollection: List<FarmerCollection>,
        val farmerCollectionSummary: FarmerCollectionSummary
    ) : Parcelable{

        @Parcelize
        data class FarmerCollection(
            val Code: String,
            val DumpDate: String,
            val Farmer: String,
            val FarmerCount: Int,
            val Fat: Double,
            val Liter: Double,
            val Name: String,
            val Rate: Double,
            val SNF: Double,
            val SrNo: Int,
            val TotalAmount: Double
        ) : Parcelable

        @Parcelize
        data class FarmerCollectionSummary(
            val Fat: Double,
            val Rate: Double,
            val SNF: Double,
            val TotalAmount: Double
        ) : Parcelable


    }
}