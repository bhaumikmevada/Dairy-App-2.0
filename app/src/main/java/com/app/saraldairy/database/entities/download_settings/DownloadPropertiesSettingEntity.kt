package com.app.saraldairy.database.entities.download_settings

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class DownloadPropertiesSettingEntity(
    @PrimaryKey(autoGenerate = true) val id : Int = 0,
    val propertyId: String,
    val property : String,
    val propertyType : String
)
