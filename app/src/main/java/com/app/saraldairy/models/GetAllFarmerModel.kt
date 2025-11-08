package com.app.saraldairy.models

import android.os.Parcel
import android.os.Parcelable

data class GetAllFarmerModel(
    val `data`: Data,
    val issuccessful: Boolean,
    val message: String
){
    data class Data(
        val farmersList : List<FarmersList>,
        val farmersCount : FarmerCount
    ){
        data class FarmersList(
            val AccountNo: String,
            val Bank: String,
            val BankBranch: String,
            val CompanyId: Int,
            val FarmerCode: String,
            val FarmerId: Int,
            val FirstName: String,
            val IFSCCode: String,
            val LastName: String,
            val MilkType: String,
            val MobileNumber: String,
            var isSelected : Boolean = false
        ) : Parcelable {
            constructor(parcel: Parcel) : this(
                parcel.readString().toString(),
                parcel.readString().toString(),
                parcel.readString().toString(),
                parcel.readInt().toInt(),
                parcel.readString().toString(),
                parcel.readInt(),
                parcel.readString().toString(),
                parcel.readString().toString(),
                parcel.readString().toString(),
                parcel.readString().toString(),
                parcel.readString().toString(),
                parcel.readByte() != 0.toByte()
            ) {
            }

            override fun writeToParcel(parcel: Parcel, flags: Int) {
                parcel.writeString(AccountNo)
                parcel.writeString(Bank)
                parcel.writeString(BankBranch)
                parcel.writeInt(CompanyId)
                parcel.writeString(FarmerCode)
                parcel.writeInt(FarmerId)
                parcel.writeString(FirstName)
                parcel.writeString(IFSCCode)
                parcel.writeString(LastName)
                parcel.writeString(MilkType)
                parcel.writeString(MobileNumber)
                parcel.writeByte(if (isSelected) 1 else 0)
            }

            override fun describeContents(): Int {
                return 0
            }

            companion object CREATOR : Parcelable.Creator<FarmersList> {
                override fun createFromParcel(parcel: Parcel): FarmersList {
                    return FarmersList(parcel)
                }

                override fun newArray(size: Int): Array<FarmersList?> {
                    return arrayOfNulls(size)
                }
            }
        }

        data class FarmerCount(
            val TotalFarmer : Int,
            val CountActiveFarmer : Int,
            val CountInActiveFarmer : Int
        )

    }
}