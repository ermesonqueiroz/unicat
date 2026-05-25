package com.github.ermesonqueiroz.unicat.domain

data class User(
    val id: Int,
    val name: String,
    var isActive: Boolean,
    val affiliatesCount: Int
)