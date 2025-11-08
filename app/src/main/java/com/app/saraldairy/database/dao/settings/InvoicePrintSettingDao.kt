package com.app.saraldairy.database.dao.settings

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.app.saraldairy.database.entities.settings.InvoicePrintSettingEntity

@Dao
interface InvoicePrintSettingDao {

    @Insert
    suspend fun insertInvoicePrint(invoicePrintSettingEntity: InvoicePrintSettingEntity)

    @Query("Select * from InvoicePrintSettingEntity")
    fun getAllInvoicePrintSettings() : List<InvoicePrintSettingEntity>

    @Query("delete from InvoicePrintSettingEntity")
    fun deleteAllInvoiceSettings()


}