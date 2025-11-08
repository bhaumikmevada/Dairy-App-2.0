package com.app.saraldairy.database.entities.download_settings

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class DownloadCollectionSettingEntity(
    @PrimaryKey(autoGenerate = true) val id : Int = 0,
    val printLanguage : String,
    val receiptPrinting : String,
    val allowCenterLogo : String,
    val allowNumberInLanguage : String,
    val printFormat : String,
    val sDId : String,
    val notes : String,
    val collectionSetting : String,
    val cUserId : String,
    val mDate : String,
    val mUserId : String,
    val cDate : String
)
