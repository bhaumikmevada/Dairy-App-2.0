package com.app.saraldairy.database.dao.collection_daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.app.saraldairy.database.entities.collection_entities.RateMappingEntity

@Dao
interface RateMappingDao {

    @Insert
    fun insertAllRateMapping(collectionRateChart: List<RateMappingEntity>) : List<Long>

    @Query("DELETE FROM RateMappingEntity")
    fun deleteAllRateMapping()

    @Query("Select * from RateMappingEntity")
    fun getAllRateMapping(): List<RateMappingEntity>

    @Query("select * from RateMappingEntity where rateId = :rateId")
    fun getRateMappingById(rateId: String) : List<RateMappingEntity>

    @Query("UPDATE RateMappingEntity SET isDelete = :isDelete WHERE rateId = :rateId")
    fun updateRateMapping(rateId : String,isDelete: String)

    @Query("""SELECT * FROM RateMappingEntity WHERE SDID =:sdid AND Isdelete = 0 AND catelType =:cattleType
        AND CAST(REPLACE(EffectiveDate, '-', '') || CASE WHEN EffectiveShift = 'M' THEN '1' ELSE '2' END AS INTEGER) <=
        CAST(REPLACE(:collectionDate, '-', '') || CASE WHEN:collectionShift = 'M' THEN '1' ELSE '2' END AS INTEGER)
        ORDER BY EffectiveDate DESC, EffectiveShift ASC LIMIT 1""")

    fun findRateMapping(
        sdid: String,
        cattleType: String,
        collectionDate: String,
        collectionShift: String

    ): RateMappingEntity?
}