package com.app.saraldairy.database.entities.collection_entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class RateTypesEntity(
    @PrimaryKey(autoGenerate = true) val id : Int = 0,
    val rateTypeId : String,
    val rateId : String,
    val description : String,
    val isDelete : String,
    val cId : String,
    val cDate : String,
    val mId : String,
    val mDate : String,
    val rateStructure : String
)
