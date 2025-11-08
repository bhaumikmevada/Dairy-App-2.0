package com.app.saraldairy.database.entities.download_settings

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class DownloadMilkSaleSettingEntity(
    @PrimaryKey(autoGenerate = true) val id : Int = 0,
    val language : String,
    val allowNumberOfLanguage : String,
    val printer : String,
    val milkSaleFormat : String,
    val sDId : String,
    val notes : String,
    val cDate : String,
    val cUserId : String,
    val mDate : String,
    val mUserId : String,
)
