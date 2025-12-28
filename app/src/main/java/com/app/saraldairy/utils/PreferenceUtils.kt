package com.app.saraldairy.utils

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.app.saraldairy.R
import com.app.saraldairy.models.LoginModel
import com.app.saraldairy.utils.AppConstants.Companion.PREF_ABOUT_US_URL
import com.app.saraldairy.utils.AppConstants.Companion.PREF_AUTH_TOKEN
import com.app.saraldairy.utils.AppConstants.Companion.PREF_CENTER_ID
import com.app.saraldairy.utils.AppConstants.Companion.PREF_CENTER_LIST_ARRAY
import com.app.saraldairy.utils.AppConstants.Companion.PREF_CENTER_NAME
import com.app.saraldairy.utils.AppConstants.Companion.PREF_COLLECTION_DATA_ACCESS
import com.app.saraldairy.utils.AppConstants.Companion.PREF_COMPANY_ADDRESS
import com.app.saraldairy.utils.AppConstants.Companion.PREF_COMPANY_ADDRESS2
import com.app.saraldairy.utils.AppConstants.Companion.PREF_COMPANY_ID
import com.app.saraldairy.utils.AppConstants.Companion.PREF_COMPANY_NAME
import com.app.saraldairy.utils.AppConstants.Companion.PREF_FIRST_NAME
import com.app.saraldairy.utils.AppConstants.Companion.PREF_IS_OTP_VERIFIED
import com.app.saraldairy.utils.AppConstants.Companion.PREF_IS_SUPER_ADMIN
import com.app.saraldairy.utils.AppConstants.Companion.PREF_LAST_NAME
import com.app.saraldairy.utils.AppConstants.Companion.PREF_MCC_ID
import com.app.saraldairy.utils.AppConstants.Companion.PREF_PASSWORD
import com.app.saraldairy.utils.AppConstants.Companion.PREF_PLANT_ID
import com.app.saraldairy.utils.AppConstants.Companion.PREF_POLICY_URL
import com.app.saraldairy.utils.AppConstants.Companion.PREF_REFUND_URL
import com.app.saraldairy.utils.AppConstants.Companion.PREF_SD_ID
import com.app.saraldairy.utils.AppConstants.Companion.PREF_SHIPPING_URL
import com.app.saraldairy.utils.AppConstants.Companion.PREF_SOCIETY_CODE
import com.app.saraldairy.utils.AppConstants.Companion.PREF_SOCIETY_NAME
import com.app.saraldairy.utils.AppConstants.Companion.PREF_STATE_ID
import com.app.saraldairy.utils.AppConstants.Companion.PREF_STATE_NAME
import com.app.saraldairy.utils.AppConstants.Companion.PREF_SUBSCRIPTION_END_DATE
import com.app.saraldairy.utils.AppConstants.Companion.PREF_SUBSCRIPTION_MESSAGE
import com.app.saraldairy.utils.AppConstants.Companion.PREF_TERMS_CONDITION_URL
import com.app.saraldairy.utils.AppConstants.Companion.PREF_USER_ID
import com.app.saraldairy.utils.AppConstants.Companion.PREF_USER_NAME
import com.app.saraldairy.utils.AppConstants.Companion.PREF_USER_RIGHTS_ARRAY
import com.google.gson.Gson

class PreferenceUtils {

