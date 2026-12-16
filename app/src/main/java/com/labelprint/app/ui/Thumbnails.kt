package com.labelprint.app.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import com.labelprint.app.pdf.PdfLabels
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Collections

private const val THUMB_WIDTH = 96
private const val THUMB_HEIGHT = 144
private const val CACHE_SIZE = 24

private val cache: MutableMap<String, ImageBitmap> = Collections.synchronizedMap(
    object : LinkedHashMap<String, ImageBitmap>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ImageBitmap>): Boolean =
            size > CACHE_SIZE
    }
)

@Composable
fun rememberPdfThumbnail(uri: String): ImageBitmap? {
    val context = LocalContext.current.applicationContext
    val state = produceState(initialValue = cache[uri], key1 = uri) {
        if (value == null) {
            value = withContext(Dispatchers.IO) { load(context, uri) }
        }
    }
    return state.value
}

private fun load(context: Context, uri: String): ImageBitmap? {
    val bitmap = runCatching {
        PdfLabels.withRenderer(context, Uri.parse(uri)) { renderer ->
            if (renderer.pageCount == 0) return@withRenderer null
            renderer.openPage(0).use { page ->
                val scale = minOf(
                    THUMB_WIDTH.toFloat() / page.width,
                    THUMB_HEIGHT.toFloat() / page.height,
                )
                val width = (page.width * scale).toInt().coerceAtLeast(1)
                val height = (page.height * scale).toInt().coerceAtLeast(1)
                val result = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                result.eraseColor(Color.WHITE)
                page.render(result, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                result.asImageBitmap()
            }
        }
    }.getOrNull()
    if (bitmap != null) cache[uri] = bitmap
    return bitmap
}
