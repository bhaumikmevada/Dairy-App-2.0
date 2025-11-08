package com.app.saraldairy

import android.app.Application
import android.content.Context
import android.os.Environment
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import androidx.room.Room
import com.app.saraldairy.database.AppDatabase
import com.app.saraldairy.database.AppDbUtils
import com.app.saraldairy.database.AppDbUtils.Companion.DATABASE_NAME
import com.app.saraldairy.utils.PreferenceUtils
import dagger.hilt.android.HiltAndroidApp
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException

@HiltAndroidApp
class DairyApp : Application() {

    companion object{
        lateinit var appDatabase: AppDatabase
    }


    override fun onCreate() {
        super.onCreate()
        PreferenceUtils.getInstance(applicationContext)
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)

        appDatabase = Room.databaseBuilder(applicationContext, AppDatabase::class.java, DATABASE_NAME)
            .fallbackToDestructiveMigration()
            .allowMainThreadQueries()
            .build()

        val dbPath = applicationContext.getDatabasePath(AppDbUtils.DATABASE_NAME).absolutePath
        Log.d("DatabaseLocation", "DB Path: $dbPath")

//        AppDbUtils.copyRoomDatabase(applicationContext)
//
//        copyDatabaseToPublicStorage(applicationContext)

    }

}