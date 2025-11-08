package com.app.saraldairy.database.entities.settings

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class MilkSaleBillPrintSettingEntity(
    @PrimaryKey(autoGenerate = true) val id : Int = 0,
    val Language : String,
    val AllowNumberOfLanguage : String,
    val Printer : String,
    val PrinterName : String,
    val MilkSaleFormat : String,
    val SDId : String,
    val Notes : String,
    val CDate : String,
    val CUserId : String,
    val MDate : String,
    val MUserId : String,
)
