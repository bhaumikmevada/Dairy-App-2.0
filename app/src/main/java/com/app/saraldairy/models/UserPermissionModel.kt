package com.app.saraldairy.models

data class UserPermissionModel (
    val name : String,
    var isParentSelected : Boolean = false,
    val children : List<UserPermissionChild>
)
data class UserPermissionChild(
    val title:String,
    var isChildSelected : Boolean = false,
)