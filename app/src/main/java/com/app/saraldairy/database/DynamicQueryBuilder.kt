package com.app.saraldairy.database

import androidx.sqlite.db.SimpleSQLiteQuery
import androidx.sqlite.db.SupportSQLiteQuery
import com.app.saraldairy.DairyApp

//fun buildMatchExistsQuery(
//    downloadColumn:String,
//    collectionColumn:String
//) : SupportSQLiteQuery {
//
//    val allowedColumns = listOf("id", "collectionId", "name")
//    require(downloadColumn in allowedColumns) { "Invalid download column" }
//    require(collectionColumn in allowedColumns) { "Invalid collection column" }
//
//    val query = """
//        SELECT EXISTS(
//            SELECT 1
//            FROM DownloadCollectionSettingEntity d
//            JOIN CollectionSettingEntity c
//            ON d.$downloadColumn = c.$collectionColumn
//            LIMIT 1
//        )
//    """.trimIndent()
//
//    return SimpleSQLiteQuery(query)
//
//}

fun hasMatchingSettings(downloadCol: String, collectionCol: String): Boolean {
    val query = buildMatchExistsQuery(downloadCol, collectionCol)
    return DairyApp.appDatabase.downloadSettingsDao().isMatchingRecordExists(query)
}

private fun buildMatchExistsQuery(
    downloadColumn: String,
    collectionColumn: String
): SupportSQLiteQuery {
    val allowedColumns = listOf("collectionType")
    require(downloadColumn in allowedColumns)
    require(collectionColumn in allowedColumns)

    val query = """
            SELECT EXISTS(
                SELECT 1 
                FROM DownloadSettingsEntity d
                JOIN SettingsEntity c 
                ON d.$downloadColumn = c.$collectionColumn
                LIMIT 1
            )
        """.trimIndent()

    return SimpleSQLiteQuery(query)
}