package com.app.saraldairy.database.dao.master

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.app.saraldairy.database.entities.master.CollectionMasterEntity

@Dao
interface CollectionMasterDao {

    @Insert
    suspend fun insertCollection(collectionMasterEntity: CollectionMasterEntity)

    @Query("delete from CollectionMasterEntity")
    fun deleteAllCollection()

    @Query("delete from CollectionMasterEntity where id = :id")
    fun deleteCollectionById(id : String)

    @Query("select * from CollectionMasterEntity")
    fun getAllCollections() : List<CollectionMasterEntity>

    @Query("select * from CollectionMasterEntity where id = :id")
    fun getCollectionById(id : String) : CollectionMasterEntity


}