package com.mystx.indriya

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties.*
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import org.json.JSONObject

class Vault(context: Context) {
    private val data = context.getSharedPreferences("notes", Context.MODE_PRIVATE)
    private val key by lazy {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        store.getKey("indriya", null) as? SecretKey ?:
            KeyGenerator.getInstance(KEY_ALGORITHM_AES, "AndroidKeyStore").apply {
                init(KeyGenParameterSpec.Builder("indriya", PURPOSE_ENCRYPT or PURPOSE_DECRYPT)
                    .setBlockModes(BLOCK_MODE_GCM).setEncryptionPaddings(ENCRYPTION_PADDING_NONE).build())
            }.generateKey()
    }
    private fun cipher() = Cipher.getInstance("AES/GCM/NoPadding")
    fun save(memory: Memory) {
        val payload = JSONObject().put("note", memory.note).put("scan", memory.scan)
        val c = cipher().apply { init(Cipher.ENCRYPT_MODE, key) }
        val encoded = Base64.encodeToString(c.iv + c.doFinal(payload.toString().toByteArray()), Base64.NO_WRAP)
        check(data.edit().putString(memory.time.toString(), encoded).commit())
    }
    fun read() = data.all.map { (id, value) ->
        val b = Base64.decode(value as String, Base64.NO_WRAP)
        val c = cipher().apply { init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, b, 0, 12)) }
        val j = JSONObject(String(c.doFinal(b, 12, b.size - 12), Charsets.UTF_8))
        Memory(id.toLong(), j.getString("note"), j.getString("scan"))
    }.sortedByDescending { it.time }
    fun remove(m: Memory) = check(data.edit().remove(m.time.toString()).commit())
}
