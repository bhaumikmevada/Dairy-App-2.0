package com.app.saraldairy.database.entities.collection_entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class RateDetailsEntity(
    @PrimaryKey(autoGenerate = true) val id : Int = 0,
    val rowId : String,
    val RateId : String,
    val fat : String,
    val snf : String,
    val LR : String,
    val rate : String,
    val type : String,
    val isDelete : String,
    val rateTypeId : String,
    val cId : String,
    val cDate : String,
    val ipAddress : String,
    val shift : String,
    val mId : String,
    val mDate : String
)
