package com.app.saraldairy.ui.activities.farmers.model

data class RequestImportFarmerModel(

    val farmerImports: List<ImportFarmerDetail>,
    val CompanyId: String,
    val userId: String,
    val sdid: String,

)

data class ImportFarmerDetail(
    val code : String,
//    val name : String,
    val firstName : String,
    val lastName : String,
    val societyCode : String,
    val society : String,
    val nameEnglish : String,
    var mobile : String,
    var milk : String,
    var bankName : String,
    var ifscCode : String,
    var accountNumber : String,
    var branch : String,
    var status : String,
    var dateAdded : String,
)

