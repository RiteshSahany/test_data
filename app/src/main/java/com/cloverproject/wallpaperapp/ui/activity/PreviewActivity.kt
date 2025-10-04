package com.cloverproject.wallpaperapp.ui.activity

import android.Manifest
import android.app.WallpaperManager
import android.content.ContentValues
import android.content.pm.PackageManager
import android.graphics.*
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.View
import android.widget.SeekBar
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition
import com.cloverproject.wallpaperapp.R
import com.cloverproject.wallpaperapp.databinding.ActivityPreviewBinding
import com.cloverproject.wallpaperapp.data.utils.FavoriteManager
import com.cloverproject.wallpaperapp.data.model.Wallpaper
import java.io.IOException
import java.io.OutputStream

class PreviewActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPreviewBinding
    private lateinit var currentWallpaper: Wallpaper
    private lateinit var favoriteManager: FavoriteManager
    private var originalBitmap: Bitmap? = null
    private var currentBitmap: Bitmap? = null

    // Current effect values
    private var currentHue: Float = 0f
    private var currentBlur: Float = 0f

    // Permission launcher for storage access
    private val storagePermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            downloadWallpaper()
        } else {
            Toast.makeText(this, "Storage permission is required to download wallpapers", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPreviewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        favoriteManager = FavoriteManager.getInstance(this)

        currentWallpaper = intent.getParcelableExtra("wallpaper") ?: run {
            Toast.makeText(this, "Error loading wallpaper", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupUI()
        setupClickListeners()
        setupRealTimeEffects()
    }

    private fun setupUI() {
        binding.textWallpaperName.text = currentWallpaper.title ?: "Unknown Wallpaper"

        Glide.with(this)
            .load(currentWallpaper.imageUri)
            .placeholder(R.drawable.ic_wallpaper)
            .error(R.drawable.ic_error)
            .centerCrop()
            .into(binding.imageWallpaper)

        // Load original bitmap for effects and download
        Glide.with(this)
            .asBitmap()
            .load(currentWallpaper.imageUri)
            .into(object : CustomTarget<Bitmap>() {
                override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
                    originalBitmap = resource.copy(resource.config ?: Bitmap.Config.ARGB_8888, true)
                    currentBitmap = originalBitmap
                }
                override fun onLoadCleared(placeholder: Drawable?) {}
            })

        updateFavoriteIcon()
    }

    private fun setupClickListeners() {
        // Download button click - NEW FUNCTIONALITY
        binding.btnDownload.setOnClickListener {
            checkPermissionAndDownload()
        }

        // Show wallpaper setting panel
        binding.btnSetWallpaper.setOnClickListener {
            toggleWallpaperSettingPanel()
        }

        // Effects control panel toggle
        binding.btnCropBlur.setOnClickListener {
            toggleEffectsPanel()
        }

        // Favorite button click (now overlaying the image)
        binding.btnFavorite.setOnClickListener {
            toggleFavorite()
        }

        // Wallpaper setting panel buttons
        binding.btnSetLockScreen.setOnClickListener {
            setWallpaperForLockScreen()
        }

        binding.btnSetHomeScreen.setOnClickListener {
            setWallpaperForHomeScreen()
        }

        binding.btnSetBothScreens.setOnClickListener {
            setWallpaperForBothScreens()
        }
    }

    // NEW METHOD: Check permissions and download
    private fun checkPermissionAndDownload() {
        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                // Android 10 and above doesn't need WRITE_EXTERNAL_STORAGE
                downloadWallpaper()
            }
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED -> {
                downloadWallpaper()
            }
            else -> {
                storagePermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
        }
    }

    // NEW METHOD: Download wallpaper to gallery
    private fun downloadWallpaper() {
        Toast.makeText(this, "📥 Downloading wallpaper...", Toast.LENGTH_SHORT).show()

        // Use the current processed bitmap if effects are applied, otherwise use original
        val bitmapToSave = currentBitmap ?: originalBitmap

        if (bitmapToSave != null) {
            saveImageToGallery(bitmapToSave)
        } else {
            // If bitmap is not ready, load it directly
            Glide.with(this)
                .asBitmap()
                .load(currentWallpaper.imageUri)
                .into(object : CustomTarget<Bitmap>() {
                    override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
                        saveImageToGallery(resource)
                    }
                    override fun onLoadCleared(placeholder: Drawable?) {
                        Toast.makeText(this@PreviewActivity, "Failed to load wallpaper for download", Toast.LENGTH_SHORT).show()
                    }
                })
        }
    }

    // NEW METHOD: Save image to gallery using MediaStore
    private fun saveImageToGallery(bitmap: Bitmap) {
        val wallpaperName = currentWallpaper.title?.replace(" ", "_") ?: "Wallpaper"
        val fileName = "${wallpaperName}_${System.currentTimeMillis()}.jpg"
        var outputStream: OutputStream? = null
        var imageUri: Uri? = null

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                // For Android 10 and above
                val contentValues = ContentValues().apply {
                    put(MediaStore.Images.ImageColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.ImageColumns.MIME_TYPE, "image/jpeg")
                    put(MediaStore.Images.ImageColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Wallpapers")
                    put(MediaStore.Images.ImageColumns.IS_PENDING, 1)
                }

                imageUri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                imageUri?.let { uri ->
                    outputStream = contentResolver.openOutputStream(uri)
                }
            } else {
                // For Android 9 and below
                val imagesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
                val wallpapersDir = java.io.File(imagesDir, "Wallpapers")
                if (!wallpapersDir.exists()) {
                    wallpapersDir.mkdirs()
                }

                val imageFile = java.io.File(wallpapersDir, fileName)
                outputStream = java.io.FileOutputStream(imageFile)

                // Add to MediaStore
                val contentValues = ContentValues().apply {
                    put(MediaStore.Images.ImageColumns.DATA, imageFile.absolutePath)
                    put(MediaStore.Images.ImageColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.ImageColumns.MIME_TYPE, "image/jpeg")
                }
                imageUri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            }

            outputStream?.use { stream ->
                if (bitmap.compress(Bitmap.CompressFormat.JPEG, 95, stream)) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        // Mark as completed
                        val contentValues = ContentValues().apply {
                            put(MediaStore.Images.ImageColumns.IS_PENDING, 0)
                        }
                        imageUri?.let { uri ->
                            contentResolver.update(uri, contentValues, null, null)
                        }
                    }

                    runOnUiThread {
                        Toast.makeText(this, "✅ Wallpaper saved to gallery!", Toast.LENGTH_LONG).show()
                    }
                } else {
                    throw IOException("Failed to compress bitmap")
                }
            }

        } catch (e: Exception) {
            e.printStackTrace()
            runOnUiThread {
                Toast.makeText(this, "❌ Failed to save wallpaper: ${e.message}", Toast.LENGTH_LONG).show()
            }

            // Clean up on failure
            imageUri?.let { uri ->
                contentResolver.delete(uri, null, null)
            }
        }
    }

    private fun toggleWallpaperSettingPanel() {
        val isVisible = binding.wallpaperSettingPanel.visibility == View.VISIBLE
        if (isVisible) {
            hideWallpaperSettingPanel()
        } else {
            showWallpaperSettingPanel()
        }
    }

    private fun showWallpaperSettingPanel() {
        binding.wallpaperSettingPanel.visibility = View.VISIBLE
        // Hide effects panel if open
        binding.hueControlPanel.visibility = View.GONE
        Toast.makeText(this, "Choose wallpaper setting option", Toast.LENGTH_SHORT).show()
    }

    private fun hideWallpaperSettingPanel() {
        binding.wallpaperSettingPanel.visibility = View.GONE
    }

    private fun toggleEffectsPanel() {
        val isVisible = binding.hueControlPanel.visibility == View.VISIBLE
        if (isVisible) {
            binding.hueControlPanel.visibility = View.GONE
        } else {
            binding.hueControlPanel.visibility = View.VISIBLE
            // Hide wallpaper setting panel if open
            binding.wallpaperSettingPanel.visibility = View.GONE
            Toast.makeText(this, "Use sliders for real-time effects!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun ensureBitmapAvailable(): Bitmap? {
        // Use processed bitmap with effects if available
        if (currentBitmap != null) {
            return currentBitmap
        }

        // Use original bitmap if available
        if (originalBitmap != null) {
            return originalBitmap
        }

        // Try to get from drawable as fallback
        try {
            val drawable = binding.imageWallpaper.drawable
            if (drawable != null) {
                originalBitmap = drawableToBitmap(drawable)
                currentBitmap = originalBitmap
                return originalBitmap
            }
        } catch (e: Exception) {
            Toast.makeText(this, "❌ Failed to prepare wallpaper: ${e.message}", Toast.LENGTH_LONG).show()
        }

        return null
    }

    private fun setWallpaperForLockScreen() {
        try {
            val bitmapToSet = ensureBitmapAvailable()
            if (bitmapToSet != null) {
                val wallpaperManager = WallpaperManager.getInstance(this)

                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
                    wallpaperManager.setBitmap(bitmapToSet, null, true, WallpaperManager.FLAG_LOCK)
                    Toast.makeText(this, "🔒 Lock screen wallpaper set successfully!", Toast.LENGTH_LONG).show()
                } else {
                    wallpaperManager.setBitmap(bitmapToSet)
                    Toast.makeText(this, "🔒 Wallpaper set! (Lock screen support requires Android 7+)", Toast.LENGTH_LONG).show()
                }
            } else {
                Toast.makeText(this, "❌ Please wait for wallpaper to load completely!", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "❌ Failed to set lock screen wallpaper: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun setWallpaperForHomeScreen() {
        try {
            val bitmapToSet = ensureBitmapAvailable()
            if (bitmapToSet != null) {
                val wallpaperManager = WallpaperManager.getInstance(this)

                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
                    wallpaperManager.setBitmap(bitmapToSet, null, true, WallpaperManager.FLAG_SYSTEM)
                    Toast.makeText(this, "🏠 Home screen wallpaper set successfully!", Toast.LENGTH_LONG).show()
                } else {
                    wallpaperManager.setBitmap(bitmapToSet)
                    Toast.makeText(this, "🏠 Home screen wallpaper set successfully!", Toast.LENGTH_LONG).show()
                }
            } else {
                Toast.makeText(this, "❌ Please wait for wallpaper to load completely!", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "❌ Failed to set home screen wallpaper: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun setWallpaperForBothScreens() {
        try {
            val bitmapToSet = ensureBitmapAvailable()
            if (bitmapToSet != null) {
                val wallpaperManager = WallpaperManager.getInstance(this)
                wallpaperManager.setBitmap(bitmapToSet)
                Toast.makeText(this, "✨ Wallpaper set for both screens successfully!", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(this, "❌ Please wait for wallpaper to load completely!", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "❌ Failed to set wallpaper: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun setupRealTimeEffects() {
        // Real-time Hue Slider
        binding.seekBarHue?.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    currentHue = (progress - 50) * 7.2f
                    applyAllEffectsRealTime()
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // Real-time Blur Slider
        binding.seekBarBlur?.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    currentBlur = progress * 0.25f
                    applyAllEffectsRealTime()
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // Reset Button
        binding.btnResetEffects?.setOnClickListener {
            resetAllEffects()
        }
    }

    private fun applyAllEffectsRealTime() {
        try {
            if (originalBitmap == null) {
                val drawable = binding.imageWallpaper.drawable
                if (drawable != null) {
                    originalBitmap = drawableToBitmap(drawable)
                }
            }

            originalBitmap?.let { original ->
                var processedBitmap = original.copy(original.config ?: Bitmap.Config.ARGB_8888, true)

                if (currentHue != 0f) {
                    processedBitmap = adjustHue(processedBitmap, currentHue)
                }

                if (currentBlur > 0f) {
                    processedBitmap = blurBitmap(processedBitmap, currentBlur)
                }

                currentBitmap = processedBitmap
                binding.imageWallpaper.setImageBitmap(processedBitmap)
            }
        } catch (e: Exception) {
            Toast.makeText(this, "❌ Effect failed: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun resetAllEffects() {
        binding.seekBarHue?.progress = 50
        binding.seekBarBlur?.progress = 0
        currentHue = 0f
        currentBlur = 0f

        originalBitmap?.let { original ->
            currentBitmap = original.copy(original.config ?: Bitmap.Config.ARGB_8888, true)
            binding.imageWallpaper.setImageBitmap(currentBitmap)
        }

        Toast.makeText(this, "✨ All effects reset!", Toast.LENGTH_SHORT).show()
    }

    private fun adjustHue(bitmap: Bitmap, hueValue: Float): Bitmap {
        val colorMatrix = ColorMatrix()
        colorMatrix.setRotate(0, hueValue)
        colorMatrix.setRotate(1, hueValue)
        colorMatrix.setRotate(2, hueValue)

        val paint = Paint()
        paint.colorFilter = ColorMatrixColorFilter(colorMatrix)

        val result = Bitmap.createBitmap(bitmap.width, bitmap.height, bitmap.config ?: Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)
        canvas.drawBitmap(bitmap, 0f, 0f, paint)

        return result
    }

    private fun blurBitmap(bitmap: Bitmap, radius: Float): Bitmap {
        if (radius <= 0f) return bitmap

        val output = Bitmap.createBitmap(bitmap.width, bitmap.height, bitmap.config ?: Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)

        val paint = Paint()
        paint.isAntiAlias = true
        paint.maskFilter = BlurMaskFilter(radius, BlurMaskFilter.Blur.NORMAL)

        canvas.drawBitmap(bitmap, 0f, 0f, paint)
        return output
    }

    private fun drawableToBitmap(drawable: android.graphics.drawable.Drawable): Bitmap {
        val bitmap = Bitmap.createBitmap(
            drawable.intrinsicWidth.takeIf { it > 0 } ?: 100,
            drawable.intrinsicHeight.takeIf { it > 0 } ?: 100,
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }

    private fun toggleFavorite() {
        val newFavoriteState = favoriteManager.toggleFavorite(currentWallpaper.id)
        currentWallpaper = currentWallpaper.copy(isFavorite = newFavoriteState)
        updateFavoriteIcon()

        val message = if (newFavoriteState) "❤️ Added to favorites!" else "💔 Removed from favorites"
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun updateFavoriteIcon() {
        val isFavorite = favoriteManager.isFavorite(currentWallpaper.id)
        binding.btnFavorite.setImageResource(
            if (isFavorite) R.drawable.ic_favorite
            else R.drawable.ic_favorite_border
        )
    }

    override fun onResume() {
        super.onResume()
        updateFavoriteIcon()
    }
}
