package com.app.saraldairy.database.entities.download_settings

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class DownloadInvoicePrintSettingEntity(
    @PrimaryKey(autoGenerate = true) val id : Int = 0,
    val language : String,
    val invoiceItem : String,
    val invoiceAutomatic : String,
    val allowFeedDetails : String,
    val allowAverageInvoice : String,
    val allowCowBuffaloSeparate : String,
    val allowNumberOfLanguage : String,
    val allowRateColumn : String,
    val invoicePrinter : String,
    val invoiceFormat : String,
    val sDId : String,
    val notes : String,
    val cDate : String,
    val cUserId : String,
    val mDate : String,
    val mUserId : String
)