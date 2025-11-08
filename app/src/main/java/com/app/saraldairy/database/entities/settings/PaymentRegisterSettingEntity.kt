package com.app.saraldairy.database.entities.settings

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class PaymentRegisterSettingEntity(
    @PrimaryKey(autoGenerate = true) val id : Int = 0,
    val AllowSingleColumn: String,
    val ZeroAmountColumn: String,
    val PrintFormat: String,
    val SDId: String,
    val Notes: String,
    val CDate: String,
    val CUserId: String,
    val MDate: String,
    val MUserId: String,
)
