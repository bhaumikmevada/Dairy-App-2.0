package com.app.saraldairy.ui.activities.reports.collections.model


import kotlinx.parcelize.Parcelize
import android.os.Parcelable

@Parcelize
data class FarmerWiseReportModel(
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
            val Amount: Double,
            val CLR: Double,
            val Date: String,
            val FAT: Double,
            val Farmer: String,
            val Liter: Double,
            val MilkType: String,
            val Pouring: Int,
            val Rate: Double,
            val SNF: Double,
            val SampleId: Int,
            val Shift: String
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