package com.app.saraldairy.database.dao.download_setting

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.RawQuery
import androidx.sqlite.db.SupportSQLiteQuery
import com.app.saraldairy.database.entities.download_settings.DownloadCollectionSettingEntity

@Dao
interface DownloadCollectionSettingDao {

    @Insert
    suspend fun insertCollectionSetting(downloadCollectionSettingEntity: DownloadCollectionSettingEntity)

    @Query("select * from DownloadCollectionSettingEntity")
    fun getAllDownloadCollectionSetting() : List<DownloadCollectionSettingEntity>

    @Query("delete from DownloadCollectionSettingEntity")
    fun deleteAllDownloadCollectionSetting()

//    @Query("""
//        SELECT EXISTS (
//            SELECT 1
//            FROM collectionsettingentity t1
//            INNER JOIN downloadcollectionsettingentity t2 ON
//                t1.fieldName1 = t2.fieldName1 OR
//                t1.fieldName2 = t2.fieldName2 OR
//                t1.fieldName3 = t2.fieldName3
//            WHERE
//                t1.fieldName1 = :inputParam OR
//                t1.fieldName2 = :inputParam OR
//                t1.fieldName3 = :inputParam OR
//                t2.fieldName1 = :inputParam OR
//                t2.fieldName2 = :inputParam OR
//                t2.fieldName3 = :inputParam
//        )
//    """)
//    suspend fun hasMatchingRecords(inputParam: String): Boolean

//    @Query("PRAGMA table_info(CollectionSettingEntity)")
//    suspend fun getCollectionSettingsColumns(): List<CollectionSettingEntity>
//
//    @Query("PRAGMA table_info(DownloadCollectionSettingEntity)")
//    suspend fun getDownloadCollectionSettingColumns(): List<DownloadCollectionSettingEntity>
//
//    @Query("""
//        SELECT EXISTS (
//            SELECT 1
//            FROM collectionsettingentity t1
//            INNER JOIN downloadcollectionsettingentity t2 ON t1. = t2.fieldName2
//            WHERE t1.fieldName = :inputParam OR t2.fieldName2 = :inputParam
//        )
//    """)
//    suspend fun hasMatchingRecords(inputParam: String): Boolean
}