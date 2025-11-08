package com.app.saraldairy.ui.activities.collections.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

data class CollectionRateDownloadModel(
    val `data`: Data,
    val issuccessful: Boolean,
    val message: String
){
    data class Data(
        val buffaloRateDetails: List<BuffaloRateDetail>,
        val buffaloRateHeaders: List<BuffaloRateHeader>,
        val buffaloRateMappings: List<BuffaloRateMapping>,
        val buffaloRateTypes: List<BuffaloRateType>,
        val rateDetails: List<RateDetail>,
        val rateHeaders: List<RateHeader>,
        val rateMappings: List<RateMapping>,
        val rateTypes: List<RateType>
    ){
        @Parcelize
        data class BuffaloRateDetail(
            val CDate: String,
            val CId: Int,
            val Fat: Double,
            val IpAddress: String,
            val IsDelete: Int,
            val LR: Double,
            val MDate: String,
            val MId: Int,
            val Rate: Double,
            val RateId: Int,
            val RateTypeId: Int,
            val RowId: Int,
            val SNF: Double,
            val Shift: String,
            val Type: String
        ) : Parcelable

        @Parcelize
        data class BuffaloRateHeader(
            val CId: Int,
            val Cdate: String,
            val Description: String,
            val RateId: Int
        ) : Parcelable


        @Parcelize
        data class BuffaloRateMapping(
            val CDate: String,
            val CId: Int,
            val CattelType: String,
            val EffectiveDate: String,
            val EffectiveShift: String,
            val IsDelete: Int,
            val MDate: String,
            val MId: Int,
            val RateId: Int,
            val RateTypeId: Int,
            val RowId: Int,
            val SDID: Int
        ) : Parcelable

        @Parcelize
        data class BuffaloRateType(
            val CDate: String,
            val CId: Int,
            val Description: String,
            val IsDelete: Int,
            val MDate: String,
            val MId: Int,
            val RateId: Int,
            val RateStructure: Int,
            val RateTypeId: Int
        ) : Parcelable

        data class RateDetail(
            val CDate: String,
            val CId: Int,
            val Fat: Double,
            val IpAddress: String,
            val IsDelete: Int,
            val LR: Double,
            val MDate: String,
            val MId: Int,
            val RateId: Int,
            val RateTypeId: Int,
            val RowId: Int,
            val SNF: Double,
            val Shift: String,
            val Type: String,
            val Rate: String,
        )

        data class RateHeader(
            val CId: Int,
            val Cdate: String,
            val Description: String,
            val RateId: Int
        )

        data class RateMapping(
            val CDate: String,
            val CId: Int,
            val CattelType: String,
            val EffectiveDate: String,
            val EffectiveShift: String,
            val IsDelete: Int,
            val MDate: String,
            val MId: Int,
            val RateId: Int,
            val RateTypeId: Int,
            val RowId: Int,
            val SDID: Int
        )

        data class RateType(
            val CDate: String,
            val CId: Int,
            val Description: String,
            val IsDelete: Int,
            val MDate: String,
            val MId: Int,
            val RateId: Int,
            val RateStructure: Int,
            val RateTypeId: Int
        )

    }
}