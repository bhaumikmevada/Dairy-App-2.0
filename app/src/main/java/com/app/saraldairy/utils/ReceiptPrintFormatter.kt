package com.app.saraldairy.utils

import android.util.Log
import com.app.saraldairy.DairyApp
import com.app.saraldairy.ui.adapters.CollectionListAdapter
import com.app.saraldairy.utils.AppConstants.Companion.PREF_CATEL_TYPE
import com.app.saraldairy.utils.AppConstants.Companion.PREF_CENTER_NAME
import com.app.saraldairy.utils.AppConstants.Companion.PREF_COMPANY_NAME
import com.app.saraldairy.utils.AppConstants.Companion.PREF_SHIFT_TYPE
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReceiptPrintFormatter {

    private const val DEFAULT_PRINTER_WIDTH = 32
//    private const val PREF_COMPANY_NAME = "company_name"
//    private const val PREF_SHIFT_TYPE = "shift_type"
//    private const val PREF_CATEL_TYPE = "cattel_type"

    data class VisibilitySettings(
        val isFatVisible: Boolean = true,
        val isSnfVisible: Boolean = true,
        val isClrVisible: Boolean = true,
        val isLiterVisible: Boolean = true,
        val isRateVisible: Boolean = true,
        val isAmountVisible: Boolean = true,
        val isTotalLiterVisible: Boolean = true,
        val isTotalAmountVisible: Boolean = true
    )

    data class PrintData(
        val farmerName: String,
        val fat: String,
        val snf: String,
        val clr: String = "0.0",
        val rate: String,
        val liter: String,
        val amount: String,
        val shift: String? = null,
        val cattleType: String? = null,
        val dateTime: String? = null,
        val totalAmount: String? = null,
        val totalLiter: String? = null
    )

    private fun centerText(text: String, width: Int): String {
        val padding = (width - text.length).coerceAtLeast(0) / 2
        return " ".repeat(padding) + text + " ".repeat(padding)
    }

    // Helper: Get shift text
    private fun getShift(shiftType: String?): String {
        return when (shiftType) {
            "M" -> "Morning"
            "B" -> "Evening"
            else -> "Unknown"
        }
    }

    // Helper: Get cattle type
    private fun getCattleType(cattleType: String?): String {
        return when (cattleType) {
            "C" -> "COW"
            "B" -> "BUFFALO"
            else -> "UNKNOWN"
        }
    }

    private fun getVisibilitySettings(): VisibilitySettings {
        val settings = DairyApp.appDatabase.collectionSettingDao().getAllCollectionSetting()
        val collectionShift = settings.firstOrNull()?.ReceiptPrinting ?: ""

        val settingIds = collectionShift.split(",").map { it.trim() }.toSet()

        Log.d("TAG", "getVisibilitySettings : $settingIds")

        return VisibilitySettings(
            isFatVisible = "1036" in settingIds,
            isSnfVisible = "1037" in settingIds,
            isClrVisible = "1038" in settingIds,
            isLiterVisible = "1039" in settingIds,
            isRateVisible = "1040" in settingIds,
            isAmountVisible = "1041" in settingIds,
            isTotalLiterVisible = "1042" in settingIds,
            isTotalAmountVisible = "1043" in settingIds
        )
    }

    fun generatePrintFormat1Data(
        printData: PrintData,
        printerWidth: Int = DEFAULT_PRINTER_WIDTH
    ): String {
        val sb = StringBuilder()
        val visibility = getVisibilitySettings()
        val centerName = PreferenceUtils.getString(PREF_COMPANY_NAME) ?: "Unknown"
        Log.d("ReceiptPrintFormat", "generatePrintFormat1Data centerName: $centerName")

        val dateTime = printData.dateTime ?: CommonUtils.getCurrentDateTime("dd MMMM yyyy hh:mm:ss a")
        val shift = printData.shift ?: getShift(PreferenceUtils.getString(PREF_SHIFT_TYPE))
        val cattleType = printData.cattleType ?: getCattleType(PreferenceUtils.getString(PREF_CATEL_TYPE))

        sb.append(centerText(centerName, printerWidth)).append("\n")
        sb.append(centerText(dateTime, printerWidth)).append("\n")
        sb.append("-".repeat(printerWidth)).append("\n")

        sb.append(String.format("%-16s %s", shift, cattleType)).append("\n")
        sb.append("-".repeat(printerWidth)).append("\n")

        // Transliterate the Hindi name to Latin characters (English)
        val farmerName = transliterateHindiToLatin(printData.farmerName ?: "Unknown")
        sb.append("Name: $farmerName\n\n")

        if (visibility.isFatVisible) sb.append(String.format("%-16s %s\n", "FAT", printData.fat))
        if (visibility.isSnfVisible) sb.append(String.format("%-16s %s\n", "SNF", printData.snf))
        if (visibility.isClrVisible) sb.append(String.format("%-16s %s\n", "CLR", printData.clr))
        if (visibility.isRateVisible) sb.append(String.format("%-16s %s\n", "Rate", printData.rate))
        if (visibility.isAmountVisible) sb.append(String.format("%-16s %s\n", "Amount", printData.amount))
        if (visibility.isLiterVisible) sb.append(String.format("%-16s %s\n", "Liter", printData.liter))
        sb.append("-".repeat(printerWidth)).append("\n")
        if (visibility.isTotalLiterVisible) sb.append(String.format("%-16s %s\n", "Total Liter", printData.totalLiter))
        if (visibility.isTotalAmountVisible) sb.append(String.format("%-16s %s\n", "Total Amount", printData.totalAmount))

        sb.append("-".repeat(printerWidth)).append("\n")
        sb.append(centerText("=====> Thank You <=====", printerWidth)).append("\n")

        val result = sb.toString()
        Log.d("ReceiptPrintFormat", "Format 1 Output:\n$result")
        return result
    }

    // Format 2
    fun generatePrintFormat2Data(
        printData: PrintData,
        printerWidth: Int = DEFAULT_PRINTER_WIDTH
    ): String {
        val sb = StringBuilder()
        val visibility = getVisibilitySettings()
        val centerName = PreferenceUtils.getString(PREF_COMPANY_NAME) ?: "Unknown"
        val dateTime = printData.dateTime ?: CommonUtils.getCurrentDateTime("dd MMMM yyyy hh:mm:ss a")
        val shift = printData.shift ?: getShift(PreferenceUtils.getString(PREF_SHIFT_TYPE))
        val cattleType = printData.cattleType ?: getCattleType(PreferenceUtils.getString(PREF_CATEL_TYPE))

        sb.append(centerText(centerName, printerWidth)).append("\n")
        sb.append(centerText(dateTime, printerWidth)).append("\n")
//        sb.append("-".repeat(printerWidth)).append("\n")

        sb.append(String.format("%-16s %s", shift, cattleType)).append("\n")
//        sb.append("-".repeat(printerWidth)).append("\n")
        val farmerName = transliterateHindiToLatin(printData.farmerName ?: "Unknown")
        sb.append("Name: ${farmerName}\n\n")

        if (visibility.isFatVisible) sb.append(String.format("%-16s %s\n", "FAT", printData.fat))
        if (visibility.isSnfVisible) sb.append(String.format("%-16s %s\n", "SNF", printData.snf))
        if (visibility.isClrVisible) sb.append(String.format("%-16s %s\n", "CLR", printData.clr))
        if (visibility.isRateVisible) sb.append(String.format("%-16s %s\n", "Rate", printData.rate))
        if (visibility.isAmountVisible) sb.append(String.format("%-16s %s\n", "Amount", printData.amount))
        if (visibility.isLiterVisible) sb.append(String.format("%-16s %s\n", "Liter", printData.liter))
        sb.append("-".repeat(printerWidth)).append("\n")
        if (visibility.isTotalLiterVisible) sb.append(String.format("%-16s %s\n", "Total Liter", printData.totalLiter))
        if (visibility.isTotalAmountVisible) sb.append(String.format("%-16s %s\n", "Total Amount", printData.totalAmount))

//        sb.append("-".repeat(printerWidth)).append("\n")
        sb.append(centerText("=====> Thank You <=====", printerWidth)).append("\n")

        val result = sb.toString()
        Log.d("ReceiptPrintFormat", "Format 2 Output:\n$result")
        return result
    }

    // Format 3
    fun generatePrintFormat3Data(
        printData: PrintData,
        printerWidth: Int = DEFAULT_PRINTER_WIDTH
    ): String {
        val sb = StringBuilder()
        val visibility = getVisibilitySettings()
        val centerName = PreferenceUtils.getString(PREF_COMPANY_NAME) ?: "Unknown"
        val dateTime = printData.dateTime ?: CommonUtils.getCurrentDateTime("dd MMMM yyyy hh:mm:ss a")
        val shift = printData.shift ?: getShift(PreferenceUtils.getString(PREF_SHIFT_TYPE))
        val cattleType = printData.cattleType ?: getCattleType(PreferenceUtils.getString(PREF_CATEL_TYPE))

        sb.append(centerText(centerName, printerWidth)).append("\n")
        sb.append(centerText(dateTime, printerWidth)).append("\n")
        sb.append("=".repeat(printerWidth)).append("\n")

        sb.append(String.format("%-16s %s", shift, cattleType)).append("\n")
        sb.append("=".repeat(printerWidth)).append("\n")

        val farmerName = transliterateHindiToLatin(printData.farmerName ?: "Unknown")
        sb.append("Name: ${farmerName}\n\n")

        if (visibility.isFatVisible) sb.append(String.format("%-16s %s\n", "FAT", printData.fat))
        if (visibility.isSnfVisible) sb.append(String.format("%-16s %s\n", "SNF", printData.snf))
        if (visibility.isClrVisible) sb.append(String.format("%-16s %s\n", "CLR", printData.clr))
        if (visibility.isRateVisible) sb.append(String.format("%-16s %s\n", "Rate", printData.rate))
        if (visibility.isAmountVisible) sb.append(String.format("%-16s %s\n", "Amount", printData.amount))
        if (visibility.isLiterVisible) sb.append(String.format("%-16s %s\n", "Liter", printData.liter))

        sb.append("=".repeat(printerWidth)).append("\n")

        if (visibility.isTotalLiterVisible) sb.append(String.format("%-16s %s\n", "Total Liter", printData.totalLiter))
        if (visibility.isTotalAmountVisible) sb.append(String.format("%-16s %s\n", "Total Amount", printData.totalAmount))

        sb.append("=".repeat(printerWidth)).append("\n")
        sb.append(centerText("=====> Thank You <=====", printerWidth)).append("\n\n")
        sb.append("=".repeat(printerWidth)).append("\n")
        val result = sb.toString()
        Log.d("ReceiptPrintFormat", "Format 3 Output:\n$result")
        return result
    }

    // Report Format
    fun generatePrintReportText(
        adapter: CollectionListAdapter,
        printerWidth: Int = DEFAULT_PRINTER_WIDTH
    ): String {
        val sb = StringBuilder()
        val itemCount = adapter.itemCount
        val visibility = getVisibilitySettings()

        sb.append(centerText("** ${PreferenceUtils.getString(PREF_COMPANY_NAME) ?: "Unknown"} ** \n", printerWidth))
        sb.append(centerText("** DAILY MILK REPORT **", printerWidth))
        sb.append("-".repeat(printerWidth)).append("\n")

        val currentDate = if (itemCount > 0) {
            CommonUtils.getFormattedDate(adapter.getItem(0).DumpDate, "yyyy-MM-dd", "dd MMMM yyyy")
        } else {
            SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
        }
        val shift = if (itemCount > 0) adapter.getItem(0).Shift else "MORNING/EVENING"
        val cattleType = if (itemCount > 0) adapter.getItem(0).CattelType else "COW/BUFFALO"

        val shiftLine = String.format("%-22s %s", "$currentDate  $shift", cattleType)
        sb.append(shiftLine).append("\n")
        sb.append("-".repeat(printerWidth)).append("\n")

        var totalLiters = 0.0
        var totalAmount = 0.0
        var avgFat = 0.0
        var avgSNF = 0.0

        for (i in 0 until itemCount) {
            val item = adapter.getItem(i)

            sb.append("${item.FarmerCode}  ")

            if (visibility.isFatVisible) sb.append("FAT:${String.format("%.1f", item.Fat)} ")
            if (visibility.isSnfVisible) sb.append("SNF:${String.format("%.1f", item.SNF)} ")
            if (visibility.isClrVisible) sb.append("CLR:${String.format("%.1f", 0.0)} ")

            sb.append("\n")

            if (visibility.isLiterVisible) sb.append("L: ${String.format("%.2f", item.weightLiter)} ")
            if (visibility.isRateVisible) sb.append("R: ${String.format("%.2f", item.Rate)} ")
            if (visibility.isAmountVisible) sb.append("AMT: ${String.format("%.2f", item.TotalAmount)} ")

            sb.append("\n")
            sb.append("-".repeat(printerWidth)).append("\n")

            totalLiters += item.weightLiter
            totalAmount += item.TotalAmount
            avgFat += item.Fat
            avgSNF += item.SNF
        }

        val avgFatValue = if (itemCount > 0) avgFat / itemCount else 0.0
        val avgSNFValue = if (itemCount > 0) avgSNF / itemCount else 0.0

        if (visibility.isFatVisible || visibility.isSnfVisible || visibility.isClrVisible) {
            sb.append("TOTAL  ")
            if (visibility.isFatVisible) sb.append("FAT:${String.format("%.1f", avgFatValue)} ")
            if (visibility.isSnfVisible) sb.append("SNF:${String.format("%.1f", avgSNFValue)} ")
            if (visibility.isClrVisible) sb.append("CLR:0.0 ")
            sb.append("\n")
        }

        if (visibility.isTotalLiterVisible) sb.append("Total Liter: ${String.format("%.2f", totalLiters)} L\n")
        if (visibility.isTotalAmountVisible) sb.append("Total Amount: ${String.format("%.2f", totalAmount)}\n")

        sb.append("-".repeat(printerWidth)).append("\n")
        sb.append(centerText("<<<<< THANK YOU >>>>>\n\n", printerWidth))

        return sb.toString()
    }


    fun transliterateHindiToLatin(hindiText: String?): String {
        // Handle null or empty input
        if (hindiText.isNullOrEmpty()) return "Unknown"

        // ITRANS-based mapping for Devanagari to Latin
        val devanagariToLatinMap = mapOf(
            "अ" to "a", "आ" to "aa", "इ" to "i", "ई" to "ii", "उ" to "u", "ऊ" to "uu",
            "ए" to "e", "ऐ" to "ai", "ओ" to "o", "औ" to "au",
            "क" to "k", "ख" to "kh", "ग" to "g", "घ" to "gh", "ङ" to "ng",
            "च" to "ch", "छ" to "chh", "ज" to "j", "झ" to "jh", "ञ" to "ny",
            "ट" to "T", "ठ" to "Th", "ड" to "D", "ढ" to "Dh", "ण" to "N",
            "त" to "t", "थ" to "th", "द" to "d", "ध" to "dh", "न" to "n",
            "प" to "p", "फ" to "ph", "ब" to "b", "भ" to "bh", "म" to "m",
            "य" to "y", "र" to "r", "ल" to "l", "व" to "v", "श" to "sh",
            "ष" to "Sh", "स" to "s", "ह" to "h",
            "क्ष" to "kSh", "त्र" to "tr", "ज्ञ" to "j~n",
            "ा" to "aa", "ि" to "i", "ी" to "ii", "ु" to "u", "ू" to "uu",
            "े" to "e", "ै" to "ai", "ो" to "o", "ौ" to "au",
            "ं" to "M", "ः" to "H", "्" to ""
        )

        // Check if the input contains any Devanagari characters (Unicode U+0900–U+097F)
        val containsDevanagari = hindiText.any { it in '\u0900'..'\u097F' }

        // If no Devanagari characters, assume English and return as is
        if (!containsDevanagari) {
            return hindiText
        }

        // Transliterate Devanagari text
        val result = buildString {
            var i = 0
            while (i < hindiText.length) {
                // Try to match conjuncts (e.g., क्ष, त्र) first
                val twoChar = if (i + 1 < hindiText.length) hindiText.substring(i, i + 2) else ""
                val oneChar = hindiText[i].toString()

                when {
                    twoChar in devanagariToLatinMap -> {
                        append(devanagariToLatinMap[twoChar])
                        i += 2
                    }
                    oneChar in devanagariToLatinMap -> {
                        append(devanagariToLatinMap[oneChar])
                        i++
                    }
                    oneChar == " " -> {
                        append(" ")
                        i++
                    }
                    oneChar.matches("[a-zA-Z0-9]".toRegex()) -> {
                        // Preserve English letters and digits
                        append(oneChar)
                        i++
                    }
                    else -> {
                        append("?")
                        i++
                    }
                }
            }
        }

        return result
    }

}