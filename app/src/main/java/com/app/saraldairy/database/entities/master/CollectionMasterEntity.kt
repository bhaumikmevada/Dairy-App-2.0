package com.app.saraldairy.database.entities.master

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class CollectionMasterEntity(
    @PrimaryKey(autoGenerate = true) val id : Int = 0,
    val farmerId : String,
    val farmerCode : String,
    val farmerName : String,
    val liter : String,
    val fat : String,
    val snf : String,
    val LR : String,
    val rate : String,
    val collectionDate : String,
    val catelType : String,
    val shiftType : String,
    val sdId : String,
    val companyId : String,
    val totalAmount : String,
    val totalLiter : String,
)
