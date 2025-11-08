package com.app.saraldairy.database.entities.master

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class FarmerMasterEntity(
    @PrimaryKey(autoGenerate = true) val id : Int = 0,
    val farmerId : String,
    val farmerCode : String,
    val farmerName : String,
    val milkType : String,
    val mobileNo : String
)
