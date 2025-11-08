package com.app.saraldairy.ui.activities.collections.model

data class RequestImportCollectionFarmer(
    val ImportFarmerCollections: List<ImportFarmerCollections>,
    val CompanyId: String,
    val userId: String,
    val sdid: String,
)

data class ImportFarmerCollections(
    val Date: String,
    val Code: String,
    val Name : String,
    val Shift : String,
    val Milk : String,
    val Liter : String,
    val FAT : String,
    val SNF : String,
    val CLR : String,
    val Rate : String,
    val Amount : String,
    val Pouring : String
)
