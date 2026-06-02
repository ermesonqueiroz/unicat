package com.github.ermesonqueiroz.unicat.domain

import java.io.Serializable

data class Post(
    var id: String = "",
    var username: String = "",
    var message: String = "",
    var photo_path: String = "",
    var user_id: String = "",
    var likes_count: Int = 0,
    var avatar_bg_color: String = "#E8F0FB",
    var timestamp: com.google.firebase.Timestamp? = null,
    var latitude: Double? = null,
    var longitude: Double? = null,
    var cat_id: String = ""
) : Serializable