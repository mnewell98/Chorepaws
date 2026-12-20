package com.example.data.local

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

object AceExamplePictures {
    private val images = listOf(
        "Crying" to R.drawable.img_ace_crying,
        "Sad" to R.drawable.img_ace_sad,
        "Neutral" to R.drawable.img_ace_neutral,
        "Happy" to R.drawable.img_ace_happy,
        "Ecstatic" to R.drawable.img_ace_ecstatic
    )

    suspend fun saveToPictures(context: Context): Int = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val insertedUris = mutableListOf<Uri>()
        val legacyDirectory = if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                "ChorePaws Examples"
            ).apply {
                if (!exists() && !mkdirs()) {
                    throw IOException("Couldn't create the example pictures folder.")
                }
            }
        } else {
            null
        }

        try {
            images.forEach { (expression, drawableRes) ->
                val fileName = "ChorePaws_Ace_${expression}.jpg"
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        put(
                            MediaStore.Images.Media.RELATIVE_PATH,
                            "${Environment.DIRECTORY_PICTURES}/ChorePaws Examples"
                        )
                        put(MediaStore.Images.Media.IS_PENDING, 1)
                    } else {
                        put(
                            MediaStore.Images.Media.DATA,
                            File(legacyDirectory, fileName).absolutePath
                        )
                    }
                }
                val imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: throw IOException("Couldn't create an example image.")
                insertedUris += imageUri

                val output = resolver.openOutputStream(imageUri, "w")
                    ?: throw IOException("Couldn't write an example image.")
                context.resources.openRawResource(drawableRes).use { input ->
                    output.use { outputStream -> input.copyTo(outputStream) }
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val published = resolver.update(
                        imageUri,
                        ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) },
                        null,
                        null
                    )
                    if (published == 0) throw IOException("Couldn't publish an example image.")
                }
            }
            images.size
        } catch (exception: Exception) {
            insertedUris.forEach { resolver.delete(it, null, null) }
            throw exception
        }
    }
}
