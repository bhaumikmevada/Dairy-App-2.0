package com.app.saraldairy.database.dao.download_setting

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.RawQuery
import androidx.sqlite.db.SupportSQLiteQuery
import com.app.saraldairy.database.entities.download_settings.DownloadSettingsEntity
import com.app.saraldairy.models.DownloadSettingsModel

@Dao
interface DownloadSettingsDao {

    @Insert
    suspend fun insertDownloadSettings(downloadSettingsEntity: DownloadSettingsEntity)

    @Query("select * from DownloadSettingsEntity")
    fun getAllDownloadSettings() : List<DownloadSettingsEntity>

    @Query("delete from DownloadSettingsEntity")
    fun deleteAllDownloadSettings()

    @RawQuery
    fun getMatchedCollections(query: SupportSQLiteQuery): Boolean

    @RawQuery
    fun isMatchingRecordExists(query: SupportSQLiteQuery): Boolean

}