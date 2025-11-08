package com.app.saraldairy.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.app.saraldairy.database.entities.MenuRightEntity

@Dao
interface MenuRightsDao {

    @Insert
    suspend fun insertMenuRights(menuRightEntity: MenuRightEntity)

    @Query("delete from MenuRightEntity")
    fun deleteAllMenuRights()

    @Query("Select Abbreviation from MenuRightEntity where Menu = :menu And IsPermission = 1")
    fun getMenuRights(menu:String) : String

}