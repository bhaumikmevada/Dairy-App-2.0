package com.app.saraldairy.database.dao.settings

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.app.saraldairy.database.entities.settings.SettingsEntity

@Dao
interface SettingsDao {

    @Insert
    suspend fun insertSettings(settingsEntity: SettingsEntity)

    @Query("DELETE FROM SettingsEntity")
    fun deleteAllSettings()

    @Query("Select * from SettingsEntity where SDId = :SdId")
    fun getAllSettings(SdId: String) : List<SettingsEntity>

    @Query("UPDATE SettingsEntity SET CollectionType = :newType And " +
            "CollectionTypeName = :collectionTypeName WHERE SDId = :SdId")
    fun updateCollectionType(SdId: String, newType: String,collectionTypeName : String)

    @Query("UPDATE SettingsEntity SET MilkType = :newType AND MilkTypeName = :milkTypeName WHERE SDId = :SdId")
    fun updateCollectionMilkType(SdId: String, newType: String,milkTypeName : String)

    @Query("UPDATE SettingsEntity SET AllowOfflineCollection = :offlineCollection WHERE SDId = :SdId")
    fun updateOfflineCollection(SdId: String, offlineCollection: String)

}