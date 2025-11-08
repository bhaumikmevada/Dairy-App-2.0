package com.app.saraldairy.database.dao.settings

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.app.saraldairy.database.entities.settings.MachineSettingsEntity

@Dao
interface MachineSettingDao {

    @Insert
    suspend fun insertMachineSetting(machineSettingsEntity: MachineSettingsEntity)

    @Query("select * from MachineSettingsEntity")
    fun getAllMachineSetting() : List<MachineSettingsEntity>

    @Query("delete from MachineSettingsEntity")
    fun deleteAllMachineSetting()
}