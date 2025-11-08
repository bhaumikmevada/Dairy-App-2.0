package com.app.saraldairy.utils

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

object ContactPickerHelper {

    const val PICK_CONTACT = 1
    const val CONTACT_PERMISSION_REQUEST = 102

    interface ContactPickerListener{
        fun onContactSelected(contactName : String,contactNo : String)
        fun onContactPickerError(error:String)
    }

    fun checkAndRequestPermission(activity: Activity,listener: ()-> Unit){

        if(ContextCompat.checkSelfPermission(activity,android.Manifest.permission.READ_CONTACTS) == android.content.pm.PackageManager.PERMISSION_GRANTED){
            listener()
        }else{
            ActivityCompat.requestPermissions(activity, arrayOf(android.Manifest.permission.READ_CONTACTS), CONTACT_PERMISSION_REQUEST)
        }
    }

    fun openContactPickerWithPermission(activity: Activity){
        checkAndRequestPermission(activity){
            openContactPicker(activity)
        }
    }
    private fun openContactPicker(activity: Activity){
        val intent = android.content.Intent(android.content.Intent.ACTION_PICK, android.provider.ContactsContract.Contacts.CONTENT_URI)
        activity.startActivityForResult(intent, PICK_CONTACT)
    }

    fun handleContactResult(
        context: Context,
        requestCode: Int,
        resultCode: Int,
        data: Intent?,
        callback: ContactPickerListener
    ) {
        if (requestCode == PICK_CONTACT && resultCode == Activity.RESULT_OK) {
            val contactData: Uri = data?.data ?: run {
                callback.onContactPickerError("No contact data received.")
                return
            }

            val cursor = context.contentResolver.query(
                contactData,
                null,
                null,
                null,
                null
            )

            if (cursor != null && cursor.moveToFirst()) {
                try {
                    val id = cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.Contacts._ID))
                    val hasPhone =
                        cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.Contacts.HAS_PHONE_NUMBER))

                    if (hasPhone == "1") {
                        val phoneCursor = context.contentResolver.query(
                            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                            null,
                            "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
                            arrayOf(id),
                            null
                        )

                        phoneCursor?.use {
                            if (it.moveToFirst()) {
                                val contactNo =
                                    it.getString(it.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER))
                                val name =
                                    cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.Contacts.DISPLAY_NAME))

                                callback.onContactSelected(name, contactNo)
                                return
                            }
                        }
                    } else {
                        callback.onContactPickerError("Contact has no phone number.")
                    }
                } catch (e: Exception) {
                    callback.onContactPickerError("Error retrieving contact: ${e.message}")
                } finally {
                    cursor.close()
                }
            } else {
                callback.onContactPickerError("Unable to query contact.")
            }
        }
    }

    fun handlePermissionResult(
        requestCode: Int,
        grantResults: IntArray,
        onPermissionGranted: () -> Unit,
        onPermissionDenied: () -> Unit
    ) {
        if (requestCode == CONTACT_PERMISSION_REQUEST) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                onPermissionGranted()
            } else {
                onPermissionDenied()
            }
        }
    }

}