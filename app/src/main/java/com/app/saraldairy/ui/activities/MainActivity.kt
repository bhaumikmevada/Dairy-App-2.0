package com.app.saraldairy.ui.activities

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.app.saraldairy.R
import com.app.saraldairy.utils.AppConstants
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.PreferenceUtils

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        CommonUtils.hideStatusBar(this)

        Handler(Looper.getMainLooper()).postDelayed({

            if(PreferenceUtils.getString(AppConstants.PREF_IS_OTP_VERIFIED) == "TRUE"){
                if(PreferenceUtils.getString(AppConstants.PREF_USER_ID).isNotEmpty()){
                    startActivity(Intent(this,DashboardActivity::class.java))
                    finish()
                }else{
                    startActivity(Intent(this,LoginActivity::class.java))
//                startActivity(Intent(this,DairyCenterDetailActivity::class.java))
                    finish()
                }
            }else{
                startActivity(Intent(this,LoginActivity::class.java))
                finish()
            }


        }, 2000)

    }
}