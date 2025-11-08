package com.app.saraldairy.ui.activities.reports.collections.model


import kotlinx.parcelize.Parcelize
import android.os.Parcelable

@Parcelize
data class CenterWiseSummaryReportModel(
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
            val FarmerCount: Int,
            val Fat: Double,
            val Liter: Double,
            val MilkType: String,
            val Name: String,
            val Rate: Double,
            val SNF: Double,
            val Shift: String,
            val Temp: Double,
            val TotalAmount: Double,
            val Water: Double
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