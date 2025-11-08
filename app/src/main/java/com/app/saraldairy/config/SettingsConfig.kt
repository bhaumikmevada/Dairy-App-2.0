package com.app.saraldairy.config

import android.app.Activity
import android.content.Context
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import com.app.saraldairy.DairyApp
import com.app.saraldairy.R
import com.app.saraldairy.utils.AppConstants
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.PreferenceUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

const val fat_snf_id = 1005
const val fat_clr_id = 1006


fun settingDbMilkTypeConfig(context: Context,llCow : View,llBuffalo : View){

//    val settings = DairyApp.appDatabase.settingsDao().getAllSettings(PreferenceUtils.getString(AppConstants.PREF_SD_ID))

    val settings = try {
        DairyApp.appDatabase.settingsDao().getAllSettings(PreferenceUtils.getString(AppConstants.PREF_SD_ID))
    } catch (e: Exception) {
        Log.e("Settings", "Error fetching milk type: ${e.message}")
        return
    }


    val type = settings.firstOrNull()?.MilkType
    val layoutParamsMorning = llCow.layoutParams as LinearLayout.LayoutParams
    val layoutParamsEvening = llBuffalo.layoutParams as LinearLayout.LayoutParams

    when (type) {

        "1009" -> {
            llCow.visibility = View.VISIBLE
            llCow.isEnabled = true
            llCow.isClickable = true

            llBuffalo.visibility = View.GONE
            llBuffalo.isEnabled = false
            llBuffalo.isClickable = false
            llBuffalo.setBackgroundResource(R.drawable.border_filter_dissable)

            layoutParamsMorning.marginStart = 32
            layoutParamsMorning.gravity = Gravity.CENTER
            llCow.layoutParams = layoutParamsMorning

        }
        "1010" -> {
            llCow.visibility = View.GONE
            llCow.isEnabled = false
            llCow.isClickable = false
            llCow.setBackgroundResource(R.drawable.border_filter_dissable)

            llBuffalo.visibility = View.VISIBLE
            llBuffalo.isEnabled = true
            llBuffalo.isClickable = true
            layoutParamsMorning.marginStart = 32
            layoutParamsMorning.gravity = Gravity.CENTER
            llBuffalo.layoutParams = layoutParamsMorning
        }
        "1011" -> {
            llCow.visibility = View.VISIBLE
            llBuffalo.visibility = View.VISIBLE
            llCow.isEnabled = true
            llBuffalo.isEnabled = true
            llCow.isClickable = true
            llBuffalo.isClickable = true
        }
    }

}

fun settingDbCollectionTypeVisibility(context: Context, llSNF: View, llCLR: View) {
//    Thread {
//
//        val settings = DairyApp.appDatabase.settingsDao().getAllSettings(PreferenceUtils.getString(AppConstants.PREF_SD_ID))
//        val type = settings.firstOrNull()?.CollectionType
//
//        val type = try {
//            DairyApp.appDatabase.settingsDao()
//                .getAllSettings(PreferenceUtils.getString(AppConstants.PREF_SD_ID))
//                .firstOrNull()?.CollectionType
//        } catch (e: Exception) {
//            Log.e("Settings", "Error reading CollectionType: ${e.message}")
//            null
//        }
//
//        (context as Activity).runOnUiThread {
//            when (type) {
//                "1005" -> {
//                    llSNF.visibility = View.VISIBLE
//                    llCLR.visibility = View.GONE
//                }
//                "1006" -> {
//                    llSNF.visibility = View.GONE
//                    llCLR.visibility = View.VISIBLE
//                }
//                else -> {
//                    llSNF.visibility = View.GONE
//                    llCLR.visibility = View.GONE
//                }
//            }
//        }
//    }.start()

    CoroutineScope(Dispatchers.Main).launch {
//        val sdId = PreferenceUtils.getString(AppConstants.PREF_SD_ID) ?: "1005"
//        Log.d("Settings", "PREF_SD_ID: $sdId")
//
//        val type = withContext(Dispatchers.IO) {
//            try {
//                DairyApp.appDatabase.settingsDao().getAllSettings(sdId)
//                    .firstOrNull()?.CollectionType
//            } catch (e: Exception) {
//                Log.e("Settings", "Error reading CollectionType: ${e.message}", e)
//                null
//            }
//        }
        val settings = DairyApp.appDatabase.settingsDao().getAllSettings(PreferenceUtils.getString(AppConstants.PREF_SD_ID))
        val type = settings.firstOrNull()?.CollectionType
        when (type) {
            "1005" -> {
                llSNF.visibility = View.VISIBLE
                llCLR.visibility = View.GONE
            }
            "1006" -> {
                llSNF.visibility = View.GONE
                llCLR.visibility = View.VISIBLE
            }
            else -> {
                llSNF.visibility = View.VISIBLE
                llCLR.visibility = View.GONE
            }
        }
    }

}

