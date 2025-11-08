package com.app.saraldairy.models

data class GetFarmerByIdModel(
    val `data`: Data,
    val issuccessful: Boolean,
    val message: String
){
    data class Data(
        val AccountNo: String,
        val BankBranch: String,
        val BankId: Int,
        val CompanyId: Int,
        val FarmerCode: String,
        val FarmerId: Int,
        val FirstName: String,
        val IFSCCode: String,
        val LastName: String,
        val MilkTypeId: Int,
        val MobileNumber: String,
        val SDId: Int,
        val IsActive: Boolean
    )
}