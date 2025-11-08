package com.app.saraldairy.models

import java.io.Serializable

data class UserDropDownModel(
    val `data`: UserDropDownData,
    val issuccessful: Boolean,
    val message: String
){
    data class UserDropDownData(
        val banks: List<Bank>,
        val collectionShift: List<CollectionShift>,
        val collectionType: List<CollectionType>,
        val countries: List<Country>,
        val districts: List<District>,
        val subDistricts: List<SubDistricts>,
        val milkType: List<MilkType>,
        val paymentMethod: List<PaymentMethod>,
        val states: List<State>
    ){

        data class Bank(
            val Bank: String,
            val BankId: Int
        )

        data class CollectionShift(
            val CollectionShift: String,
            val ShiftId: Int
        ) : Serializable

        data class CollectionType(
            val CollectionType: String,
            val TypeId: Int
        ) : Serializable

        data class Country(
            val Country: String,
            val CountryId: Int
        ) : Serializable

        data class District(
            val CountryId: Int,
            val District: String,
            val DistrictId: Int,
            val StateId: Int
        )

        data class SubDistricts(
            val SubDistrictId: Int,
            val SubDistrict: String,
            val DistrictId: Int,
        )

        data class MilkType(
            val MilkType: String,
            val MilkTypeId: Int
        ) : Serializable

        data class PaymentMethod(
            val MethodId: Int,
            val PaymentMethod: String
        ) : Serializable

        data class State(
            val CountryId: Int,
            val State: String,
            val StateId: Int
        )
    }
}