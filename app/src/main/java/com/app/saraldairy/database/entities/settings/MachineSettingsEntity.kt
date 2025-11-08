package com.app.saraldairy.database.entities.settings

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class MachineSettingsEntity(
    @PrimaryKey(autoGenerate = true) val id : Int = 0,
    val MachineSettingId : String,
    val MachineId : String,
    val AutoInput : String,
    val Bluetooth : String,
    val MachineTypeId : String,
    val LineEnding : String,
    val CId : String,
    val CDateTime : String,
    val MId : String,
    val MDateTime : String,
    val ThermalPrinterType : String,
    val PrinterFormat : String,
    val DisplayData : String,
    val SDID : String,
    val CompanyId : String,
)
