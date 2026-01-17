package com.example.nusantaraquest.utils

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

object FileUtils {
    fun getFileFromUri(context: Context, uri: Uri): File? {
        return try {
            val contentResolver = context.contentResolver

            // 1. Deteksi Tipe File (MIME Type) dari URI
            // Contoh hasil: "audio/mpeg" atau "image/jpeg"
            val mimeType = contentResolver.getType(uri)

            // 2. Ubah MIME Type menjadi Ekstensi (mp3, jpg, png)
            // Jika tidak dikenali, default ke ".tmp" atau ".jpg"
            val extension = MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType)
            val suffix = if (extension != null) ".$extension" else ".jpg"

            val inputStream: InputStream? = contentResolver.openInputStream(uri)

            // 3. Buat file sementara dengan EKSTENSI YANG BENAR (suffix)
            // Ini akan menghasilkan file seperti: upload_12345.mp3
            val file = File.createTempFile("upload_${System.currentTimeMillis()}", suffix, context.cacheDir)

            val outputStream = FileOutputStream(file)

            inputStream?.copyTo(outputStream)

            inputStream?.close()
            outputStream.close()

            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}