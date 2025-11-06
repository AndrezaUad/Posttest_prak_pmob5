package com.za.posttestprakpmob5.data

data class Post(
    var id: Int,
    var username: String,
    var caption: String,
    var imageRes: Int? = null,
    var imageUri: String? = null
)
