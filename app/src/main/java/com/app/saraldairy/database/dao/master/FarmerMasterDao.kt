package com.app.saraldairy.database.dao.master

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.app.saraldairy.database.entities.master.FarmerMasterEntity

@Dao
interface FarmerMasterDao {

    @Insert
    suspend fun insertFarmer(farmerMasterEntity: FarmerMasterEntity)

    @Query("delete from FarmerMasterEntity")
    fun deleteAllFarmer()

    @Query("delete from FarmerMasterEntity where id = :id")
    fun deleteFarmerById(id : String)

    @Query("select * from FarmerMasterEntity")
    fun getAllFarmers() : List<FarmerMasterEntity>

    @Query("select * from FarmerMasterEntity where farmerCode = :code")
    fun getFarmerByCode(code : String) : FarmerMasterEntity


}