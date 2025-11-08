package com.app.saraldairy.ui.activities.center_info

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.util.Log
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.saraldairy.R
import com.app.saraldairy.databinding.ActivityAddCenterUserBinding
import com.app.saraldairy.models.SearchableSpinnerModel
import com.app.saraldairy.models.UserPermissionChild
import com.app.saraldairy.models.UserPermissionModel
import com.app.saraldairy.ui.activities.BaseActivity
import com.app.saraldairy.ui.adapters.SpinnerAdapter
import com.app.saraldairy.ui.adapters.UserPermissionAdapter
import com.app.saraldairy.utils.AppConstants


class AddCenterUserActivity : BaseActivity() {
    private lateinit var binding : ActivityAddCenterUserBinding
    val PICK_CONTACT: Int = 1
    private var type : String = ""

    val listUserPermission = listOf(
        UserPermissionModel("Center Level", children = listOf(
            UserPermissionChild("Collection View"),
            UserPermissionChild("Collection Add"),
            UserPermissionChild("Collection Update"),
            UserPermissionChild("Collection Delete"),
            UserPermissionChild("Bulk Delete"),
            UserPermissionChild("Shift Time Restrictions")
        )),
        UserPermissionModel("Farmer", children = listOf(
            UserPermissionChild("Farmer View"),
            UserPermissionChild("Farmer Add"),
            UserPermissionChild("Farmer Update")
        ))
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddCenterUserBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if(intent != null){
            type = intent.getStringExtra(AppConstants.USER_PERMISSION_SETTING).toString()
        }
        initView()
        setListeners()

    }

    private fun initView(){

        if(type == AppConstants.TYPE_USER_PERMISSION_ADD){
            binding.llAddUser.visibility = View.VISIBLE
            binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.add_user)
        }else if(type == AppConstants.TYPE_USER_PERMISSION_UPDATE){
            binding.llAddUser.visibility = View.VISIBLE
            binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.update_user_permissions)
            binding.layoutToolbar.ivDelete.visibility = View.VISIBLE
        }else if(type == AppConstants.TYPE_USER_PERMISSION_OWNER_DETAIL){
            binding.llAddUserViews.visibility = View.GONE
            binding.llAddUser.visibility = View.GONE
            binding.llUpdateUser.visibility = View.GONE
            binding.llDetailOwner.visibility = View.VISIBLE
            binding.layoutToolbar.tvToolbarTitle.text = getString(R.string.user_permissions)
        }

        binding.rvUserPermission.layoutManager = LinearLayoutManager(this,LinearLayoutManager.VERTICAL,false)
        binding.rvUserPermission.adapter = UserPermissionAdapter(this, emptyList())

        binding.spinnerDataAccess.searchableSpinner.setTitle(getString(R.string.data_access_collections))

        val dataAccessArr = resources.getStringArray(R.array.data_access_arr)
        val dataAccessList = dataAccessArr.map { it -> SearchableSpinnerModel(it) }
        val collectionAdapter = SpinnerAdapter(this, dataAccessList)
        binding.spinnerDataAccess.searchableSpinner.adapter = collectionAdapter

    }

    private fun setListeners(){
        binding.layoutToolbar.ivBack.setOnClickListener {
            finish()
        }
        binding.ivContactBook.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI)
            startActivityForResult(intent, PICK_CONTACT)
        }
    }

    @SuppressLint("Range")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        when(requestCode){
            PICK_CONTACT ->
                if(resultCode == RESULT_OK){
                    var contactData : Uri = data?.data!!
                    var cursor = managedQuery(contactData,null,null,null,null)
                    if(cursor.moveToNext()){
                        var id = cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.Contacts._ID))
                        var hasPhone = cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.Contacts.HAS_PHONE_NUMBER))
                        if(hasPhone.equals("1")){
                            var phoneCursor = contentResolver.query(
                                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,null,
                                ContactsContract.CommonDataKinds.Phone.CONTACT_ID + " = " + id,
                                null,null
                            )
                            if (phoneCursor != null) {
                                phoneCursor.moveToFirst()
                                var contactNo = phoneCursor.getString(phoneCursor.getColumnIndex("data1"))
                                Log.d("TAG", "onActivityResult ContactNo : + $contactNo")
                            }

                            val name: String =
                                cursor.getString(cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME))
                            Log.d("TAG", "onActivityResult ContactName : + $name")
                        }
                    }
                }
        }
    }
}