fun settingDbCollectionShiftConfig(llMorning : View,llEvening : View){

    val settings = DairyApp.appDatabase.settingsDao().getAllSettings(PreferenceUtils.getString(AppConstants.PREF_SD_ID))

//    val settings = try {
//        DairyApp.appDatabase.settingsDao().getAllSettings(PreferenceUtils.getString(AppConstants.PREF_SD_ID))
//    } catch (e: Exception) {
//        Log.e("Settings", "Error fetching shift config: ${e.message}")
//        return
//    }

    val type = settings.firstOrNull()?.CollectionShift
    val layoutParamsMorning = llMorning.layoutParams as LinearLayout.LayoutParams
    val layoutParamsEvening = llEvening.layoutParams as LinearLayout.LayoutParams


    when (type) {

        "1012" -> {
            llMorning.visibility = View.VISIBLE
            llEvening.visibility = View.GONE
            layoutParamsMorning.marginStart = 32
            layoutParamsMorning.gravity = Gravity.CENTER
            llMorning.layoutParams = layoutParamsMorning
        }
        "1013" -> {
            llMorning.visibility = View.GONE
            llEvening.visibility = View.VISIBLE
            layoutParamsEvening.gravity = Gravity.CENTER
            llEvening.layoutParams = layoutParamsEvening
        }
        "1014" -> {
            llMorning.visibility = View.VISIBLE
            llEvening.visibility = View.VISIBLE
        }
        "1015" -> {
            llMorning.visibility = View.VISIBLE
            llEvening.visibility = View.VISIBLE
        }
    }

}

fun getMorningStartTime():String{
    return try {
        DairyApp.appDatabase.settingsDao()
            .getAllSettings(PreferenceUtils.getString(AppConstants.PREF_SD_ID))
            .firstOrNull()?.MorningStartTime ?: ""
    } catch (e: Exception) {
        Log.e("Settings", "Error getting MorningStartTime: ${e.message}")
        ""
    }
}

fun getMorningEndTime():String{
    return try {
        DairyApp.appDatabase.settingsDao()
            .getAllSettings(PreferenceUtils.getString(AppConstants.PREF_SD_ID))
            .firstOrNull()?.MorningEndTime ?: ""
    } catch (e: Exception) {
        Log.e("Settings", "Error getting MorningEndTime: ${e.message}")
        ""
    }
}

fun getEveningStartTime() : String{
    return try {
        DairyApp.appDatabase.settingsDao()
            .getAllSettings(PreferenceUtils.getString(AppConstants.PREF_SD_ID))
            .firstOrNull()?.EveningStartTime ?: ""
    } catch (e: Exception) {
        Log.e("Settings", "Error getting EveningStartTime: ${e.message}")
        ""
    }
}


fun getEveningEndTime() : String{
    return try {
        DairyApp.appDatabase.settingsDao()
            .getAllSettings(PreferenceUtils.getString(AppConstants.PREF_SD_ID))
            .firstOrNull()?.EveningEndTime ?: ""
    } catch (e: Exception) {
        Log.e("Settings", "Error getting EveningEndTime: ${e.message}")
        ""
    }
}

fun getShiftMessage(): String {
    val morningStartStr = getMorningStartTime()
    val morningEndStr = getMorningEndTime()
    val eveningStartStr = getEveningStartTime()
    val eveningEndStr = getEveningEndTime()

    // Check for empty or null times
    if (morningStartStr.isBlank() || morningEndStr.isBlank() ||
        eveningStartStr.isBlank() || eveningEndStr.isBlank()
    ) {
        return "Shift timings are not configured properly."
    }

    val formatter = DateTimeFormatter.ofPattern("HH:mm:ss", Locale.getDefault())
    val outputFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault())

    return try {
        val morningStart = LocalTime.parse(morningStartStr, formatter)
        val morningEnd = LocalTime.parse(morningEndStr, formatter)
        val eveningStart = LocalTime.parse(eveningStartStr, formatter)
        val eveningEnd = LocalTime.parse(eveningEndStr, formatter)

        val currentTime = LocalTime.now()

        when {
            currentTime.isBefore(morningStart) -> {
                "Morning shift starts at ${morningStart.format(outputFormatter).uppercase()}"
            }
            currentTime.isBefore(morningEnd) -> {
                "Morning shift ends at ${morningEnd.format(outputFormatter).uppercase()}"
            }
            currentTime.isBefore(eveningStart) -> {
                "Evening shift starts at ${eveningStart.format(outputFormatter).uppercase()}"
            }
            currentTime.isBefore(eveningEnd) -> {
                "Evening shift ends at ${eveningEnd.format(outputFormatter).uppercase()}"
            }
            else -> {
                "No shift is currently active."
            }
        }
    } catch (e: Exception) {
        Log.e("ShiftTime", "Error parsing shift times: ${e.message}")
        "Invalid shift time format configured."
    }
}

fun isOfflineCollection(): Boolean {
    return try {
        val offline = DairyApp.appDatabase.settingsDao()
            .getAllSettings(PreferenceUtils.getString(AppConstants.PREF_SD_ID))
            .firstOrNull()?.AllowOfflineCollection
        return offline == "true"
    } catch (e: Exception) {
        Log.e("Settings", "Error getting EveningEndTime: ${e.message}")
        false
    }
}

