package com.pgdiscovery.marketplace.core.sharedprefs

import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.core.content.edit
import com.pgdiscovery.marketplace.core.common.utils.Constants
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import timber.log.Timber
import java.nio.ByteBuffer
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

@Suppress("TooManyFunctions")
object SharedPrefsManager {
    private const val ENCRYPTED_PREFS_FILENAME = "AppPreferences_Encrypted_v2"
    private const val KEY_ALIAS = "com.pgdiscovery.marketplace_key_v1"
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val AES_MODE = "AES/GCM/NoPadding"
    private const val IV_SIZE_BYTES = 12
    private const val AUTH_TAG_SIZE_BITS = 128

    private lateinit var applicationContext: Context

    val prefs: SharedPreferences by lazy {
        checkInitialized()
        applicationContext.getSharedPreferences(ENCRYPTED_PREFS_FILENAME, Context.MODE_PRIVATE)
    }

    private val secretKey: SecretKey by lazy {
        checkInitialized()
        getOrCreateSecretKey(KEY_ALIAS)
    }

    const val PREFS_NAME = "AppPreferences"
    const val LAT = "LAT"
    const val LONG = "LONG"

    fun init(context: Context) {
        if (::applicationContext.isInitialized) {
            return
        }
        applicationContext = context.applicationContext
        try {
            secretKey // Triggers lazy loading.
        } catch (e: Exception) {
            Timber.e(e, "SharedPrefsManager.init: failed to load secret key")
        }
    }

    fun checkInitialized() {
        if (!::applicationContext.isInitialized) {
            val errorMsg = "SharedPrefsManager.init(context) must be called before use."
            Timber.e(errorMsg)
            throw IllegalStateException(errorMsg)
        }
    }

