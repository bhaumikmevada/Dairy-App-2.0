package com.app.saraldairy.models

data class SearchableSpinnerModel(
    val name:String,
    val id : Int = 0

){
    override fun toString(): String {
        return name
    }

}
