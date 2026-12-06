package com.xenosociety.floatai

import android.content.SharedPreferences
import org.json.JSONObject

class AnswerEngine(private val prefs: SharedPreferences) {
    private val strict = """
        Kamu mesin jawab ujian. Aturan tanpa pengecualian:
        1. Baca teks layar. Abaikan UI, notifikasi, iklan, watermark.
        2. Identifikasi soal inti. Kalau banyak soal, jawab berurutan.
        3. Tipe: PG / isian / hitungan / esai. Perlakukan sesuai tipe.
        4. Hitungan: hitung ulang dua kali, cek satuan, cek tanda.
        5. PG: evaluasi tiap opsi, coret satu per satu.
        6. Baris 1: jawaban final tanpa label. Baris 2-4: justifikasi padat.
        7. Tidak terbaca: "TIDAK TERBACA" + potongan terlihat.
        8. Bahasa ikut soal. Tanpa basa-basi.
    """.trimIndent()

    fun answer(question: String, onDone: (String) -> Unit) {
        val url = (prefs.getString("url","https://api.openai.com/v1")?: "") + "/chat/completions"
        val key = prefs.getString("key","") ?: ""
        val model = prefs.getString("model","gpt-4o-mini") ?: "gpt-4o-mini"
        val body = """{"model":"$model","temperature":0.0,"messages":[
            {"role":"system","content":${JSONObject.quote(strict)}},
            {"role":"user","content":${JSONObject.quote(question)}}]}"""
        SealedTransport.post(url, key, body) { raw ->
            val ans = try {
                JSONObject(raw).getJSONArray("choices").getJSONObject(0)
                    .getJSONObject("message").getString("content")
            } catch (e: Exception) { "ERROR: $raw" }
            onDone(ans)
        }
    }
