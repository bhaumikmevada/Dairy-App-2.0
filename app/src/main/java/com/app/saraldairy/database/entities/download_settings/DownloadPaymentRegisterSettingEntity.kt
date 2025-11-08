package com.app.saraldairy.database.entities.download_settings

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class DownloadPaymentRegisterSettingEntity(
    @PrimaryKey(autoGenerate = true) val id : Int = 0,
    val allowSingleColumn : String,
    val zeroAmountColumn : String,
    val printFormat : String,
    val sDId : String,
    val notes : String,
    val cDate : String,
    val cUserId : String,
    val mDate : String,
    val mUserId : String
)
