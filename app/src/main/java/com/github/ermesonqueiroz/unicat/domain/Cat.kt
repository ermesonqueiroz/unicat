package com.github.ermesonqueiroz.unicat.domain

import java.io.Serializable

data class Cat(
    var id: String = "",
    val name: String = "",
    val description: String = "",
    val neutered: Boolean = false,
    val vaccinated: Boolean = false,
    val photo_path: String = ""
) : Serializable