    companion object{

        var sharedPreferences: SharedPreferences? = null
        lateinit var editor : SharedPreferences.Editor

        fun getInstance(context: Context){
            if(sharedPreferences == null){
                sharedPreferences = context.getSharedPreferences(context.getString(R.string.app_name), Context.MODE_PRIVATE)
                editor = sharedPreferences!!.edit()
            }
        }

        fun saveString(key:String,value:String){
            editor.putString(key,value)
            editor.commit()
        }

        fun getString(key:String):String{
            return sharedPreferences!!.getString(key,"")!!
        }

        fun saveInt(key: String,value:Int){
            editor.putInt(key,value)
            editor.commit()
        }

        fun getInt(key: String) : Int{
            return sharedPreferences!!.getInt(key,-1)
        }

        fun saveBoolean(key: String,value:Boolean){
            editor.putBoolean(key,value)
            editor.commit()
        }

        fun getBoolean(key: String) : Boolean{
            return sharedPreferences!!.getBoolean(key,false)
        }

        fun clearAllPref(){
            editor.clear()
            editor.commit()
        }

        fun removeKey(key: String){
            editor.remove(key)
            editor.commit()
        }

        fun saveLoginInfo(loginModel: LoginModel){
            try {
                saveString(PREF_AUTH_TOKEN,loginModel.token.toString())
                saveString(PREF_USER_ID,loginModel.data.data[0].UserId.toString())
                saveString(PREF_USER_NAME,loginModel.data.data[0].UserName.toString())
                saveString(PREF_USER_NAME,loginModel.data.data[0].UserName.toString())
                saveString(PREF_FIRST_NAME,loginModel.data.data[0].FirtstName.toString())
                saveString(PREF_LAST_NAME,loginModel.data.data[0].LastName.toString())
                saveString(PREF_ABOUT_US_URL,loginModel.data.data[0].AboutUs.toString())
                saveString(PREF_TERMS_CONDITION_URL,loginModel.data.data[0].TermsCondition.toString())
                saveString(PREF_POLICY_URL,loginModel.data.data[0].Policy.toString())
                saveString(PREF_REFUND_URL,loginModel.data.data[0].Refund.toString())
                saveString(PREF_SHIPPING_URL,loginModel.data.data[0].Shipping.toString())
                saveString(PREF_SUBSCRIPTION_END_DATE,loginModel.data.data[0].SubscriptionEndDate.toString())
                saveString(PREF_STATE_ID,loginModel.data.data[0].StateId.toString())
                saveString(PREF_STATE_NAME,loginModel.data.data[0].State.toString())
                saveString(PREF_CENTER_ID,loginModel.data.data[0].CenterId.toString())
                saveString(PREF_CENTER_NAME,loginModel.data.data[0].Center.toString())
                saveString(PREF_COMPANY_ID,loginModel.data.data[0].CompanyId.toString())
                saveString(PREF_COMPANY_NAME,loginModel.data.data[0].Company.toString())
                saveString(PREF_COMPANY_ADDRESS,loginModel.data.data[0].CompanyAddress.toString())
                saveString(PREF_COMPANY_ADDRESS2,loginModel.data.data[0].CompanyAddress2.toString())
                saveString(PREF_SD_ID,loginModel.data.data[0].SDId.toString())
                saveString(PREF_IS_SUPER_ADMIN,loginModel.data.data[0].IsSuperAdmin.toString())
                saveString(PREF_MCC_ID,loginModel.data.data[0].MCCId.toString())
                saveString(PREF_PLANT_ID,loginModel.data.data[0].PlantId.toString())
                saveString(PREF_SUBSCRIPTION_MESSAGE,loginModel.data.data[0].SubscriptionMessage.toString())
                saveString(PREF_IS_OTP_VERIFIED,loginModel.data.data[0].IsOTPVerified.toString())

                if(loginModel.data.userRights.isNotEmpty()){
                    val userRightsJson = Gson().toJson(loginModel.data.userRights)
                    saveString(PREF_USER_RIGHTS_ARRAY,userRightsJson)
                }
                if(loginModel.data.accessSocieties.isNotEmpty()){
                    val centerListJson = Gson().toJson(loginModel.data.accessSocieties)
                    saveString(PREF_CENTER_LIST_ARRAY,centerListJson)
                }
                if(loginModel.data.collectionDataAccess != null){
                    saveString(PREF_COLLECTION_DATA_ACCESS,loginModel.data.collectionDataAccess.DataAccess)
                }
            }catch (e : Exception){
                Log.d("TAG", "saveLoginInfoPref Ex : ${e.message}")
            }
        }

        fun saveRegisterInfo(societyName:String,societyCode:String,firstName:String,lastName:String,mobileNo:String,password:String){
            saveString(PREF_SOCIETY_NAME,societyName)
            saveString(PREF_SOCIETY_CODE,societyCode)
            saveString(PREF_FIRST_NAME,firstName)
            saveString(PREF_LAST_NAME,lastName)
            saveString(PREF_USER_NAME,mobileNo)
            saveString(PREF_PASSWORD,password)
        }

        fun saveStringSet(key: String, mutableSet: Set<String>){
            editor.putStringSet(key,mutableSet)
            editor.commit()
        }

        fun getStringSet(key: String, mutableSet: Set<String>) : MutableSet<String>{
            return sharedPreferences?.getStringSet(key,mutableSet) ?: mutableSetOf()
        }

    }



}