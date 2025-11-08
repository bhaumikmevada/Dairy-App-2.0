package com.app.saraldairy.database.dao.settings

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.app.saraldairy.database.entities.settings.PaymentRegisterSettingEntity

@Dao
interface PaymentRegisterSettingsDao {

    @Insert
    suspend fun insertPaymentSetting(paymentRegisterSettingEntity: PaymentRegisterSettingEntity)

    @Query("Select * from PaymentRegisterSettingEntity")
    fun getAllPaymentRegisterList() : List<PaymentRegisterSettingEntity>

    @Query("delete from PaymentRegisterSettingEntity")
    fun deleteAllPaymentSettings()
}