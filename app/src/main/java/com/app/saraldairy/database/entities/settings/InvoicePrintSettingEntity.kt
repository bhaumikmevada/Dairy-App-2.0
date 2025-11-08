package com.app.saraldairy.database.entities.settings

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class InvoicePrintSettingEntity(
    @PrimaryKey(autoGenerate = true) val id : Int = 0,
    val Language: String,
    val InvoiceItem: String,
    val InvoiceAutomatic: String,
    val InvoiceAutomaticName : String,
    val AllowFeedDetails: String,
    val AllowAverageInvoice: String,
    val AllowCowBuffaloSeprate: String,
    val AllowNumberOfLanguage: String,
    val AllowRateColumn: String,
    val InvoicePrinter: String,
    val InvoicePrinterName: String,
    val InvoiceFormat: String,
    val SDId: String,
    val Notes: String,
    val CDate: String,
    val CUserId: String,
    val MDate: String,
    val MUserId: String,
)