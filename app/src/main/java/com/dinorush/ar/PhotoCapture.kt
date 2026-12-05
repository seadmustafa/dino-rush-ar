package com.dinorush.ar

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.view.PixelCopy
import android.view.SurfaceView
import android.view.TextureView
import android.view.View

/** Grabs the rendered AR frame (camera + dinosaur, without the UI overlay) and saves it to Photos. */
object PhotoCapture {

    fun capture(view: View?, context: Context, onDone: (Uri?) -> Unit) {
        when (view) {
            is SurfaceView -> {
                if (view.width == 0 || view.height == 0) return onDone(null)
                val bmp = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
                PixelCopy.request(view, bmp, { result ->
                    onDone(if (result == PixelCopy.SUCCESS) save(context, bmp) else null)
                }, Handler(Looper.getMainLooper()))
            }
            is TextureView -> onDone(view.bitmap?.let { save(context, it) })
            else -> onDone(null)
        }
    }

    private fun save(context: Context, bmp: Bitmap): Uri? {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "dino_${System.currentTimeMillis()}.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/DinoRush")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return null
        return try {
            resolver.openOutputStream(uri)?.use { bmp.compress(Bitmap.CompressFormat.JPEG, 94, it) }
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            uri
        } catch (e: Exception) {
            resolver.delete(uri, null, null)
            null
        }
    }
}