    private fun getOrCreateSecretKey(alias: String): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE)
        keyStore.load(null)

        keyStore.getKey(alias, null)?.let {
            if (it is SecretKey) {
                return it
            } else {
                Timber.w("Key found for alias $alias but not a SecretKey. Generating a new one.")
            }
        }

        val params =
            KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        keyGenerator.init(params)
        return keyGenerator.generateKey()
    }

    private fun encrypt(data: String): String? {
        if (data.isEmpty()) return ""
        try {
            val cipher = Cipher.getInstance(AES_MODE)
            cipher.init(Cipher.ENCRYPT_MODE, secretKey)
            val iv = cipher.iv
            if (iv == null || iv.size != IV_SIZE_BYTES) {
                Timber.w("encrypt: unexpected IV size=${iv?.size}")
                return null
            }
            val plaintextBytes = data.toByteArray(StandardCharsets.UTF_8)
            val ciphertextBytes = cipher.doFinal(plaintextBytes)
            val byteBuffer = ByteBuffer.allocate(iv.size + ciphertextBytes.size)
            byteBuffer.put(iv)
            byteBuffer.put(ciphertextBytes)
            return Base64.encodeToString(byteBuffer.array(), Base64.NO_WRAP)
        } catch (e: Exception) {
            Timber.e(e, "encrypt failed")
            return null
        }
    }

    fun decrypt(encryptedDataWithIvString: String?): String? {
        if (encryptedDataWithIvString.isNullOrEmpty()) return encryptedDataWithIvString
        try {
            val combinedIvCiphertext = Base64.decode(encryptedDataWithIvString, Base64.NO_WRAP)
            if (combinedIvCiphertext.size < IV_SIZE_BYTES) {
                Timber.w("decrypt: payload too short")
                return null
            }
            val iv = ByteArray(IV_SIZE_BYTES)
            val ciphertextBytes = ByteArray(combinedIvCiphertext.size - IV_SIZE_BYTES)
            System.arraycopy(combinedIvCiphertext, 0, iv, 0, IV_SIZE_BYTES)
            System.arraycopy(combinedIvCiphertext, IV_SIZE_BYTES, ciphertextBytes, 0, ciphertextBytes.size)
            val cipher = Cipher.getInstance(AES_MODE)
            val gcmParameterSpec = GCMParameterSpec(AUTH_TAG_SIZE_BITS, iv)
            cipher.init(Cipher.DECRYPT_MODE, secretKey, gcmParameterSpec)
            val decryptedBytes = cipher.doFinal(ciphertextBytes)
            return String(decryptedBytes, StandardCharsets.UTF_8)
        } catch (e: AEADBadTagException) {
            Timber.e(e, "decrypt: AEADBadTagException")
            return null
        } catch (e: Exception) {
            Timber.e(e, "decrypt failed")
            return null
        }
    }

    fun setInt(key: String, value: Int) {
        checkInitialized()
        encrypt(value.toString())?.let {
            prefs.edit { putString(key, it) }
        } ?: Timber.w("setInt: Encryption failed for key $key, value $value. Not saving.")
    }

    fun getInt(key: String, defaultValue: Int = -1): Int {
        checkInitialized()
        val encryptedValue = prefs.getString(key, null)
        if (encryptedValue == null && !prefs.contains(key)) {
            return defaultValue
        }
        val decrypted = decrypt(encryptedValue)
        return decrypted?.toIntOrNull() ?: defaultValue.also {
            if (encryptedValue != null) {
                Timber.w("getInt: key=$key, decryption/parse failed, returning defaultValue=$defaultValue")
            }
        }
    }

    fun setStr(key: String, value: String?) {
        checkInitialized()
        if (value == null) {
            prefs.edit { remove(key) }
            return
        }
        encrypt(value)?.let {
            prefs.edit { putString(key, it) }
        } ?: Timber.w("setStr: Encryption failed for key $key. Not saving.")
    }

    fun getStr(key: String): String? = getStr(key, null)

    fun getStr(key: String, defaultValue: String?): String? {
        checkInitialized()
        val encryptedValue = prefs.getString(key, null)
        if (encryptedValue == null && !prefs.contains(key)) {
            return defaultValue
        }
        val decrypted = decrypt(encryptedValue)
        return decrypted ?: defaultValue.also {
            if (encryptedValue != null) {
                Timber.w("getStr: key=$key, decryption failed, returning defaultValue")
            }
        }
    }

    fun setBool(key: String, value: Boolean) {
        checkInitialized()
        encrypt(value.toString())?.let {
            Timber.d("setBool: Encrypted value for key '$key'")
            prefs.edit(commit = true) { putString(key, it) }
        } ?: Timber.w("setBool: Encryption failed for key '$key', value '$value'. Not saving.")
    }

    fun getBool(key: String, defaultValue: Boolean = false): Boolean {
        checkInitialized()
        val encryptedValue = prefs.getString(key, null)
        Timber.d("getBool: For key '$key', encryptedValue present=${encryptedValue != null}")

        if (encryptedValue == null && !prefs.contains(key)) {
            Timber.d("getBool: Key '$key' not found. Returning defaultValue ($defaultValue).")
            return defaultValue
        }

        val decrypted = decrypt(encryptedValue)
        Timber.d("getBool: For key '$key', decrypted=$decrypted")

        if (decrypted == null) {
            Timber.w("getBool: Key '$key', decryption failed. Returning defaultValue ($defaultValue).")
            return defaultValue
        }

        return decrypted.equals("true", ignoreCase = true)
    }

    fun setLong(key: String, value: Long) {
        checkInitialized()
        encrypt(value.toString())?.let {
            prefs.edit { putString(key, it) }
        } ?: Timber.w("setLong: Encryption failed for key $key, value $value. Not saving.")
    }

    fun getLong(key: String, defaultValue: Long = -1L): Long {
        checkInitialized()
        val encryptedValue = prefs.getString(key, null)
        if (encryptedValue == null && !prefs.contains(key)) {
            return defaultValue
        }
        val decrypted = decrypt(encryptedValue)
        return decrypted?.toLongOrNull() ?: defaultValue.also {
            if (encryptedValue != null) {
                Timber.w("getLong: key=$key, decryption/parse failed, returning defaultValue=$defaultValue")
            }
        }
    }

    fun setFloat(key: String, value: Float) {
        checkInitialized()
        encrypt(value.toString())?.let {
            prefs.edit { putString(key, it) }
        } ?: Timber.w("setFloat: Encryption failed for key $key, value $value. Not saving.")
    }

    fun getFloat(key: String, defaultValue: Float = -1.0f): Float {
        checkInitialized()
        val encryptedValue = prefs.getString(key, null)
        if (encryptedValue == null && !prefs.contains(key)) {
            return defaultValue
        }
        val decrypted = decrypt(encryptedValue)
        return decrypted?.toFloatOrNull() ?: defaultValue.also {
            if (encryptedValue != null) {
                Timber.w("getFloat: key=$key, decryption/parse failed, returning defaultValue=$defaultValue")
            }
        }
    }

    @PublishedApi
    internal val appJson = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    fun putJson(key: String, jsonString: String) {
        checkInitialized()
        encrypt(jsonString)?.let {
            prefs.edit { putString(key, it) }
        } ?: Timber.w("putJson: Encryption failed for key $key. Not saving.")
    }

    inline fun <reified T> put(`object`: T, key: String) {
        putJson(key, appJson.encodeToString(`object`))
    }

    inline fun <reified T> get(key: String): T? {
        checkInitialized()
        val encryptedValue = prefs.getString(key, null)
        if (encryptedValue == null && !prefs.contains(key)) {
            return null
        }
        val decryptedJson = decrypt(encryptedValue) ?: run {
            if (encryptedValue != null) {
                Timber.w("get<T>: key=$key, decryption failed, returning null")
            }
            return null
        }
        return try {
            appJson.decodeFromString<T>(decryptedJson)
        } catch (e: Exception) {
            Timber.e(e, "get<T>: JSON parsing failed for key $key. Decrypted JSON: '$decryptedJson'")
            null
        }
    }

    fun clearAll() {
        checkInitialized()
        try {
            val fcmToken = getStr(Constants.DEVICE_TOKEN)
            // Runtime permission prompts are OS-level, not session-level.
            val promptedPermissionKeys = listOf(
                Constants.PERMISSION_NOTIFICATIONS_PROMPTED,
                Constants.PERMISSION_CAMERA_PROMPTED,
            ).filter { getBool(it, false) }
            Timber.d("FCM token before clear: $fcmToken")
            prefs.edit(commit = true) { clear() }
            promptedPermissionKeys.forEach { key ->
                setBool(key, true)
            }
        } catch (e: Exception) {
            Timber.e(e, "clearAll failed")
        }
    }
}
