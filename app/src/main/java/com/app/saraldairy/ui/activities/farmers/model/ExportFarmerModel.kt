package com.app.saraldairy.ui.activities.farmers.model

data class ExportFarmerModel(
    val `data`: List<Data>,
    val issuccessful: Boolean,
    val message: String
){
    data class Data(
        val AccountNumber: String,
        val BankBranch: String,
        val BankName: String,
        val Code: String,
        val IFSCCode: String,
        val Milk: String,
        val Mobile: String,
        val Name: String,
        val NameEnglish: String
    )
}