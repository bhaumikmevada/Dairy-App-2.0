package com.app.saraldairy.ui.activities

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
import android.widget.AdapterView
import android.widget.RadioButton
import android.widget.Toast
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityProfileUpdateBinding
import com.app.saraldairy.databinding.DialogImageSelectionBinding
import com.app.saraldairy.models.GetUserByIdModel
import com.app.saraldairy.models.GetVillageModel
import com.app.saraldairy.models.SearchableSpinnerModel
import com.app.saraldairy.models.UserDropDownModel
import com.app.saraldairy.ui.adapters.SpinnerAdapter
import com.app.saraldairy.utils.AppConstants
import com.app.saraldairy.utils.CommonUtils
import com.app.saraldairy.utils.ContactPickerHelper
import com.app.saraldairy.utils.PreferenceUtils
import com.app.saraldairy.utils.ToastUtils
import com.app.saraldairy.utils.Validations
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

class ProfileUpdateActivity : BaseActivity() {

    private lateinit var binding: ActivityProfileUpdateBinding
    private var stateList = arrayListOf<UserDropDownModel.UserDropDownData.State>()
    private var districtList = arrayListOf<UserDropDownModel.UserDropDownData.District>()
    private var talukaList = arrayListOf<UserDropDownModel.UserDropDownData.SubDistricts>()
    private var villageList = arrayListOf<GetVillageModel.Data>()
    private var gender = ""
    private var getProfileData: GetUserByIdModel.Data? = null
    private var selectedDistrictList: List<SearchableSpinnerModel> = emptyList()
    private var selectedTalukaList: List<SearchableSpinnerModel> = emptyList()
    private val PICK_IMAGE_REQUEST = 1
    private val CAMERA_CAPTURE_REQUEST = 2
    private var photoFile: File? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileUpdateBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        initializeDropdowns()
        setListeners()
        observeDropDownApi()
        observeGetVillageApi()
        spinnerListeners()
        observeUpdate()
        observeGetById()
        observeProfileUpload()

