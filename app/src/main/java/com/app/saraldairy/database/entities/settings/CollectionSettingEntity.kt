package com.app.saraldairy.database.entities.settings

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class CollectionSettingEntity(
    @PrimaryKey(autoGenerate = true) val id : Int = 0,
    val PrintLanguage : String,
    val PrintLanguageName : String,
    val ReceiptPrinting : String,
    val AllowCenterLogo : String,
    val AllowNumberInLanguage : String,
    val PrintFormat : String,
    val SDId : String,
    val Notes : String,
    val CollectionSetting : String,
    val CUserId : String,
    val MDate : String,
    val MUserId : String,
    val CDate : String,
)
