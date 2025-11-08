package com.app.saraldairy.models

import android.os.Parcel
import android.os.Parcelable

data class GetSettingsModel(
    val `data`: Data,
    val issuccessful: Boolean,
    val message: String
){
    data class Data(
        val collectionSetting: CollectionSetting,
        val invoicePrintSetting: InvoicePrintSetting,
        val milkSaleBillPrintSetting: MilkSaleBillPrintSetting,
        val paymentRegisterSetting: PaymentRegisterSetting,
        val usersList: List<UserList>,
        val settings: Settings?,
    ){
        data class Settings(
            val AllowBankDetails: Boolean,
            val AllowComputerLogin: Boolean,
            val AllowFarmerSMSLinkInAPP: Boolean,
            val AllowHideCollectionRate: Boolean,
            val AllowOfflineCollection: Boolean,
            val AllowRateChartSettings: Boolean,
            val AllowShowAdvanceloanIntresetRate: Boolean,
            val AllowShowCollectionAfterInovice: Boolean,
            val AllowShowCollectionAfterShift: Boolean,
            val AllowShowRateChart: Boolean,
            val AllowTotalInCollectionSMS: Boolean,
            val BillingPeriod: Int,
            val BillingPeriodName: String,
            val CLRFormat: Int,
            val CLRFormatName: String,
            val CenterLogo: String,
            val CenterNameSMS: String,
            val CollectionInput: Int,
            val CollectionInputName: String,
            val CollectionShift: Int,
            val CollectionShiftName: String,
            val CollectionType: Int,
            val CollectionTypeName: String,
            val ContactNumber: String,
            val ContactPerson: String,
            val EveningEndTime: String,
            val EveningShiftRateChart: Double,
            val EveningStartTime: String,
            val FarmerWiseRate: Int,
            val FarmerWiseRateName: String,
            val FatFormat: Int,
            val FatFormatName: String,
            val MilkType: Int,
            val MilkTypeName: String,
            val MorningEndTime: String,
            val MorningShiftRateChart: Double,
            val MorningStartTime: String,
            val PaymentPeriodId: Int,
            val PaymentPeriodName: String,
            val SMSType: String,
            val SMSTypeName: String,
            val SNFFormat: Int,
            val SNFFormatName: String,
            val SendSMS: String,
            val SendSMSName: String,
            val ShowPreviousCollection: Int,
            val ShowPreviousCollectionName: String,
            val WeighingScaleFormat: Int,
            val WeighingScaleFormatName: String
        )

        data class CollectionSetting(
            val AllowCenterLogo: Boolean,
            val AllowNumberInLanguage: Boolean,
            val PrintFormat: String,
            val PrintLanguage: Int,
            val PrintLanguageName: String,
            val ReceiptPrinting: String,
            val Notes: String,
            val SDId: Int
        ) : Parcelable {
            constructor(parcel: Parcel) : this(
                parcel.readByte() != 0.toByte(),
                parcel.readByte() != 0.toByte(),
                parcel.readString().toString(),
                parcel.readInt(),
                parcel.readString().toString(),
                parcel.readString().toString(),
                parcel.readString().toString(),
                parcel.readInt()
            ) {
            }

            override fun writeToParcel(parcel: Parcel, flags: Int) {
                parcel.writeByte(if (AllowCenterLogo) 1 else 0)
                parcel.writeByte(if (AllowNumberInLanguage) 1 else 0)
                parcel.writeString(PrintFormat)
                parcel.writeString(PrintLanguageName)
                parcel.writeInt(PrintLanguage)
                parcel.writeString(ReceiptPrinting)
                parcel.writeString(Notes)
                parcel.writeInt(SDId)
            }

            override fun describeContents(): Int {
                return 0
            }

            companion object CREATOR : Parcelable.Creator<CollectionSetting> {
                override fun createFromParcel(parcel: Parcel): CollectionSetting {
                    return CollectionSetting(parcel)
                }

                override fun newArray(size: Int): Array<CollectionSetting?> {
                    return arrayOfNulls(size)
                }
            }
        }

        data class InvoicePrintSetting(
            val AllowAverageInvoice: Boolean,
            val AllowCowBuffaloSeprate: Boolean,
            val AllowFeedDetails: Boolean,
            val AllowNumberOfLanguage: Boolean,
            val AllowRateColumn: Boolean,
            var InvoiceAutomatic: String,
            var InvoiceAutomaticName: String,
            val InvoiceFormat: String,
            val InvoiceItem: Int,
            val InvoicePrinter: Int,
            val InvoicePrinterName: String,
            val Notes: String,
            val Language: Int,
            val SDId: Int
        ) : Parcelable {
            constructor(parcel: Parcel) : this(
                parcel.readByte() != 0.toByte(),
                parcel.readByte() != 0.toByte(),
                parcel.readByte() != 0.toByte(),
                parcel.readByte() != 0.toByte(),
                parcel.readByte() != 0.toByte(),
                parcel.readString().toString(),
                parcel.readString().toString(),
                parcel.readString().toString(),
                parcel.readInt(),
                parcel.readInt(),
                parcel.readString().toString(),
                parcel.readString().toString(),
                parcel.readInt(),
                parcel.readInt()
            ) {
            }

            override fun writeToParcel(parcel: Parcel, flags: Int) {
                parcel.writeByte(if (AllowAverageInvoice) 1 else 0)
                parcel.writeByte(if (AllowCowBuffaloSeprate) 1 else 0)
                parcel.writeByte(if (AllowFeedDetails) 1 else 0)
                parcel.writeByte(if (AllowNumberOfLanguage) 1 else 0)
                parcel.writeByte(if (AllowRateColumn) 1 else 0)
                parcel.writeString(InvoiceAutomatic)
                parcel.writeString(InvoiceAutomaticName)
                parcel.writeString(InvoiceFormat)
                parcel.writeInt(InvoiceItem)
                parcel.writeInt(InvoicePrinter)
                parcel.writeString(InvoicePrinterName)
                parcel.writeString(Notes)
                parcel.writeInt(Language)
                parcel.writeInt(SDId)
            }

            override fun describeContents(): Int {
                return 0
            }

            companion object CREATOR : Parcelable.Creator<InvoicePrintSetting> {
                override fun createFromParcel(parcel: Parcel): InvoicePrintSetting {
                    return InvoicePrintSetting(parcel)
                }

                override fun newArray(size: Int): Array<InvoicePrintSetting?> {
                    return arrayOfNulls(size)
                }
            }
        }

        data class MilkSaleBillPrintSetting(
            val AllowNumberOfLanguage: Boolean,
            val Language: Int,
            val MilkSaleFormat: String,
            val Printer: Int,
            val PrinterName: String,
            val Notes: String,
            val SDId: Int
        ) : Parcelable {
            constructor(parcel: Parcel) : this(
                parcel.readByte() != 0.toByte(),
                parcel.readInt(),
                parcel.readString().toString(),
                parcel.readInt(),
                parcel.readString().toString(),
                parcel.readString().toString(),
                parcel.readInt()
            ) {
            }

            override fun writeToParcel(parcel: Parcel, flags: Int) {
                parcel.writeByte(if (AllowNumberOfLanguage) 1 else 0)
                parcel.writeInt(Language)
                parcel.writeString(MilkSaleFormat)
                parcel.writeInt(Printer)
                parcel.writeString(PrinterName)
                parcel.writeString(Notes)
                parcel.writeInt(SDId)
            }

            override fun describeContents(): Int {
                return 0
            }

            companion object CREATOR : Parcelable.Creator<MilkSaleBillPrintSetting> {
                override fun createFromParcel(parcel: Parcel): MilkSaleBillPrintSetting {
                    return MilkSaleBillPrintSetting(parcel)
                }

                override fun newArray(size: Int): Array<MilkSaleBillPrintSetting?> {
                    return arrayOfNulls(size)
                }
            }
        }

        data class PaymentRegisterSetting(
            val AllowSingleColumn: Boolean,
            val PrintFormat: String,
            val SDId: Int,
            val ZeroAmountColumn: Boolean
        ) : Parcelable {
            constructor(parcel: Parcel) : this(
                parcel.readByte() != 0.toByte(),
                parcel.readString().toString(),
                parcel.readInt(),
                parcel.readByte() != 0.toByte()
            ) {
            }

            override fun writeToParcel(parcel: Parcel, flags: Int) {
                parcel.writeByte(if (AllowSingleColumn) 1 else 0)
                parcel.writeString(PrintFormat)
                parcel.writeInt(SDId)
                parcel.writeByte(if (ZeroAmountColumn) 1 else 0)
            }

            override fun describeContents(): Int {
                return 0
            }

            companion object CREATOR : Parcelable.Creator<PaymentRegisterSetting> {
                override fun createFromParcel(parcel: Parcel): PaymentRegisterSetting {
                    return PaymentRegisterSetting(parcel)
                }

                override fun newArray(size: Int): Array<PaymentRegisterSetting?> {
                    return arrayOfNulls(size)
                }
            }
        }

        data class UserList(
            val FullName : String,
            val Role : String,
            val UserId : Int,
            val UserName : String,
            val RoleId : String
        )

    }
}