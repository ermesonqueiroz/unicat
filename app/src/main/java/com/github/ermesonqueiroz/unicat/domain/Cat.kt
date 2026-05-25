package com.github.ermesonqueiroz.unicat.domain

data class Cat(
    var id: String = "",
    val name: String = "",
    val description: String = "",
    val neutered: Boolean = false,
    val vaccinated: Boolean = false,
    val photo_path: String = ""
)
