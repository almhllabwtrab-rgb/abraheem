package com.lawfirm.manager.util

import android.content.Context
import android.net.Uri
import com.lawfirm.manager.data.local.AppDatabase
import java.io.File
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

object EncryptedBackupManager {

    private fun getSecretKey(password: String): SecretKeySpec {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(password.toByteArray(Charsets.UTF_8))
        return SecretKeySpec(bytes, "AES")
    }

    fun exportEncryptedBackup(context: Context, destinationUri: Uri, password: String): Result<Unit> {
        return try {
            AppDatabase.closeInstance()
            val dbFile = context.getDatabasePath(AppDatabase.DB_NAME)
            val rawBytes = dbFile.readBytes()

            val cipher = Cipher.getInstance("AES")
            cipher.init(Cipher.ENCRYPT_MODE, getSecretKey(password))
            val encryptedBytes = cipher.doFinal(rawBytes)

            context.contentResolver.openOutputStream(destinationUri)?.use { out ->
                out.write(encryptedBytes)
            }
            AppDatabase.getInstance(context)
            Result.success(Unit)
        } catch (e: Exception) {
            AppDatabase.getInstance(context)
            Result.failure(e)
        }
    }

    fun importEncryptedBackup(context: Context, sourceUri: Uri, password: String): Result<Unit> {
        return try {
            val encryptedBytes = context.contentResolver.openInputStream(sourceUri)?.use { it.readBytes() }
                ?: return Result.failure(IllegalStateException("تعذر قراءة الملف"))

            val cipher = Cipher.getInstance("AES")
            cipher.init(Cipher.DECRYPT_MODE, getSecretKey(password))
            val decryptedBytes = cipher.doFinal(encryptedBytes)

            AppDatabase.closeInstance()
            val dbFile = context.getDatabasePath(AppDatabase.DB_NAME)
            dbFile.writeBytes(decryptedBytes)
            AppDatabase.getInstance(context)
            Result.success(Unit)
        } catch (e: Exception) {
            AppDatabase.getInstance(context)
            Result.failure(e)
        }
    }
}
