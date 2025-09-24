package com.example.gorilapp.features.passwordmanager.data

import kotlinx.serialization.Serializable

@Serializable
data class PasswordData(
    val id: String,
    val username: String = "",
    val password: String = ""
)

@Serializable
data class PasswordStore(
    val linkedin: List<PasswordData> = emptyList(),
    val facebook: List<PasswordData> = emptyList(),
    val instagram: List<PasswordData> = emptyList()
)