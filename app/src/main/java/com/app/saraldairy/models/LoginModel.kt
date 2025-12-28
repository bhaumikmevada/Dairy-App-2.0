package com.app.saraldairy.models

data class LoginModel(
    val `data`: Data,
    val issuccessful: Boolean,
    val message: String,
    val token: String
){
    data class Data(
        val accessSocieties: List<AccessSociety>,
        val collectionDataAccess: CollectionDataAccess,
        val `data`: List<DataX>,
        val userRights: List<UserRight>,
        val menu : List<Menu>
    ){
        data class DataX(
            val AboutUs: String,
            val Center: String,
            val CenterId: Int,
            val Company: String,
            val CompanyAddress: String,
            val CompanyAddress2: String,
            val CompanyId: Int,
            val FirtstName: String,
            val IsSuperAdmin: Int,
            val LastName: String,
            val MCCId: Int,
            val PlantId: Int,
            val Policy: String,
            val Refund: String,
            val SDId: Int,
            val Shipping: String,
            val State: String,
            val StateId: Int,
            val SubscriptionEndDate: String,
            val SubscriptionMessage: String,
            val TermsCondition: String,
            val UserId: Int,
            val UserName: String,
            val IsOTPVerified : String
        )

        data class UserRight(
            val ModuleRights: String
        )

        data class CollectionDataAccess(
            val AccessId: Int,
            val DataAccess: String,
            val FromDate: String,
            val ToDate: String
        )

        data class AccessSociety(
            val Society: String,
            val SocietyId: Int,
            val SubscriptionMessage: String,
            val SubscriptionEndDate: String,
            val SocietyCode: String,
            val District: String,
            val SubDistrict: String,
            val Village: String,
            val State: String,

        )

        data class Menu(
            val MenuId : Int,
            val Menu : String,
            val ModuleRights : String,
            val Abbreviation : String,
            val IsPermission : Int,
        )
    }
}