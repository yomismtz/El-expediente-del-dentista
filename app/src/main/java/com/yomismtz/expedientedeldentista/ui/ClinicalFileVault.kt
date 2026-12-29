package com.yomismtz.expedientedeldentista.ui

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.KeyStore
import javax.crypto.Cipher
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
            FileOutputStream(temp).use { output ->
                output.write(cipher.iv)
                FileInputStream(source).use { input ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        val encrypted = cipher.update(buffer, 0, count)
                        if (encrypted != null) output.write(encrypted)
                    }
                }
                output.write(cipher.doFinal())
                output.fd.sync()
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
        FileInputStream(encrypted).use { input ->
            val iv = ByteArray(12)
            var offset = 0
            while (offset < iv.size) {
                val count = input.read(iv, offset, iv.size - offset)
                check(count > 0) { "Archivo cifrado incompleto." }
                offset += count
            }
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, secretKey(), GCMParameterSpec(128, iv))
            FileOutputStream(output).use { target ->
                val buffer = ByteArray(64 * 1024)
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    val plaintext = cipher.update(buffer, 0, count)
                    if (plaintext != null) target.write(plaintext)
                }
                // doFinal verifies the GCM authentication tag; tampering throws here.
                target.write(cipher.doFinal())
                target.fd.sync()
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
