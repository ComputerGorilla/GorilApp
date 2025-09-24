package com.example.gorilapp.features.passwordmanager.data

import androidx.datastore.core.Serializer
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream


object PasswordStoreSerializer : Serializer<PasswordStore> {
    override val defaultValue: PasswordStore = PasswordStore()

    override suspend fun readFrom(input: InputStream): PasswordStore {
        return try {
            Json.decodeFromString(
                deserializer = PasswordStore.serializer(),
                string = input.readBytes().decodeToString()
            )
        } catch (e: Exception) {
            e.printStackTrace()
            defaultValue
        }
    }

    override suspend fun writeTo(t: PasswordStore, output: OutputStream) {
        output.write(
            Json.encodeToString(
                serializer = PasswordStore.serializer(),
                value = t
            ).encodeToByteArray()
        )
    }
}
