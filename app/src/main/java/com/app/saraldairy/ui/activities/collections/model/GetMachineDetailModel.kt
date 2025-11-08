package com.app.saraldairy.ui.activities.collections.model


import kotlinx.parcelize.Parcelize
import android.os.Parcelable

@Parcelize
data class GetMachineDetailModel(
    val `data`: List<Data>,
    val issuccessful: Boolean,
    val message: String
) : Parcelable{

    @Parcelize
    data class Data(
        val AutoInput: Boolean,
        val AllowReceiptPrinter: Boolean,
        val AllowRemoteDisplay: Boolean,
        val Bluetooth: String,
        val DisplayData: String,
        val ThermalPrinterType: String,
        val PrinterFormat: String,
        val MachineSettingId: Int,
        val MachineTypeId: Int,
        val MachineId: Int,
    ) : Parcelable

}