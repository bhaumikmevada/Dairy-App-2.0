package com.app.saraldairy.models

data class GetFarmerDropDownModel(
    val `data`: Data,
    val issuccessful: Boolean,
    val message: String
){
    data class Data(
        val banks: List<Bank>,
        val milkTypes: List<MilkType>
    ){
        data class Bank(
            val Bank: String,
            val BankId: Int
        )

        data class MilkType(
            val MilkType: String,
            val MilkTypeId: Int
        )

    }

}