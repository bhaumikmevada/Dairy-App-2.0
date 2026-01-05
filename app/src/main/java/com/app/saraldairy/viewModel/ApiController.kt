package com.app.saraldairy.viewModel

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.MutableLiveData
import com.app.saraldairy.R
import com.app.saraldairy.ui.activities.LoginActivity
import com.app.saraldairy.utils.AlertDialogListener
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.ToastUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

class ApiController @Inject constructor(){

    fun <T> executeApiCall(
        context: AppCompatActivity,
        scope:CoroutineScope,
        liveData : MutableLiveData<T>,
        isLoading : Boolean = true,
        apiCall : suspend () -> retrofit2.Response<T>,
    ){

        if(isLoading){
            CommonUtils.showLoadingDialog(context)
        }

        scope.launch {

            try{

                val response = apiCall()
                if(response.code() == 200){
                    if(response.isSuccessful){
                        liveData.postValue(response.body())
                    }else{
//                    liveData.postValue(null)
                    }
                }else if(response.code() == 401){
                    CommonUtils.showApiAlertDialog(context,
                        context.getString(R.string.login_session_expired),isCloseIconVisible = false,
                        isCancelable = false,
                        object : AlertDialogListener {
                        override fun onOk() {
                            PreferenceUtils.clearAllPref()
                            context.startActivity(Intent(context,LoginActivity::class.java))
                            context.finish()
                            context.finishAffinity()
                        }
                    })
                    Timber.d("ApiController","status 401 : ${response.message()}")
                }else{
                    liveData.postValue(response.body())
                }

            }catch (exception : Exception){
//                liveData.postValue(null)
                exception.printStackTrace()
                Log.d("ApiController", "executeApiCall exception : ${exception.message.toString()}")
            }finally {
                if(isLoading){
                    CommonUtils.hideLoadingDialog()
                }
            }
        }

    }
}