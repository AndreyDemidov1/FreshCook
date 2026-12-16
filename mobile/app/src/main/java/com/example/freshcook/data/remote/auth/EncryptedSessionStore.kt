package com.example.freshcook.data.remote.auth

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton

/** Session data persisted for restoring authentication after an app restart. */
@Serializable
data class StoredSession(
    val accessToken: String,
    val refreshToken: String,
    val expiresAt: Long,
    val userId: String,
    val email: String,
    val displayName: String,
)

/** Contract for reading, writing and clearing persisted authentication sessions. */
interface SessionStore {
    /** Reads the stored session, if available. */
    fun read(): StoredSession?

    /** Persists session information. */
    fun write(session: StoredSession)

    /** Removes stored session information. */
    fun clear()
}

/** Android Keystore (AES/GCM); в SharedPreferences записываются только IV и шифртекст. */
@Singleton
class EncryptedSessionStore
    @Inject
    constructor(
        @ApplicationContext context: Context,
        private val json: Json,
    ) : SessionStore {
        private val prefs = context.getSharedPreferences("freshcook_secure_session", Context.MODE_PRIVATE)
        private val alias = "freshcook_session_aes_v1"

        private fun key(): SecretKey {
            val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            val existing = store.getKey(alias, null) as? SecretKey
            if (existing != null) return existing
            val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
            generator.init(
                KeyGenParameterSpec
                    .Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .build(),
            )
            return generator.generateKey()
        }

        /** Reads the stored session, if available. */
        override fun read(): StoredSession? {
            val encoded = prefs.getString("session", null) ?: return null
            return try {
                val bytes = Base64.decode(encoded, Base64.NO_WRAP)
                if (bytes.size <= 12) return null
                val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, bytes.copyOfRange(0, 12)))
                json.decodeFromString<StoredSession>(
                    String(cipher.doFinal(bytes.copyOfRange(12, bytes.size)), Charsets.UTF_8),
                )
            } catch (_: Exception) {
                // Например, ключ Android Keystore был удалён после восстановления резервной копии.
                clear()
                null
            }
        }

        /** Persists session information. */
        override fun write(session: StoredSession) {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, key())
            val payload = cipher.iv + cipher.doFinal(json.encodeToString(session).toByteArray(Charsets.UTF_8))
            check(prefs.edit().putString("session", Base64.encodeToString(payload, Base64.NO_WRAP)).commit()) {
                "Не удалось сохранить сессию"
            }
        }

        /** Removes stored session information. */
        override fun clear() {
            prefs.edit { remove("session") }
        }
    }
