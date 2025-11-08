package com.app.saraldairy.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class MenuRightEntity(
    @PrimaryKey(autoGenerate = true) val id : Int = 0,
    val MenuId: String,
    val Menu : String,
    val ModuleRights : String,
    val Abbreviation : String,
    val IsPermission : String,
)
