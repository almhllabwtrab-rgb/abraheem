package com.almizan.lawfirm.util

import android.content.Context
import android.net.Uri
import com.almizan.lawfirm.data.local.AppDatabase
import java.io.File
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

object BackupManager {

    // مفتاح تشفير AES لحماية قاعدة البيانات عند التصدير
    private const val ALGORITHM = "AES"
    private val SECRET_KEY = SecretKeySpec("AlMizanLaw2026!!".toByteArray(Charsets.UTF_8), ALGORITHM)

    fun exportEncryptedBackup(context: Context, destinationUri: Uri): Result<Unit> {
        return try {
            AppDatabase.closeAndReset()
            val dbFile = context.getDatabasePath(AppDatabase.DATABASE_NAME)
            val rawBytes = dbFile.readBytes()

            val cipher = Cipher.getInstance(ALGORITHM)
            cipher.init(Cipher.ENCRYPT_MODE, SECRET_KEY)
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

    fun restoreEncryptedBackup(context: Context, sourceUri: Uri): Result<Unit> {
        return try {
            AppDatabase.closeAndReset()
            val encryptedBytes = context.contentResolver.openInputStream(sourceUri)?.use { it.readBytes() }
                ?: return Result.failure(IllegalStateException("تعذر قراءة ملف النسخة الاحتياطية"))

            val cipher = Cipher.getInstance(ALGORITHM)
            cipher.init(Cipher.DECRYPT_MODE, SECRET_KEY)
            val decryptedBytes = cipher.doFinal(encryptedBytes)

            val dbFile: File = context.getDatabasePath(AppDatabase.DATABASE_NAME)
            dbFile.parentFile?.mkdirs()
            dbFile.writeBytes(decryptedBytes)

            AppDatabase.getInstance(context)
            Result.success(Unit)
        } catch (e: Exception) {
            AppDatabase.getInstance(context)
            Result.failure(e)
        }
    }
}
