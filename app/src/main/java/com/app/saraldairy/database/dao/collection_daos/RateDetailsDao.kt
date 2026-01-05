package com.app.saraldairy.database.dao.collection_daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.app.saraldairy.database.entities.collection_entities.RateDetailsEntity
import com.app.saraldairy.models.MinMaxFatSNF

@Dao
interface RateDetailsDao {

    @Insert
    fun insertAllRateDetails(collectionRateChart: List<RateDetailsEntity>) : List<Long>

    @Query("DELETE FROM RateDetailsEntity")
    fun deleteAllRateDetails()

    @Query("Select * from RateDetailsEntity")
    fun getAllRateDetails(): List<RateDetailsEntity>

    @Query("Update RateDetailsEntity set isDelete = 1 where rateId == :rateId")
    fun updateRateDetails(rateId : String)

    @Query("""SELECT * FROM RateDetailsEntity WHERE rateTypeId = :rateCode
        AND fat = :fat
        AND snf = :snf
        AND type = :cattelType
        AND shift = :collectionShift
        LIMIT 1
    """)
    fun getRate(
        rateCode: String,
        fat: String,
        snf: String,
        cattelType: String,
        collectionShift: String
    ): RateDetailsEntity?

    @Query("SELECT * FROM RateDetailsEntity WHERE rateTypeId = :rateTypeId AND IsDelete = '0'")
    suspend fun getAllRateDetailsForType(rateTypeId: String): List<RateDetailsEntity>

//    @Query("""Select Min(Fat)MinFat,Max(FAT)MaxFat,
//    Min(SNF)MinSNF,Max(SNF) MaxSNF
//    from RateDetailsEntity  Where rateTypeId = :rateTypeId""")
//    fun getMinMaxFatSNF(rateTypeId : String) : MinMaxFatSNF?

//    @Query("""SELECT * FROM RateDetailsEntity WHERE rateTypeId = :rateCode
//        AND fat = :fat
//        AND snf = :snf
//        AND type = :cattelType
//        AND shift = :collectionShift
//        AND  LR = :clr
//        LIMIT 1
//    """)
//    fun getRate(
//        rateCode: String,
//        fat: String,
//        snf: String,
//        cattelType: String,
//        collectionShift: String,
//        clr: String,
//    ): RateDetailsEntity?

//    @Query("""SELECT * FROM RateDetailsEntity WHERE rateTypeId = :rateCode
//        AND fat = :fat
//        AND LR = :lr
//        AND type = :cattelType
//        AND shift = :collectionShift
//        LIMIT 1
//    """)
//    fun getCLRRate(
//        rateCode: String,
//        fat: String,
//        lr: String,
//        cattelType: String,
//        collectionShift: String
//    ): RateDetailsEntity?
}