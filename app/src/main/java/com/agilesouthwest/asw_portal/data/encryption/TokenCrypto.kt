package com.agilesouthwest.asw_portal.data.encryption

import android.content.Context
import android.util.Base64
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.integration.android.AndroidKeysetManager

class TokenCrypto(private val context: Context) {

    private val aead: Aead = run {
        AeadConfig.register()
        AndroidKeysetManager.Builder()
            .withSharedPref(context, "tink_keyset", "tink_prefs")
            .withKeyTemplate(KeyTemplates.get("AES256_GCM"))
            .withMasterKeyUri("android-keystore://token_master_key")
            .build()
            .keysetHandle
            .getPrimitive(RegistryConfiguration.get(), Aead::class.java)
    }

    fun encrypt(plain: String, label: String): String =
        Base64.encodeToString(
            aead.encrypt(plain.toByteArray(), label.toByteArray()),
            Base64.NO_WRAP
        )

    fun decrypt(encoded: String, label: String): String =
        String(aead.decrypt(Base64.decode(encoded, Base64.NO_WRAP), label.toByteArray()))
}