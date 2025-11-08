package com.app.saraldairy.ui.activities.farmers.model

data class ImportFarmerModel(
    val `data`: List<Data>,
    val issuccessful: Boolean,
    val message: String
){
    data class Data(
        val BankAccount: String,
        val BankBranch: String,
        val BankIFSC: String,
        val BankId: Int,
        val BankName: String,
        val ErrorMessage: String,
        val FarmerName: String,
        val FarmerName_otherLanguage: String,
        val FarmerNumber: String,
        val FirstName: String,
        val InsertMode: String,
        val LastName: String,
        val MilkTypeId: Int,
        val Mobile: String
    )
}