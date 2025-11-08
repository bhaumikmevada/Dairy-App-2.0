package com.app.saraldairy.database.entities.collection_entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity()
data class RateMappingEntity (
    @PrimaryKey(autoGenerate = true) val id : Int = 0,
    val rowId : String,
    val sdId : String,
    val effectiveDate : String,
    val effectiveShift : String,
    val rateTypeId : String,
    val rateId : String,
    val isDelete : String,
    val cId : String,
    val cDate : String,
    val mId : String,
    val mDate : String,
    val catelType : String
)