        if (CommonUtils.checkInternet(this)) {
            getDropDownApi()
        } else {
            ToastUtils.showNoInternetToast(this)
        }
    }

    private fun observeProfileUpload(){

        authViewModel.uploadUserProfileResult.observe(this){response ->

            if(response.issuccessful){

//                ToastUtils.successToast(this@ProfileUpdateActivity,response.message)
                finish()

            }else{
                ToastUtils.errorToast(this@ProfileUpdateActivity,response.message)
            }

        }

    }

    private fun uploadProfile(){
        val requestFile = photoFile?.asRequestBody("image/jpeg".toMediaTypeOrNull())
        val userId = PreferenceUtils.getString(AppConstants.PREF_USER_ID) ?: ""
        val userIdPart = MultipartBody.Part.createFormData("UserId", userId)
        val body = MultipartBody.Part.createFormData("Image", photoFile?.name,
            requestFile!!
        )

        authViewModel.uploadUserProfile(this@ProfileUpdateActivity,userIdPart,body)
    }

    private fun observeUpdate() {
        authViewModel.updateUserListResult.observe(this) { response ->
            try {
                if (response.issuccessful) {
                    ToastUtils.successToast(this, response.message)
                    // Instead of finish(), refresh the profile data
                    uploadProfile()
//                    if (CommonUtils.checkInternet(this)) {
//                        getUserById() // Re-fetch profile to update spinners
//                    } else {
//                        ToastUtils.showNoInternetToast(this)
//                    }
                } else {
                    ToastUtils.errorToast(this, response.message)
                }
            } catch (ex: Exception) {
                ex.printStackTrace()
            }
        }
    }

    private fun initializeDropdowns() {
        val statePlaceholder = listOf(SearchableSpinnerModel(getString(R.string.select_state), 0))
        val stateAdapter = SpinnerAdapter(this, statePlaceholder)
        binding.spinnerState.searchableSpinner.adapter = stateAdapter

        val districtPlaceholder = listOf(SearchableSpinnerModel(getString(R.string.select_district), 0))
        val districtAdapter = SpinnerAdapter(this, districtPlaceholder)
        binding.spinnerDistinct.searchableSpinner.adapter = districtAdapter

        val talukaPlaceholder = listOf(SearchableSpinnerModel(getString(R.string.select_taluka), 0))
        val talukaAdapter = SpinnerAdapter(this, talukaPlaceholder)
        binding.spinnerTaluka.searchableSpinner.adapter = talukaAdapter

        val villagePlaceholder = listOf(SearchableSpinnerModel(getString(R.string.select_village), 0))
        val villageAdapter = SpinnerAdapter(this, villagePlaceholder)
        binding.spinnerVillage.searchableSpinner.adapter = villageAdapter
    }

    private fun spinnerListeners() {
        binding.spinnerState.searchableSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (position != 0) {
                    val selectedStateId = stateList[position].StateId
                    getDistrictDropDown(selectedStateId)
                }
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }

        binding.spinnerDistinct.searchableSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (position != 0 && position < selectedDistrictList.size) {
                    val selectedDistrict = selectedDistrictList[position]
                    Log.d("TAG", "Selected District Name: ${selectedDistrict.name}, ID: ${selectedDistrict.id}")
                    getTalukaDropDown(selectedDistrict.id)
                }
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }

        binding.spinnerTaluka.searchableSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (position != 0 && position < selectedTalukaList.size) {
                    val selectedTaluka = selectedTalukaList[position]
                    Log.d("TAG", "Selected Taluka Name: ${selectedTaluka.name}, ID: ${selectedTaluka.id}")
                    if (CommonUtils.checkInternet(this@ProfileUpdateActivity)) {
                        getVillageApi(selectedTaluka.id)
                    } else {
                        ToastUtils.showNoInternetToast(this@ProfileUpdateActivity)
                    }
                }
            }

            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }
    }

    private fun getDistrictDropDown(stateId: Int) {
        val filterDistrict = districtList.filter { it.StateId == stateId }
        selectedDistrictList = mutableListOf<SearchableSpinnerModel>().apply {
            add(SearchableSpinnerModel(getString(R.string.select_district), 0))
            addAll(filterDistrict.map { SearchableSpinnerModel(it.District, it.DistrictId) })
        }
        val districtAdapter = SpinnerAdapter(this, selectedDistrictList)
        binding.spinnerDistinct.searchableSpinner.adapter = districtAdapter

        getProfileData?.let { data ->
            val selectedDistrictIndex = selectedDistrictList.indexOfFirst { it.id == data.DistrictId }
            if (selectedDistrictIndex != -1) {
                binding.spinnerDistinct.searchableSpinner.setSelection(selectedDistrictIndex)
                getTalukaDropDown(data.DistrictId)
            }
        }
    }

    private fun getTalukaDropDown(districtId: Int) {
        val filterSubDistrict = talukaList.filter { it.DistrictId == districtId }
        selectedTalukaList = mutableListOf<SearchableSpinnerModel>().apply {
            add(SearchableSpinnerModel(getString(R.string.select_taluka), 0))
            addAll(filterSubDistrict.map { SearchableSpinnerModel(it.SubDistrict, it.SubDistrictId) })
        }
        val talukaAdapter = SpinnerAdapter(this, selectedTalukaList)
        binding.spinnerTaluka.searchableSpinner.adapter = talukaAdapter

        getProfileData?.let { data ->
            val selectedTalukaIndex = selectedTalukaList.indexOfFirst { it.id == data.SubDistrictId }
            if (selectedTalukaIndex != -1) {
                binding.spinnerTaluka.searchableSpinner.setSelection(selectedTalukaIndex)
                getVillageApi(data.SubDistrictId)
            }
        }
    }

    private fun observeGetVillageApi() {
        authViewModel.villageListResult.observe(this) { response ->
            response?.let {
                try {
                    if (it.issuccessful) {
                        villageList.clear()
                        villageList.addAll(it.data)
                        val villageItems = mutableListOf(SearchableSpinnerModel(getString(R.string.select_village), 0))
                        villageItems.addAll(it.data.map { SearchableSpinnerModel(it.Village, it.VillageId) })
                        val villageAdapter = SpinnerAdapter(this, villageItems)
                        binding.spinnerVillage.searchableSpinner.adapter = villageAdapter

                        getProfileData?.let { data ->
                            val selectedVillageIndex = villageItems.indexOfFirst { it.id == data.VillageId }
                            if (selectedVillageIndex != -1) {
                                binding.spinnerVillage.searchableSpinner.setSelection(selectedVillageIndex)
                            }
                        }
                    } else {
                        Log.d("TAG", "observeGetVillageApi: ${it.message}")
                        ToastUtils.errorToast(this, it.message)
                    }
                } catch (ex: Exception) {
                    ex.printStackTrace()
                }
            }
        }
    }

    private fun getVillageApi(subDistrictId: Int) {
        val map = HashMap<String, String>()
        map["SubDistrictId"] = subDistrictId.toString()
        authViewModel.getVillage(this, map)
    }

    private fun observeDropDownApi() {
        authViewModel.userDropDownListResult.observe(this) { response ->
            response?.let {
                try {
                    if (it.issuccessful) {
                        stateList.clear()
                        stateList.add(0, UserDropDownModel.UserDropDownData.State(0, getString(R.string.select_state), 0))
                        stateList.addAll(it.data.states)
                        districtList.clear()
                        districtList.addAll(it.data.districts)
                        talukaList.clear()
                        talukaList.addAll(it.data.subDistricts)

                        val stateItems = stateList.map { SearchableSpinnerModel(it.State, it.StateId) }
                        val stateAdapter = SpinnerAdapter(this, stateItems)
                        binding.spinnerState.searchableSpinner.adapter = stateAdapter

                        // Trigger profile fetch after dropdowns are loaded
                        if (CommonUtils.checkInternet(this)) {
                            getUserById()
                        } else {
                            ToastUtils.showNoInternetToast(this)
                        }
                    } else {
                        Log.d("TAG", "observeDropDownApi: ${it.message}")
                        ToastUtils.errorToast(this, it.message)
                    }
                } catch (ex: Exception) {
                    ex.printStackTrace()
                }
            }
        }
    }

    private fun getDropDownApi() {
        authViewModel.getUserDropdown(this)
    }

    private fun getUserById() {
        val map = HashMap<String, String>()
        map["UserName"] = PreferenceUtils.getString(AppConstants.PREF_USER_NAME)
        authViewModel.getUserById(this, map)
    }

    private fun observeGetById() {
        authViewModel.getUserByIdListResult.observe(this) { response ->
            try {
                if (response.issuccessful) {
                    getProfileData = response.data
                    getProfileData?.let { data ->
                        binding.etFirstName.setText(data.FirstName)
                        binding.etLastName.setText(data.LastName)

                        // Set State
                        val selectedStateIndex = stateList.indexOfFirst { it.StateId == data.StateId }
                        if (selectedStateIndex != -1) {
                            binding.spinnerState.searchableSpinner.setSelection(selectedStateIndex)
                            getDistrictDropDown(data.StateId)
                        }

                        // Gender
                        if (data.Gender.isNotEmpty()) {
                            gender = data.Gender
                            binding.maleRadioButton.isChecked = data.Gender.equals("Male", true)
                            binding.femaleRadioButton.isChecked = data.Gender.equals("Female", true)
                        }
                    }
                } else {
                    ToastUtils.errorToast(this, response.message)
                }
            } catch (ex: Exception) {
                ex.printStackTrace()
            }
        }
    }

    private fun initView() {
        binding.spinnerState.searchableSpinner.setTitle(getString(R.string.select_state))
        binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.update_profile)
    }

    private fun setListeners() {

        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }

        binding.editIcon.setOnClickListener {
            Dexter.withContext(this@ProfileUpdateActivity)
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
                            Toast.makeText(this@ProfileUpdateActivity, "permission denied", Toast.LENGTH_SHORT).show()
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

        binding.genderRadioGroup.setOnCheckedChangeListener { _, checkedId ->
            val selectedRadioButton = findViewById<RadioButton>(checkedId)
            gender = selectedRadioButton?.text.toString() ?: ""
        }

        binding.btnUpdate.setOnClickListener {
            if (Validations.validateEmptyField(binding.etFirstName, binding.tlFirstName, getString(R.string.validation_first_name)) &&
                Validations.validateEmptyField(binding.etLastName, binding.tlLastName, getString(R.string.validation_last_name))
            ) {
                if (gender.isEmpty()) {
                    ToastUtils.errorToast(this, getString(R.string.validation_select_gender))
                } else if (binding.spinnerState.searchableSpinner.selectedItemPosition == 0) {
                    ToastUtils.errorToast(this, getString(R.string.select_state))
                } else if (binding.spinnerDistinct.searchableSpinner.selectedItemPosition == 0) {
                    ToastUtils.errorToast(this, getString(R.string.select_district))
                } else if (binding.spinnerTaluka.searchableSpinner.selectedItemPosition == 0) {
                    ToastUtils.errorToast(this, getString(R.string.select_taluka))
                } else if (binding.spinnerVillage.searchableSpinner.selectedItemPosition == 0) {
                    ToastUtils.errorToast(this, getString(R.string.select_village))
                } else {
                    if (CommonUtils.checkInternet(this)) {
                        val map = HashMap<String, String>()
                        map["UserName"] = PreferenceUtils.getString(AppConstants.PREF_USER_NAME)
                        map["FirstName"] = binding.etFirstName.text.toString()
                        map["LastName"] = binding.etLastName.text.toString()
                        map["CountryId"] = "1"
                        map["StateId"] = stateList[binding.spinnerState.searchableSpinner.selectedItemPosition].StateId.toString()
                        map["DistrictId"] = selectedDistrictList[binding.spinnerDistinct.searchableSpinner.selectedItemPosition].id.toString()
                        map["SubDistrictId"] = selectedTalukaList[binding.spinnerTaluka.searchableSpinner.selectedItemPosition].id.toString()
                        map["VillageId"] = villageList[binding.spinnerVillage.searchableSpinner.selectedItemPosition - 1].VillageId.toString() // Adjust index due to placeholder
                        map["Gender"] = gender
                        map["UserId"] = PreferenceUtils.getString(AppConstants.PREF_USER_ID)
                        authViewModel.updateUser(this, map)
                    } else {
                        ToastUtils.showNoInternetToast(this)
                    }
                }
            }
        }
    }

    private fun showImageDialog(){

        val dialog = Dialog(this@ProfileUpdateActivity)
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
                            binding.profileImage.setImageBitmap(bitmap)
                        }
                    }
                }
                CAMERA_CAPTURE_REQUEST -> {
                    val bitmap = data!!.extras?.get("data") as? Bitmap
                    bitmap?.let { bmp ->
                        binding.profileImage.setImageBitmap(bmp)
                        photoFile = saveBitmapToFile(bmp)
                    } ?: run {
                        ToastUtils.errorToast(this, "Failed to capture image")
                    }
                }
            }
        }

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
}