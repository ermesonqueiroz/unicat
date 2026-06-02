package com.github.ermesonqueiroz.unicat.domain

import java.io.Serializable

data class Notification(
    var id: String = "",
    val userId: String = "",
    val title: String = "",
    val message: String = "",
    val type: String = "general", // "status_update", "like", "sponsorship", "new_cat"
    val timestamp: com.google.firebase.Timestamp? = null,
    var read: Boolean = false,
    val icon: String = "🔔"
) : Serializable