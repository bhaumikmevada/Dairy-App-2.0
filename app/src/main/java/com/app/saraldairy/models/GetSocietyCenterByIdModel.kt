package com.app.saraldairy.models

import android.os.Parcel
import android.os.Parcelable
import java.io.Serializable

data class GetSocietyCenterByIdModel(
    val `data`: Data,
    val issuccessful: Boolean,
    val message: String
){
    data class Data(
        val AadharNo: String,
        val AccountName: String,
        val AccountNo: String,
        val Address: String,
        val BankId: Int,
        val CenterId: Int,
        val CollectionType: String,
        val CompanyId: Int,
        val ContactNo: String,
        val ContactPerson: String,
        val CountryId: Int,
        val DistrictId: Int,
        val HamletId: Int,
        val IFSC: String,
        val IsActive: Boolean,
        val MobileNo: String,
        val OtherCode: String,
        val PANNo: String,
        val RouteId: Int,
        val Society: String,
        val SocietyId: Int,
        val StateId: Int,
        val SubDistrictId: Int,
        val VillageId: Int
    ) : Serializable

}