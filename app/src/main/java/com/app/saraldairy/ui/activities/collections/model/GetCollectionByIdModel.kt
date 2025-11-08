package com.app.saraldairy.ui.activities.collections.model


import kotlinx.parcelize.Parcelize
import android.os.Parcelable

@Parcelize
data class GetCollectionByIdModel(
    val `data`: List<Data>,
    val issuccessful: Boolean,
    val message: String
) : Parcelable{
    @Parcelize
    data class Data(
        val CattelType: String,
        val CompanyId: Int,
        val DockNo: Int,
        val DumpDate: String,
        val FarmerCollectionId: Int,
        val FarmerId: Int,
        val Fat: Double,
        val IsQltyAuto: Boolean,
        val IsQtyAuto: Boolean,
        val LR: Double,
        val Rate: Double,
        val Remark: String,
        val SDID: Int,
        val SNF: Double,
        val SampleId: Int,
        val Shift: String,
        val TotalAmount: Double,
        val Weight: Double,
        val weightLiter: Double,
        val FarmerCode : String,
        val FarmerName : String,
        val MobileNumber : String
    ) : Parcelable
}