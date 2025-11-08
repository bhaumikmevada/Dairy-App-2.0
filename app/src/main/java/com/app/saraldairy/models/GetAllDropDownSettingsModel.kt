package com.app.saraldairy.models

import java.io.Serial
import java.io.Serializable


data class GetAllDropDownSettingsModel(
    val `data`: Data,
    val issuccessful: Boolean,
    val message: String
){
    data class Data(
        val clrFormats: List<ClrFormat>,
        val collectionShifts: List<CollectionShift>,
        val collectionTypes: List<CollectionType>,
        val collectionInput: List<CollectionInput>,
        val farmerWiseRates: List<FarmerWiseRate>,
        val fatFormats: List<FatFormat>,
        val invoiceColumns: List<InvoiceColumn>,
        val invoiceItem: List<InvoiceItem>,
        val milkTypes: List<MilkType>,
        val paymentMethods: List<PaymentMethod>,
        val previousCollections: List<PreviousCollection>,
        val printLanguages: List<PrintLanguage>,
        val receiptPrintings: List<ReceiptPrinting>,
        val sendSMSFor: List<SendSMSFor>,
        val smsTypes: List<SmsType>,
        val snfFormats: List<SnfFormat>,
        val weighingScales: List<WeighingScale>,
        val printerType: List<PrinterType>
    ){
        data class ClrFormat(
            val CLRFormat: String,
            val CLRFormatId: Int,
            var isSelected : Boolean = false
        ) : Serializable

        data class CollectionShift(
            val CollectionShift: String,
            val CollectionShiftId: Int,
            var isSelected : Boolean = false
        ) : Serializable

        data class CollectionInput(
            val CollectionInputId: Int,
            val CollectionInputType: String,
            var isSelected : Boolean = false
        ): Serializable

        data class CollectionType(
            val CollectionType: String,
            val CollectionTypeId: Int,
            var isSelected : Boolean = false
        ) : Serializable

        data class FarmerWiseRate(
            val FarmerWiseRate: String,
            val FarmerWiseRateId: Int,
            var isSelected : Boolean = false
        ) : Serializable

        data class FatFormat(
            val FATFormat: String,
            val FATFormatId: Int,
            var isSelected : Boolean = false
        ) : Serializable

        data class InvoiceColumn(
            val InvoiceColumns: String,
            val InvoiceColumnsId: Int,
            var isSelected : Boolean = false
        ) : Serializable

        data class MilkType(
            val MilkType: String,
            val MilkTypeId: Int,
            var isSelected : Boolean = false
        ) : Serializable

        data class PaymentMethod(
            val PaymentMethod: String,
            val PaymentMethodId: Int,
            var isSelected : Boolean = false
        ) : Serializable

        data class PreviousCollection(
            val PreviousCollection: String,
            val PreviousCollectionId: Int,
            var isSelected : Boolean = false
        ) : Serializable

        data class PrintLanguage(
            val PrintLanguage: String,
            val PrintLanguageId: Int,
            var isSelected : Boolean = false
        ) : Serializable

        data class ReceiptPrinting(
            val CollectionShift: String,
            val CollectionShiftId: Int,
            var isSelected : Boolean = false
        ) : Serializable

        data class SendSMSFor(
            val SendSMS: String,
            val SendSMSId: Int,
            var isSelected : Boolean = false
        ) : Serializable

        data class SmsType(
            val SMSType: String,
            val SMSTypeId: Int,
            var isSelected : Boolean = false
        ) : Serializable

        data class SnfFormat(
            val SNFFormat: String,
            val SNFFormatId: Int,
            var isSelected : Boolean = false
        ) : Serializable

        data class WeighingScale(
            val WeighingScale: String,
            val WeighingScaleId: Int,
            var isSelected : Boolean = false
        ) : Serializable

        data class PrinterType(
            val PrinterType: String,
            val PrinterTypeId: Int,
            var isSelected : Boolean = false
        ) : Serializable

        data class InvoiceItem(
            val InvoiceItem: String,
            val InvoiceItemId: Int,
            var isSelected : Boolean = false
        ) : Serializable
    }
}