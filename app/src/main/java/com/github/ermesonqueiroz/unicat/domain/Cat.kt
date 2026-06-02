package com.github.ermesonqueiroz.unicat.domain

import java.io.Serializable

data class Cat(
    var id: String = "",
    val name: String = "",
    val description: String = "",
    val neutered: Boolean = false,
    val vaccinated: Boolean = false,
    val photo_path: String = "",
    val last_lat: Double? = null,
    val last_lng: Double? = null
) : Serializable
