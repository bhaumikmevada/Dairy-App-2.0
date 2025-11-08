package com.app.saraldairy.database.dao.settings

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.app.saraldairy.database.entities.settings.MilkSaleBillPrintSettingEntity

@Dao
interface MilkSaleBillPrintSettingDao {

    @Insert
    suspend fun insertMilkPrintSetting(milkSaleBillPrintSettingEntity: MilkSaleBillPrintSettingEntity)

    @Query("Select * from MilkSaleBillPrintSettingEntity")
    fun getAllMilkSaleBillPrintSettings() : List<MilkSaleBillPrintSettingEntity>

    @Query("delete from MilkSaleBillPrintSettingEntity")
    fun deleteAllMilkSaleSetting()

}