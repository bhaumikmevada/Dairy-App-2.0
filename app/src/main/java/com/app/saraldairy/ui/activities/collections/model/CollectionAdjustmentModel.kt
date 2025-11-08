package com.app.saraldairy.ui.activities.collections.model


import kotlinx.parcelize.Parcelize
import android.os.Parcelable
import kotlin.collections.Collection

@Parcelize
data class CollectionAdjustmentModel(
    val `data`: Data,
    val issuccessful: Boolean,
    val message: String
) : Parcelable{

    @Parcelize
    data class Data(
        val collectionAdjustment: List<CollectionAdjustment>,
        val collectionAdjustmentSummary: CollectionAdjustmentSummary
    ) : Parcelable{

        @Parcelize
        data class CollectionAdjustment(
            val collection: List<Collection>,
            val dumpDate: String,
            val farmer: String
        ) : Parcelable{
            @Parcelize
            data class Collection(
                val farmerId: Int,
                val farmerCollectionId: Int,
                val cattelType: String,
                val weight: String,
                val weightLiter: String,
                val fat: String,
                val lr: String,
                val rate: String,
                val shift: String,
                val snf: String,
                val totalAmount: String
            ) : Parcelable
        }

        @Parcelize
        data class CollectionAdjustmentSummary(
            val Fat: Double,
            val LR: Double,
            val Rate: Double,
            val SNF: Double,
            val TotalAmount: Double,
            val Weight: Double,
            val weightLiter: Double
        ) : Parcelable


    }
}