package com.app.saraldairy.database.dao.collection_daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.app.saraldairy.database.entities.collection_entities.RateDetailsEntity
import com.app.saraldairy.database.entities.collection_entities.RateTypesEntity

@Dao
interface RateTypesDao {

    @Insert
    fun insertAllRateTypes(collectionRateChart: List<RateTypesEntity>) : List<Long>

    @Query("DELETE FROM RateTypesEntity")
    fun deleteAllRateTypes()

    @Query("Select * from RateTypesEntity")
    fun getAllRateTypes(): List<RateTypesEntity>

    @Query("Update RateTypesEntity set isDelete = 1 where rateId == :rateId")
    fun updateRateType(rateId : String)

}