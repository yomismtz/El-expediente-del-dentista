package com.yomismtz.expedientedeldentista.ui

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.CipherInputStream
import javax.crypto.CipherOutputStream
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/** AES-GCM encrypted-at-rest storage for clinical image attachments. */
internal class ClinicalFileVault(context: Context) {
    private val app = context.applicationContext
    private val alias = "expediente_dentista_files_v1"

    fun isEncryptedFile(file: File): Boolean =
        file.isFile && file.name.endsWith(".enc", ignoreCase = true)

    fun encryptFile(source: File, destination: File): Boolean = runCatching {
        require(source.isFile && source.length() > 0L)
        require(source.canonicalFile != destination.canonicalFile)
        destination.parentFile?.let { check(it.exists() || it.mkdirs()) }
        val temp = File(destination.parentFile, ".${destination.name}.tmp")
        try {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, secretKey())
            FileOutputStream(temp).use { raw ->
                raw.write(cipher.iv)
                CipherOutputStream(raw, cipher).use { encrypted ->
                    FileInputStream(source).use { input -> input.copyTo(encrypted) }
                }
            }
            check(temp.isFile && temp.length() > 28L)
            val verified = File(temp.parentFile, ".${temp.name}.verify")
            try {
                decryptFileTo(temp, verified)
                check(verified.length() == source.length())
            } finally {
                verified.delete()
            }
            if (destination.exists()) check(destination.delete())
            check(temp.renameTo(destination)) { "No se pudo finalizar el archivo cifrado." }
            true
        } finally {
            temp.delete()
        }
    }.getOrDefault(false)

    fun decryptToCache(encrypted: File): File? = runCatching {
        require(isEncryptedFile(encrypted))
        val output = File(app.cacheDir, "clinical_dec_${encrypted.nameWithoutExtension}.tmp")
        if (output.exists()) check(output.delete())
        decryptFileTo(encrypted, output)
        check(output.isFile && output.length() > 0L)
        output
    }.getOrNull()

    private fun decryptFileTo(encrypted: File, output: File) {
        FileInputStream(encrypted).use { raw ->
            val iv = ByteArray(12)
            var offset = 0
            while (offset < iv.size) {
                val count = raw.read(iv, offset, iv.size - offset)
                check(count > 0) { "Archivo cifrado incompleto." }
                offset += count
            }
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, secretKey(), GCMParameterSpec(128, iv))
            CipherInputStream(raw, cipher).use { input ->
                FileOutputStream(output).use { target -> input.copyTo(target) }
            }
        }
    }

    private fun secretKey(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(alias, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(
                alias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .setUserAuthenticationRequired(false)
                .build()
        )
        return generator.generateKey()
    }
}
