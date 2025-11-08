package com.app.saraldairy.database.entities.download_settings

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class DownloadMachineSettingEntity(
    @PrimaryKey(autoGenerate = true) val id : Int = 0,
    val machineSettingId : String,
    val machineId : String,
    val autoInput : String,
    val bluetooth : String,
    val machineTypeId : String,
    val lineEnding : String,
    val cId : String,
    val cDateTime : String,
    val mId : String,
    val mDateTime : String,
    val thermalPrinterType : String,
    val printerFormat : String,
    val displayData : String,
    val sDID : String,
    val companyId : String
)
