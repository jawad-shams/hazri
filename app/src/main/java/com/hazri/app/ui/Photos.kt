package com.hazri.app.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.core.content.FileProvider
import com.hazri.app.Graph
import com.hazri.app.data.Employee
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.max
import kotlin.math.min

/** Employee photos: taken or picked, cropped square, saved small (320 px) as JPEG. */
object Photos {
    private val cache = LruCache<String, ImageBitmap>(64)

    fun cached(name: String): ImageBitmap? = cache.get(name)

    fun load(name: String): ImageBitmap? {
        cache.get(name)?.let { return it }
        val f = File(Graph.store.photos, name)
        if (!f.exists()) return null
        val b = BitmapFactory.decodeFile(f.path) ?: return null
        val ib = b.asImageBitmap()
        cache.put(name, ib)
        return ib
    }

    /** Where the camera app writes the picture. */
    fun camUri(ctx: Context): Uri {
        val dir = File(ctx.cacheDir, "cam").apply { mkdirs() }
        return FileProvider.getUriForFile(ctx, ctx.packageName + ".files", File(dir, "shot.jpg"))
    }

    /** Saves a picture as a new photo file and returns its name, or null if it can't be read. */
    fun save(ctx: Context, uri: Uri): String? = try {
        val bmp = decode(ctx, uri)
        if (bmp == null) {
            null
        } else {
            val square = centerCrop(bmp, 320)
            val name = "p-${System.currentTimeMillis()}.jpg"
            File(Graph.store.photos, name).outputStream().use { square.compress(Bitmap.CompressFormat.JPEG, 85, it) }
            name
        }
    } catch (e: Exception) {
        null
    }

    private fun decode(ctx: Context, uri: Uri): Bitmap? =
        if (Build.VERSION.SDK_INT >= 28) {
            // ImageDecoder also turns the picture the right way up.
            ImageDecoder.decodeBitmap(ImageDecoder.createSource(ctx.contentResolver, uri)) { d, info, _ ->
                val s = info.size
                val shrink = max(1, min(s.width, s.height) / 640)
                d.setTargetSize(s.width / shrink, s.height / shrink)
                d.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
        } else {
            ctx.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = 4 })
            }
        }

    private fun centerCrop(b: Bitmap, size: Int): Bitmap {
        val s = min(b.width, b.height)
        val cropped = Bitmap.createBitmap(b, (b.width - s) / 2, (b.height - s) / 2, s, s)
        return Bitmap.createScaledBitmap(cropped, size, size, true)
    }
}

@Composable
fun Avatar(e: Employee, size: Dp, gone: Boolean = false) = Avatar(e.photo, e.face, size, gone)

/** A round photo, or the drawn face when there is no photo. [gone] greys it out (in the trash). */
@Composable
fun Avatar(photo: String?, face: Int, size: Dp, gone: Boolean = false) {
    val p = LocalPal.current
    val bmp by produceState(initialValue = photo?.let { Photos.cached(it) }, photo) {
        if (photo != null && value == null) value = withContext(Dispatchers.IO) { Photos.load(photo) }
    }
    Box(Modifier.alpha(if (gone) 0.6f else 1f).size(size).clip(CircleShape).background(p.line)) {
        val b = bmp
        if (photo != null) {
            if (b != null) {
                Image(
                    b, null, Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    colorFilter = if (gone) ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) }) else null,
                )
            }
        } else {
            Face(face, Modifier.fillMaxSize())
        }
    }
}
