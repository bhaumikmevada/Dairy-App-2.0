package com.app.saraldairy.ui.activities.center_info

import android.Manifest
import android.app.Dialog
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.webkit.PermissionRequest
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityOtherSettingDetailsBinding
import com.app.saraldairy.databinding.DialogImageSelectionBinding
import com.app.saraldairy.models.GetAllDropDownSettingsModel
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.adapters.CLRFormatListSettingsAdapter
import com.app.saraldairy.ui.adapters.FATFormatListSettingsAdapter
import com.app.saraldairy.ui.adapters.RadioRecyclerAdapter
import com.app.saraldairy.ui.adapters.SNFFormatListSettingsAdapter
import com.app.saraldairy.ui.adapters.WeighingFormatListSettingsAdapter
import com.app.saraldairy.ui.adapters.listeners.RadioListeners
import com.app.saraldairy.utils.AppConstants
import com.app.saraldairy.utils.AppConstants.Companion.TYPE_OTHER_CENTER_LOGO
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.ContactPickerHelper
import com.app.saraldairy.utils.PermissionUtils
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.ToastUtils
import com.app.saraldairy.utils.Validations
import com.app.saraldairy.utils.tvUnderlineClickableListener
import com.karumi.dexter.Dexter
import com.karumi.dexter.MultiplePermissionsReport
import com.karumi.dexter.PermissionToken
import com.karumi.dexter.listener.multi.MultiplePermissionsListener
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class OtherSettingDetailsActivity : BaseActivity() {

    private lateinit var binding: ActivityOtherSettingDetailsBinding
    private lateinit var type : String
    private var weighingScaleList = arrayListOf<GetAllDropDownSettingsModel.Data.WeighingScale>()
    private var fatFormatList = arrayListOf<GetAllDropDownSettingsModel.Data.FatFormat>()
    private var snfFormatList = arrayListOf<GetAllDropDownSettingsModel.Data.SnfFormat>()
    private var clrFormatList = arrayListOf<GetAllDropDownSettingsModel.Data.ClrFormat>()
    private var selectedWeighingScaleId = -1
    private var selectedFatFormatId = -1
    private var selectedSNFFormatId = -1
    private var selectedCLRFormatId = -1
    private val PICK_IMAGE_REQUEST = 1
    private val CAMERA_CAPTURE_REQUEST = 2
    private var photoFile: File? = null // Store the file for the captured image
    private var photoUri: Uri? = null
    private var REQUEST_TAKE_GALLERY_FILE = 200

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOtherSettingDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if(intent != null){
            type = intent.getStringExtra(AppConstants.OTHER_SETTING).toString()
            weighingScaleList = intent?.getSerializableExtra("weighingFormatList") as? ArrayList<GetAllDropDownSettingsModel.Data.WeighingScale> ?: arrayListOf()
            fatFormatList = intent?.getSerializableExtra("fatFormatList") as? ArrayList<GetAllDropDownSettingsModel.Data.FatFormat> ?: arrayListOf()
            snfFormatList = intent?.getSerializableExtra("snfFormatList") as? ArrayList<GetAllDropDownSettingsModel.Data.SnfFormat> ?: arrayListOf()
            clrFormatList = intent?.getSerializableExtra("clrFormatList") as? ArrayList<GetAllDropDownSettingsModel.Data.ClrFormat> ?: arrayListOf()
        }

        initView()
        visibilityLayout()
        setListeners()
        observeUpdateSettingApi()
        observeUploadLogo()

    }

    private fun observeUploadLogo(){

        settingsViewModel.uploadCenterLogoResult.observe(this){response->

            if(response.issuccessful){

                ToastUtils.successToast(this,response.message)
                finish()

            }else{
                ToastUtils.successToast(this,response.message)
            }

        }

    }

    private fun observeUpdateSettingApi() {

        settingsViewModel.updateSettingsResult.observe(this){response->

            if(response.issuccessful){
                ToastUtils.successToast(this,response.message)
                finish()
            }else{
                ToastUtils.errorToast(this,response.message)
            }
        }

    }

    private fun visibilityLayout() {
        if(type == AppConstants.TYPE_OTHER_WEIGHING_SCALE_FORMAT){
            binding.llWeighingScaleFormat.visibility = View.VISIBLE
            weighingScaleList.withIndex().forEach { (index, e) ->
                if (e.isSelected) {
                    selectedWeighingScaleId = e.WeighingScaleId
                }
            }

        }else if(type == AppConstants.TYPE_OTHER_FAT_FORMAT) {
            binding.llFatFormat.visibility = View.VISIBLE
            fatFormatList.withIndex().forEach { (index, e) ->
                if (e.isSelected) {
                    selectedFatFormatId = e.FATFormatId
                }
            }
        }else if(type == AppConstants.TYPE_OTHER_SNF_FORMAT) {
            binding.llSnfFormat.visibility = View.VISIBLE
            snfFormatList.withIndex().forEach { (index, e) ->
                if (e.isSelected) {
                    selectedSNFFormatId = e.SNFFormatId
                }
            }
        }else if(type == AppConstants.TYPE_OTHER_CLR_FORMAT) {
            binding.llClrFormat.visibility = View.VISIBLE
            clrFormatList.withIndex().forEach { (index, e) ->
                if (e.isSelected) {
                    selectedCLRFormatId = e.CLRFormatId
                }
            }
        }else if(type == AppConstants.TYPE_OTHER_CONTACT_DETAIL) {
            binding.llContactDetails.visibility = View.VISIBLE
            binding.etName.setText(intent.getStringExtra("contact_name").toString())
            binding.etMobileNo.setText(intent.getStringExtra("contact_no").toString())
        }else if(type == TYPE_OTHER_CENTER_LOGO){
            binding.llCenterLogo.visibility = View.VISIBLE
        }
        else{
            binding.llWeighingScaleFormat.visibility = View.GONE
            binding.llFatFormat.visibility = View.GONE
            binding.llSnfFormat.visibility = View.GONE
            binding.llClrFormat.visibility = View.GONE
            binding.llContactDetails.visibility = View.GONE
            binding.llCenterLogo.visibility = View.GONE
        }
    }

    private fun initView() {
        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.other_settings)

        binding.rvWeighingScaleFormat.layoutManager = LinearLayoutManager(this,
            LinearLayoutManager.VERTICAL,false)
        binding.rvFatFormat.layoutManager = LinearLayoutManager(this,
            LinearLayoutManager.VERTICAL,false)
        binding.rvSnfFormat.layoutManager = LinearLayoutManager(this,
            LinearLayoutManager.VERTICAL,false)
        binding.rvCLRLActoFormat.layoutManager = LinearLayoutManager(this,
            LinearLayoutManager.VERTICAL,false)

        binding.rvWeighingScaleFormat.adapter = WeighingFormatListSettingsAdapter(this,weighingScaleList,object : RadioListeners{
            override fun onRadioSelect(position: Int) {
                selectedWeighingScaleId = weighingScaleList[position].WeighingScaleId
            }
        })

        binding.rvFatFormat.adapter = FATFormatListSettingsAdapter(this,fatFormatList,object : RadioListeners{
            override fun onRadioSelect(position: Int) {
                selectedFatFormatId = fatFormatList[position].FATFormatId
            }
        })
        binding.rvSnfFormat.adapter = SNFFormatListSettingsAdapter(this,snfFormatList,object : RadioListeners{
            override fun onRadioSelect(position: Int) {
                selectedSNFFormatId = snfFormatList[position].SNFFormatId
            }
        })
        binding.rvCLRLActoFormat.adapter = CLRFormatListSettingsAdapter(this,clrFormatList,object : RadioListeners{
            override fun onRadioSelect(position: Int) {
                selectedCLRFormatId = clrFormatList[position].CLRFormatId
            }
        })

        CommonUtils.textViewUnderlineClickable(this,getString(R.string.upload_logo),
            binding.tvUploadLogo,object : tvUnderlineClickableListener{
                override fun onClick() {

                    Dexter.withContext(this@OtherSettingDetailsActivity)
                        .withPermissions(
                            Manifest.permission.CAMERA,
                            Manifest.permission.READ_MEDIA_AUDIO,
                            Manifest.permission.READ_MEDIA_VIDEO,
                            Manifest.permission.READ_MEDIA_IMAGES)
                        .withListener(object : MultiplePermissionsListener {
                            override fun onPermissionsChecked(p0: MultiplePermissionsReport?) {
                                if(p0!!.areAllPermissionsGranted()){
                                    showImageDialog()
                                }else{
                                    Toast.makeText(this@OtherSettingDetailsActivity, "permission denied", Toast.LENGTH_SHORT).show()
                                }
                            }

                            override fun onPermissionRationaleShouldBeShown(
                                p0: MutableList<com.karumi.dexter.listener.PermissionRequest>?,
                                p1: PermissionToken?
                            ) {
                                if (p1 != null) {
                                    p1.continuePermissionRequest()
                                }
                            }


                        }).check()


                }
        })

    }

    private fun showImageDialog(){

        val dialog = Dialog(this@OtherSettingDetailsActivity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        var view = LayoutInflater.from(this).inflate(R.layout.dialog_image_selection,null)
        var dialogBinding : DialogImageSelectionBinding = DialogImageSelectionBinding.bind(view)
        dialog.setContentView(dialogBinding.root)

        dialogBinding.tvCamera.setOnClickListener {
            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            startActivityForResult(intent, CAMERA_CAPTURE_REQUEST)
            dialog.dismiss()
        }

        dialogBinding.tvGallery.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK)
            intent.type = "image/*"
            startActivityForResult(intent, PICK_IMAGE_REQUEST)
            dialog.dismiss()
        }

        dialogBinding.tvCancel.setOnClickListener {
            dialog.dismiss()
        }
        dialog.show()
    }


    private fun setListeners(){
        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.ivContactBook.setOnClickListener {
            ContactPickerHelper.openContactPickerWithPermission(this)
        }

        binding.btnSave.setOnClickListener {

            if(binding.llContactDetails.isVisible){

                if(Validations.validateEmptyField(binding.etName,binding.tlName,
                        getString(R.string.validation_contact_name)) &&
                    Validations.validateMobileNumber(this,binding.etMobileNo,binding.tlMobileNo)){

                    val map = HashMap<String, String>()
                    map["SDId"] = PreferenceUtils.getString(AppConstants.PREF_SD_ID) ?: ""
                    map["ContactPerson"] = binding.etName.text.toString()
                    map["ContactNumber"] = binding.etMobileNo.text.toString()

                    if(CommonUtils.checkInternet(this)){
                        settingsViewModel.updateSettings(this@OtherSettingDetailsActivity,map.toMap())
                    }else{
                        ToastUtils.showNoInternetToast(this)
                    }

                }

            }else if(type == TYPE_OTHER_CENTER_LOGO){

                val requestFile = photoFile?.asRequestBody("image/jpeg".toMediaTypeOrNull())
                val sdId = PreferenceUtils.getString(AppConstants.PREF_SD_ID) ?: ""
                val sdIdPart = MultipartBody.Part.createFormData("SDId", sdId)
                val body = MultipartBody.Part.createFormData("Image", photoFile?.name,
                    requestFile!!
                )

                settingsViewModel.uploadCenterImage(this,sdIdPart,body)

            }else{
                settingsApiSet(binding.llWeighingScaleFormat,selectedWeighingScaleId,
                    getString(R.string.validation_select_weighing_format))

                settingsApiSet(binding.llFatFormat,selectedFatFormatId,
                    getString(R.string.validation_select_fat_format))

                settingsApiSet(binding.llSnfFormat,selectedSNFFormatId,
                    getString(R.string.validation_select_snf_format))

                settingsApiSet(binding.llClrFormat,selectedCLRFormatId,
                    getString(R.string.validation_select_clr_format))
            }

        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode == RESULT_OK) {
            when (requestCode) {
                PICK_IMAGE_REQUEST -> {
                    val selectedImageUri: Uri? = data?.data
                    selectedImageUri?.let {

                        photoFile = uriToFile(it)
                        photoFile?.let { file ->
                            val bitmap = BitmapFactory.decodeFile(file.absolutePath)
                            binding.ivCenterLogo.setImageBitmap(bitmap)
                        }
                    }
                }
                CAMERA_CAPTURE_REQUEST -> {

                    val bitmap = data!!.extras?.get("data") as? Bitmap
                    bitmap?.let { bmp ->
                        binding.ivCenterLogo.setImageBitmap(bmp)
                        photoFile = saveBitmapToFile(bmp)
                    } ?: run {
                        ToastUtils.errorToast(this, "Failed to capture image")
                    }
                }
            }
        }

        ContactPickerHelper.handleContactResult(this,requestCode,resultCode,data,object : ContactPickerHelper.ContactPickerListener{
            override fun onContactSelected(contactName: String, contactNo: String) {
                Log.d("TAG", "onContactSelected : $contactName --> $contactNo")
                var formattedContactNo = contactNo.replace("\\s".toRegex(), "")
                formattedContactNo = formattedContactNo.replace(Regex("^\\+?91"), "")
                binding.etName.setText(contactName)
                binding.etMobileNo.setText(formattedContactNo)
            }

            override fun onContactPickerError(error: String) {
                Log.d("TAG", "onContactPickerError : $error")
            }
        })
    }

    private fun saveBitmapToFile(bitmap: Bitmap): File? {
        return try {
            val storageDir = getExternalFilesDir(null)
            val file = File.createTempFile("JPEG_${System.currentTimeMillis()}_", ".jpg", storageDir)
            val outputStream = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream)
            outputStream.flush()
            outputStream.close()
            file
        } catch (e: IOException) {
            Log.e("TAG", "Error saving bitmap to file: ${e.message}")
            null
        }
    }

    private fun uriToFile(uri: Uri): File? {
        return try {
            val inputStream = contentResolver.openInputStream(uri)
            val file = createImageFile()
            file?.let {
                val outputStream = FileOutputStream(it)
                inputStream?.copyTo(outputStream)
                outputStream.close()
                inputStream?.close()
                it
            }
        } catch (e: Exception) {
            Log.e("TAG", "Error converting URI to File: ${e.message}")
            null
        }
    }

    private fun createImageFile(): File? {
        return try {
            val storageDir = getExternalFilesDir(null)
            File.createTempFile("JPEG_${System.currentTimeMillis()}_", ".jpg", storageDir)
        } catch (ex: IOException) {
            Log.e("TAG", "Error creating image file: ${ex.message}")
            null
        }
    }

    private fun settingsApiSet(view: View,selectedId : Int,validationMsg : String){
        val map = HashMap<String, String>()
        map["SDId"] = PreferenceUtils.getString(AppConstants.PREF_SD_ID) ?: ""
        if(selectedWeighingScaleId != -1){
            map["WeighingScaleFormat"] = selectedWeighingScaleId.toString()
        }
        if(selectedFatFormatId != -1){
            map["FatFormat"] = selectedFatFormatId.toString()
        }
        if(selectedSNFFormatId != -1) {
            map["SNFFormat"] = selectedSNFFormatId.toString()
        }
        if(selectedCLRFormatId != -1){
            map["CLRFormat"] = selectedCLRFormatId.toString()
        }

        if (view.isVisible){

            if(selectedId == -1){

                ToastUtils.errorToast(this@OtherSettingDetailsActivity,validationMsg)

            }else{

                if(CommonUtils.checkInternet(this)){
                    settingsViewModel.updateSettings(this@OtherSettingDetailsActivity,map.toMap())
                }else{
                    ToastUtils.showNoInternetToast(this)
                }
            }
        }
    }


}