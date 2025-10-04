package com.cloverproject.wallpaperapp.data.utils

import android.graphics.Bitmap
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.widget.ImageView

object ImageProcessor {

    fun setHue(imageView: ImageView, hue: Float) {
        val colorMatrix = ColorMatrix()
        colorMatrix.setRotate(0, hue)
        colorMatrix.setRotate(1, hue)
        colorMatrix.setRotate(2, hue)
        val filter = ColorMatrixColorFilter(colorMatrix)
        imageView.colorFilter = filter
    }

    fun blur(image: Bitmap, radius: Float): Bitmap {
        // Use RenderScript/ScriptIntrinsicBlur or a simple stack blur implementation
        // Placeholder for brevity
        return image
    }

    fun crop(image: Bitmap, left: Int, top: Int, width: Int, height: Int): Bitmap {
        return Bitmap.createBitmap(image, left, top, width, height)
    }
}
