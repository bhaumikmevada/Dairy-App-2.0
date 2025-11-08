package com.app.saraldairy.ui.activities.collections.model

import kotlin.collections.Collection

data class GetFarmerCollectionModel(
    val `data`: Data,
    val issuccessful: Boolean,
    val message: String
){
    data class Data(
        val collections: List<Collection>,
        val stats: List<Stat>
    ){
        data class Collection(
            val CattelType: String,
            val CompanyId: Int,
            val DockNo: Int,
            val DumpDate: String,
            val Farmer: String,
            val FarmerCode: String,
            val FarmerId: Int,
            val Fat: Double,
            val InsertMode: String,
            val LR: Double,
            val Rate: Double,
            val SDID: Int,
            val SNF: Double,
            val SampleId: Int,
            val Shift: String,
            val TotalAmount: Double,
            val Weight: Double,
            val weightLiter: Double,
            val FarmerCollectionId : Int
        )

        data class Stat(
            val Absent: String,
            val Accepted: String,
            val Active: String,
            val Fat: String,
            val Liter: String,
            val Present: String,
            val Rate: String,
            val SNF: String,
            val TotalAmount: String
        )
    }
}