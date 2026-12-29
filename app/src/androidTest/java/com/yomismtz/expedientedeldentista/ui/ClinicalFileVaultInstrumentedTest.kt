package com.yomismtz.expedientedeldentista.ui

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ClinicalFileVaultInstrumentedTest {
    @Test
    fun encryptsClinicalImageAndRejectsTamperedCiphertext() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val root = File(context.cacheDir, "clinical-vault-test").apply { mkdirs() }
        val source = File(root, "source.jpg")
        val encrypted = File(root, "source.jpg.enc")
        val restored = File(root, "restored.jpg")
        try {
            val original = ByteArray(32_768) { index -> (index % 251).toByte() }
            source.writeBytes(original)
            val vault = ClinicalFileVault(context)

            assertTrue(vault.encryptFile(source, encrypted))
            assertTrue(vault.isEncryptedFile(encrypted))
            val decrypted = vault.decryptToCache(encrypted)
            assertNotNull(decrypted)
            assertArrayEquals(original, decrypted!!.readBytes())

            val bytes = encrypted.readBytes()
            bytes[bytes.lastIndex] = (bytes.last().toInt() xor 0x40).toByte()
            encrypted.writeBytes(bytes)
            assertFalse("Tampered GCM payload must not be returned", vault.decryptToCache(encrypted) != null)
        } finally {
            source.delete()
            encrypted.delete()
            restored.delete()
            root.deleteRecursively()
        }
    }
}
