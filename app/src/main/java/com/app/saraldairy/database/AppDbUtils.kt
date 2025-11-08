package com.app.saraldairy.database

import android.content.Context
import android.os.Environment
import android.util.Log
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException

class AppDbUtils {
    companion object{
        val DATABASE_NAME = "saral_dairy.db"
        fun copyDatabaseToPublicFolder(context: Context) {
            try {
                val dbPath = context.getDatabasePath(DATABASE_NAME)
                val backupDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                val backupFile = File("${backupDir}/SaralDairy/Database", DATABASE_NAME)

                if (!backupDir.exists()) {
                    backupDir.mkdirs() // Create the folder if it doesn't exist
                }

                FileInputStream(dbPath).use { input ->
                    FileOutputStream(backupFile).use { output ->
                        input.copyTo(output)
                    }
                }
//                copyRoomDatabase(context)

                Log.d("database","Database copied to: ${backupFile.absolutePath}")
            } catch (e: IOException) {
                e.printStackTrace()
                Log.d("database","Failed to copy database: ${e.message}")
            }
        }

        fun copyRoomDatabase(context: Context) {
            try {
                val dbDir = context.getDatabasePath("$DATABASE_NAME.db").parentFile
                val dbFiles = listOf("$DATABASE_NAME.db", "$DATABASE_NAME-wal", "$DATABASE_NAME-shm")

                val backupDir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "SaralDairy/Database")
                if (!backupDir.exists()) backupDir.mkdirs()

                for (fileName in dbFiles) {
                    val dbFile = File(dbDir, fileName)
                    val backupFile = File(backupDir, fileName)

                    if (dbFile.exists()) {
                        FileInputStream(dbFile).use { input ->
                            FileOutputStream(backupFile, false).use { output -> // 🔹 false = Overwrite
                                input.copyTo(output)
                            }
                        }
                        println("Room Database Copied: ${backupFile.absolutePath}")
                    } else {
                        println("Source file does not exist: ${dbFile.absolutePath}")
                    }
                }

                println("Room Database copied successfully!")

            } catch (e: IOException) {
                e.printStackTrace()
                println("Failed to copy database: ${e.message}")
            }
        }

    }


}