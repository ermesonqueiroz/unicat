package com.github.ermesonqueiroz.unicat.domain

enum class UserRole(val role: String) {
    ADMIN("admin"),
    CUSTOMER("customer");

    companion object {
        fun fromValue(value: String): UserRole? {
            return entries.find { it.role.equals(value, ignoreCase = true) }
        }
    }
}
