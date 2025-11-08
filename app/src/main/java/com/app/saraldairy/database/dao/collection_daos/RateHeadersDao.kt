package com.app.saraldairy.database.dao.collection_daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.app.saraldairy.database.entities.collection_entities.RateHeadersEntity

@Dao
interface RateHeadersDao {

    @Insert
    fun insertRateHeaders(rateHeadersEntity: List<RateHeadersEntity>) : List<Long>

    @Query("DELETE FROM RateHeadersEntity")
    fun deleteAllRateHeaders()

    @Query("Select * from RateHeadersEntity")
    fun getAllRateHeaders(): List<RateHeadersEntity>

}