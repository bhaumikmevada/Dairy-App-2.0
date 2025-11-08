package com.app.saraldairy.utils

import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.app.saraldairy.R
import es.dmoral.toasty.Toasty

class ToastUtils {

    companion object{

        fun infoToast(activity: AppCompatActivity,message: String){
            Toasty.info(activity, message, Toast.LENGTH_SHORT, true).show();
        }

        fun errorToast(activity: AppCompatActivity,message: String){
            Toasty.error(activity, message, Toast.LENGTH_SHORT, true).show();
        }

        fun successToast(activity: AppCompatActivity,message: String){
            Toasty.success(activity, message, Toast.LENGTH_SHORT, true).show();
        }

        fun warningToast(activity: AppCompatActivity,message: String){
            Toasty.warning(activity, message, Toast.LENGTH_SHORT, true).show();
        }

        fun showNoInternetToast(activity: AppCompatActivity){
            Toasty.error(activity, activity.getString(R.string.no_internet), Toast.LENGTH_SHORT, true).show();
        }

    }
}