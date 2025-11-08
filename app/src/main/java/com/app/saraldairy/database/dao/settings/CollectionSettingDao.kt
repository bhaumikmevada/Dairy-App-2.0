package com.app.saraldairy.database.dao.settings

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.app.saraldairy.database.entities.settings.CollectionSettingEntity

@Dao
interface CollectionSettingDao {

    @Insert
    suspend fun insertCollectionSetting(collectionSettingEntity: CollectionSettingEntity)

    @Query("select * from CollectionSettingEntity")
    fun getAllCollectionSetting() : List<CollectionSettingEntity>

    @Query("DELETE FROM CollectionSettingEntity")
    fun deleteAllCollectionSettings()

    @Query("select PrintFormat from CollectionSettingEntity where SDId = :sdId")
    fun getPrintFormat(sdId:String) : String
}