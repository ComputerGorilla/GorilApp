package com.example.gorilapp.features.passwordmanager

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.dataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.gorilapp.features.passwordmanager.data.PasswordData
import com.example.gorilapp.features.passwordmanager.data.PasswordStore
import com.example.gorilapp.features.passwordmanager.data.PasswordStoreSerializer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.random.Random

private val Context.dataStore: DataStore<PasswordStore> by dataStore(
    fileName = "passwords.json",
    serializer = PasswordStoreSerializer
)

class PasswordManagerViewModel(private val context: Context) : ViewModel() {

    private val _uiState = MutableStateFlow<PasswordStore?>(null)
    val uiState: StateFlow<PasswordStore?> = _uiState.asStateFlow()

    private val _selectedPlatform = MutableStateFlow<String?>(null)
    val selectedPlatform: StateFlow<String?> = _selectedPlatform.asStateFlow()

    private val _generatedPassword = MutableStateFlow("")
    val generatedPassword: StateFlow<String> = _generatedPassword.asStateFlow()

    init {
        viewModelScope.launch {
            context.dataStore.data.collect { store ->
                _uiState.value = store
            }
        }
    }

    fun selectPlatform(platform: String) {
        _selectedPlatform.value = platform
    }

    fun generatePassword(length: Int = 12) {
        val charset = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()_+-=.ñÑ"
        val newPassword = (1..length)
            .map { charset.random(Random) }
            .joinToString("")
        _generatedPassword.value = newPassword
    }

    fun addAccount(platform: String, username: String, password: String) {
        val newAccount = PasswordData(
            id = UUID.randomUUID().toString(),
            username = username,
            password = password
        )
        viewModelScope.launch {
            context.dataStore.updateData { currentStore ->
                when (platform) {
                    "linkedin" -> currentStore.copy(linkedin = currentStore.linkedin + newAccount)
                    "facebook" -> currentStore.copy(facebook = currentStore.facebook + newAccount)
                    "instagram" -> currentStore.copy(instagram = currentStore.instagram + newAccount)
                    else -> currentStore
                }
            }
        }
    }

    fun deleteAccount(platform: String, accountId: String) {
        viewModelScope.launch {
            context.dataStore.updateData { currentStore ->
                when (platform) {
                    "linkedin" -> currentStore.copy(linkedin = currentStore.linkedin.filter { it.id != accountId })
                    "facebook" -> currentStore.copy(facebook = currentStore.facebook.filter { it.id != accountId })
                    "instagram" -> currentStore.copy(instagram = currentStore.instagram.filter { it.id != accountId })
                    else -> currentStore
                }
            }
        }
    }
}

class PasswordManagerViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PasswordManagerViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PasswordManagerViewModel(context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
