package com.app.saraldairy.database.dao.download_setting

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.app.saraldairy.database.entities.download_settings.DownloadPaymentRegisterSettingEntity


@Dao
interface DownloadPaymentRegisterSettingsDao {

    @Insert
    suspend fun insertDownloadPaymentRegisterSetting(downloadPaymentRegisterSettingEntity: DownloadPaymentRegisterSettingEntity)

    @Query("select * from DownloadPaymentRegisterSettingEntity")
    fun getAllDownloadPaymentRegisterSetting() : List<DownloadPaymentRegisterSettingEntity>

    @Query("delete from DownloadPaymentRegisterSettingEntity")
    fun deleteAllDownloadPaymentRegister()

}