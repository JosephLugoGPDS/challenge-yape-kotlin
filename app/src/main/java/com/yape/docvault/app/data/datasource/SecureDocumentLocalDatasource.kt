package com.yape.docvault.app.data.datasource

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.yape.docvault.app.data.model.DocumentModel
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecureDocumentLocalDatasource @Inject constructor(private val context: Context) {
    companion object {
        private const val PREFS_NAME = "docvault_documents_enc"
        private const val KEY_DOC_LIST = "docvault_documents_list"
        private const val SUBDIR = "docvault_secure"
    }

    private val masterKey = MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build()
    private val prefs = EncryptedSharedPreferences.create(
        context, PREFS_NAME, masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
    )
    private val gson = Gson()
    private val listType = object : TypeToken<List<DocumentModel>>() {}.type

    private fun docDir(): File {
        val dir = File(context.filesDir, SUBDIR)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun getDocumentList(): List<DocumentModel> {
        val raw = prefs.getString(KEY_DOC_LIST, null) ?: return emptyList()
        return runCatching { gson.fromJson(raw, listType) ?: emptyList<DocumentModel>() }.getOrElse { emptyList() }
    }

    fun saveDocumentList(list: List<DocumentModel>) {
        prefs.edit().putString(KEY_DOC_LIST, gson.toJson(list)).apply()
    }

    fun getContentFilePath(id: String): File = File(docDir(), "$id.enc")

    fun writeEncryptedContent(id: String, encryptedBytes: ByteArray) {
        getContentFilePath(id).writeBytes(encryptedBytes)
    }

    fun readEncryptedContent(id: String): ByteArray? {
        val file = getContentFilePath(id)
        if (!file.exists()) return null
        return file.readBytes()
    }

    fun deleteContentFile(id: String) {
        getContentFilePath(id).delete()
    }
}
