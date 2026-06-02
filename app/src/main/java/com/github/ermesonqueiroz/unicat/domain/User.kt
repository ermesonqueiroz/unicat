package com.github.ermesonqueiroz.unicat.domain

import java.io.Serializable

data class User(
    var id: String = "",
    val full_name: String = "",
    val role: String = "customer",
    var is_active: Boolean = true,
    val affiliates_count: Int = 0,
    val created_at: com.google.firebase.Timestamp? = null
) : Serializable