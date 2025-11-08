package com.app.saraldairy.ui.activities.collections.model

import android.os.Parcel
import android.os.Parcelable
import kotlinx.parcelize.Parceler
import kotlinx.parcelize.Parcelize

@Parcelize
data class GetFarmerListCollectionModel(
    val `data`: List<Data>,
    val issuccessful: Boolean,
    val message: String
) : Parcelable {

    @Parcelize
    data class Data(
        val Farmer: String,
        val FarmerCode: String,
        val FarmerId: Int,
        val MobileNumber : String
    ) : Parcelable {
        constructor(parcel: Parcel) : this(
            parcel.readString().toString(),
            parcel.readString().toString(),
            parcel.readInt(),
            parcel.readString().toString()
        ) {
        }

        companion object : Parceler<Data> {

            override fun Data.write(parcel: Parcel, flags: Int) {
                parcel.writeString(Farmer)
                parcel.writeString(FarmerCode)
                parcel.writeInt(FarmerId)
                parcel.writeString(MobileNumber)
            }

            override fun create(parcel: Parcel): Data {
                return Data(parcel)
            }
        }
    }
}