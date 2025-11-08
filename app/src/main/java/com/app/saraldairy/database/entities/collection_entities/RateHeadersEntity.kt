package com.app.saraldairy.database.entities.collection_entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class RateHeadersEntity(
    @PrimaryKey(autoGenerate = true) val id : Int = 0,
    val rateId : String,
    val description : String,
    val cId : String,
    val cDate : String,
)
