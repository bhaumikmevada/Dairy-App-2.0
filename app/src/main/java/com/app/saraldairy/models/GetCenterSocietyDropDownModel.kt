package com.app.saraldairy.models

data class GetCenterSocietyDropDownModel(
    val `data`: Data,
    val issuccessful: Boolean,
    val message: String
){
    data class Data(
        val banks: List<Bank>,
        val centers: List<Center>,
        val countries: List<Country>,
        val districts: List<District>,
        val mccs: List<Mcc>,
        val plants: List<Plant>,
        val routes: List<Routes>,
        val states: List<State>,
        val subDistricts: List<SubDistrict>
    ){
        data class Bank(
            val Bank: String,
            val BankId: Int
        )
        data class Center(
            val Center: String,
            val CenterId: Int
        )
        data class Country(
            val Country: String,
            val CountryId: Int
        )
        data class District(
            val CountryId: Int,
            val District: String,
            val DistrictId: Int,
            val StateId: Int
        )
        data class Mcc(
            val MCC: String,
            val MCCId: Int
        )
        data class Plant(
            val Plant: String,
            val PlantId: Int
        )
        data class Routes(
            val Route: String,
            val RouteId: Int
        )
        data class State(
            val CountryId: Int,
            val State: String,
            val StateId: Int
        )
        data class SubDistrict(
            val DistrictId: Int,
            val SubDistrict: String,
            val SubDistrictId: Int
        )
    }
}