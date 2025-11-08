package com.app.saraldairy.models

data class DownloadSettingsModel(
    val `data`: Data,
    val issuccessful: Boolean,
    val message: String
){
    data class Data(
        val collectionSetting: List<CollectionSetting>,
        val invoicePrintSetting: List<InvoicePrintSetting>,
        val machineSettings: List<MachineSetting>,
        val milkSaleBillPrintSetting: List<MilkSaleBillPrintSetting>,
        val paymentRegisterSetting: List<PaymentRegisterSetting>,
        val properties: List<Property>,
        val settings: List<Setting>
    ){
        data class CollectionSetting(
            val AllowCenterLogo: Boolean,
            val AllowNumberInLanguage: Boolean,
            val CDate: String,
            val CUserId: Int,
            val CollectionSetting: String,
            val MDate: String,
            val MUserId: Int,
            val Notes: String,
            val PrintFormat: String,
            val PrintLanguage: Int,
            val ReceiptPrinting: String,
            val SDId: Int
        )

        data class InvoicePrintSetting(
            val AllowAverageInvoice: Boolean,
            val AllowCowBuffaloSeprate: Boolean,
            val AllowFeedDetails: Boolean,
            val AllowNumberOfLanguage: Boolean,
            val AllowRateColumn: Boolean,
            val CDate: String,
            val CUserId: Int,
            val InvoiceAutomatic: String,
            val InvoiceFormat: String,
            val InvoiceItem: Int,
            val InvoicePrinter: Int,
            val Language: Int,
            val MDate: String,
            val MUserId: Int,
            val Notes: String,
            val SDId: Int
        )

        data class MachineSetting(
            val AutoInput: Boolean,
            val Bluetooth: String,
            val CDateTime: String,
            val CId: Int,
            val CompanyId: Int,
            val DisplayData: String,
            val LineEnding: String,
            val MDateTime: String,
            val MId: Int,
            val MachineId: Int,
            val MachineSettingId: Int,
            val MachineTypeId: Int,
            val PrinterFormat: String,
            val SDID: Int,
            val ThermalPrinterType: String
        )

        data class MilkSaleBillPrintSetting(
            val AllowNumberOfLanguage: Boolean,
            val CDate: String,
            val CUserId: Int,
            val Language: Int,
            val MDate: String,
            val MUserId: Int,
            val MilkSaleFormat: String,
            val Notes: String,
            val Printer: Int,
            val SDId: Int
        )

        data class PaymentRegisterSetting(
            val AllowSingleColumn: Boolean,
            val CDate: String,
            val CUserId: Int,
            val MDate: String,
            val MUserId: Int,
            val Notes: String,
            val PrintFormat: String,
            val SDId: Int,
            val ZeroAmountColumn: Boolean
        )

        data class Property(
            val Property: String,
            val PropertyId: Int,
            val PropertyType: String
        )

        data class Setting(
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
            val CDate: String,
            val CLRFormat: Int,
            val CUserId: Int,
            val CenterLogo: String,
            val CenterNameSMS: String,
            val CollectionInput: Int,
            val CollectionShift: Int,
            val CollectionType: Int,
            val ContactNumber: String,
            val ContactPerson: String,
            val EveningEndTime: String,
            val EveningShiftRateChart: Double,
            val EveningStartTime: String,
            val FarmerWiseRate: Int,
            val FatFormat: Int,
            val MDate: String,
            val MUserId: Int,
            val MilkType: Int,
            val MorningEndTime: String,
            val MorningShiftRateChart: Double,
            val MorningStartTime: String,
            val PaymentPeriodId: Int,
            val SDId: Int,
            val SMSType: String,
            val SNFFormat: Int,
            val SendSMS: String,
            val SettingId: Int,
            val ShowPreviousCollection: Int,
            val WeighingScaleFormat: Int
        )


    }
}