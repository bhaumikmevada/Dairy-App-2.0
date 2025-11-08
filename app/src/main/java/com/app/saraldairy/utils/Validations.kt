package com.app.saraldairy.utils

import android.content.Context
import android.text.TextUtils
import android.widget.EditText
import com.app.saraldairy.R
import com.google.android.material.textfield.TextInputLayout
import java.util.Locale

class Validations {

    companion object{

        fun validateEmptyField(editText: EditText,textInputLayout: TextInputLayout,
                               errorMessage: String,): Boolean {

            val editField = editText.text.toString().trim()

            if (editField.isEmpty()) {
                textInputLayout.error = errorMessage
                return false
            }

            textInputLayout.error = null
            return true
        }

        fun validateNewPassword(context: Context,editText: EditText,textInputLayout: TextInputLayout): Boolean {

            val editField = editText.text.toString().trim()

            if (editField.isEmpty()) {
                textInputLayout.error = context.getString(R.string.validation_new_password)
                return false
            }

            textInputLayout.error = null
            return true
        }

        fun validateEmail(context: Context,editText: EditText,textInputLayout: TextInputLayout) : Boolean{

            val email = editText.text.toString().trim()

            if (TextUtils.isEmpty(email)) {
                textInputLayout.error = context.getString(R.string.validation_email)
                return false
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                textInputLayout.error = context.getString(R.string.validation_invalid_email)
                return false
            }

            textInputLayout.error = null
            return true
        }

        fun validateMobileNumber(context: Context,editText: EditText,textInputLayout: TextInputLayout): Boolean {

            val mobileNumber = editText.text.toString().trim().replace("-","")

            if (TextUtils.isEmpty(mobileNumber)) {
                textInputLayout.error = context.getString(R.string.validation_phone_no)
                return false
            }


            if (mobileNumber.length != 10 || !mobileNumber.matches("\\d{10}".toRegex())) {
                textInputLayout.error = context.getString(R.string.validation_digit_phone_no)
                return false
            }

            textInputLayout.error = null
            return true
        }

        fun validatePassword(context: Context,editText: EditText,textInputLayout: TextInputLayout): Boolean {

            val password = editText.text.toString().trim()

            if (TextUtils.isEmpty(password)) {
                textInputLayout.error = context.getString(R.string.validation_password)
                return false
            }

            // Check the minimum length of the password
            /*if (password.length < 8) {
                textInputLayout.error = context.getString(R.string.validation_digit_password)
                return false
            }*/

            textInputLayout.error = null
            return true
        }

        fun validateConfirmPassword(context: Context,confirmPwd: EditText,password:String,
                             textInputLayout: TextInputLayout): Boolean {

            val confirmPassword = confirmPwd.text.toString().trim()

            if (TextUtils.isEmpty(confirmPassword)) {
                textInputLayout.error = context.getString(R.string.validation_confirm_password)
                return false
            }
            /*if (confirmPassword.length < 8) {
                textInputLayout.error = context.getString(R.string.validation_digit_password)
                return false
            }*/

            if (confirmPassword != password) {
                textInputLayout.error = context.getString(R.string.validation_confirm_not_match_password)
                return false
            }

            textInputLayout.error = null
            return true
        }

        fun isValidIFSC(editText: EditText, textInputLayout: TextInputLayout, errorMessage: String): Boolean {
            val ifsc = editText.text.toString().trim()
            val regex = "^[A-Z]{4}0[A-Z0-9]{6}$".toRegex()
//            val regex = "\"^[A-Z]{5}[0-9]{4}[A-Z]{1}\$\"".toRegex()

            return if (ifsc.isEmpty()) {
                textInputLayout.error = errorMessage
                false
            } else if (ifsc.matches(regex)) {
                textInputLayout.error = null
                true
            } else {
                textInputLayout.error = "Invalid IFSC code. It must be in the format: ABCD0123456"
                false
            }
        }

        fun isValidAccountNumber(editText: EditText, textInputLayout: TextInputLayout, errorMessage: String): Boolean {
            val accountNumber = editText.text.toString().trim()
            val regex = "^[0-9]{8,18}$".toRegex()

            return if (accountNumber.isEmpty()) {
                textInputLayout.error = errorMessage
                false
            } else if (accountNumber.matches(regex)) {
                textInputLayout.error = null
                true
            } else {
                textInputLayout.error = "Invalid account number. It must be between 8 and 18 digits."
                false
            }
        }

        fun isValidAadhaar(editText: EditText, textInputLayout: TextInputLayout, errorMessage: String): Boolean {
            // Remove hyphens before validation
            val aadhaar = editText.text.toString().trim().replace("-", "")

            // Regex: starts with 2-9 followed by 11 digits
            val regex = "^[2-9]{1}[0-9]{11}$".toRegex()

            return when {
                aadhaar.isEmpty() -> {
                    textInputLayout.error = errorMessage
                    false
                }
                aadhaar.length != 12 -> {
                    textInputLayout.error = "Aadhaar must be exactly 12 digits"
                    false
                }
                !aadhaar.matches(regex) -> {
                    textInputLayout.error = "Invalid Aadhaar number. Must start with 2-9"
                    false
                }
                !isValidVerhoeff(aadhaar) -> {
                    textInputLayout.error = "Invalid Aadhaar number. Checksum validation failed"
                    false
                }
                else -> {
                    textInputLayout.error = null
                    true
                }
            }
        }

        fun isValidAadhaar1(aadhaar: String,textInputLayout: TextInputLayout, errorMessage: String): Boolean {
            // Remove hyphens for validation
            val cleanAadhaar = aadhaar.replace("-", "")

            return when {
                cleanAadhaar.length != 12 -> false
                !cleanAadhaar.matches(Regex("^[0-9]+$")) -> false
                cleanAadhaar.startsWith("0") || cleanAadhaar.startsWith("1") -> false
                else -> true
            }
        }

        fun isValidPAN(editText: EditText, textInputLayout: TextInputLayout, errorMessage: String): Boolean {
            val pan = editText.text.toString().trim()
            val regex = "^[A-Z]{5}[0-9]{4}[A-Z]{1}$".toRegex()

            return if (pan.isEmpty()) {
                textInputLayout.error = errorMessage
                false
            } else if (pan.matches(regex)) {
                textInputLayout.error = null
                true
            } else {
                textInputLayout.error = "Invalid PAN number. It must be in the format: ABCDE1234F"
                false
            }
        }

        // Function to automatically convert bank branch name to uppercase
        fun formatBankBranch(branch: String): String {
            return branch.uppercase(Locale.getDefault())
        }
        private fun isValidVerhoeff(num: String): Boolean {
            val d = arrayOf(
                intArrayOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 9),
                intArrayOf(1, 2, 3, 4, 0, 6, 7, 8, 9, 5),
                intArrayOf(2, 3, 4, 0, 1, 7, 8, 9, 5, 6),
                intArrayOf(3, 4, 0, 1, 2, 8, 9, 5, 6, 7),
                intArrayOf(4, 0, 1, 2, 3, 9, 5, 6, 7, 8),
                intArrayOf(5, 9, 8, 7, 6, 0, 4, 3, 2, 1),
                intArrayOf(6, 5, 9, 8, 7, 1, 0, 4, 3, 2),
                intArrayOf(7, 6, 5, 9, 8, 2, 1, 0, 4, 3),
                intArrayOf(8, 7, 6, 5, 9, 3, 2, 1, 0, 4),
                intArrayOf(9, 8, 7, 6, 5, 4, 3, 2, 1, 0)
            )

            val p = arrayOf(
                intArrayOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 9),
                intArrayOf(1, 5, 7, 6, 2, 8, 3, 0, 9, 4),
                intArrayOf(5, 8, 0, 3, 7, 9, 6, 1, 4, 2),
                intArrayOf(8, 9, 1, 6, 0, 4, 3, 5, 2, 7),
                intArrayOf(9, 4, 5, 3, 1, 2, 6, 8, 7, 0),
                intArrayOf(4, 2, 8, 6, 5, 7, 3, 9, 0, 1),
                intArrayOf(2, 7, 9, 3, 8, 0, 6, 4, 1, 5),
                intArrayOf(7, 0, 4, 6, 9, 1, 3, 2, 5, 8)
            )

            val inv = intArrayOf(0, 4, 3, 2, 1, 5, 6, 7, 8, 9)

            var c = 0
            val reversedDigits = num.reversed().map { it.toString().toInt() }

            for (i in reversedDigits.indices) {
                c = d[c][p[i % 8][reversedDigits[i]]]
            }

            return c == 0
        }
    }
}