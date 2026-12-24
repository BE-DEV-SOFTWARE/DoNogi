package com.bereydev.donogi.utils

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import dagger.hilt.android.qualifiers.ApplicationContext
import id.zelory.compressor.Compressor
import javax.inject.Inject

class PicturesProvider @Inject constructor(
    @ApplicationContext private val context: Context
) {
    suspend fun getPictureWithFileName(imageUri: Uri): Pair<String, ByteArray>? {
        val file = FileUtil.from(context, imageUri)
        val compressedImageFile = file?.let {
            Compressor.compress(context, it)
        }

        val fileName =
            context.contentResolver.query(imageUri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                cursor.moveToFirst()
                cursor.getString(nameIndex)
            } ?: "picture"
        return compressedImageFile?.let {
            Pair(fileName, it.readBytes())
        }
    }
}