package com.labelprint.app.ui

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import com.labelprint.app.data.PrinterSettings
import com.labelprint.app.pdf.PdfLabels
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.Collections

private const val THUMB_WIDTH = 96
private const val THUMB_HEIGHT = 144
private const val CACHE_SIZE = 24

private val renderLock = Mutex()

private val cache: MutableMap<String, ImageBitmap> = Collections.synchronizedMap(
    object : LinkedHashMap<String, ImageBitmap>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ImageBitmap>): Boolean =
            size > CACHE_SIZE
    }
)

data class LabelThumbnail(
    val image: ImageBitmap? = null,
    val loading: Boolean = true,
)

@Composable
fun rememberLabelThumbnail(uri: String, settings: PrinterSettings): LabelThumbnail {
    val context = LocalContext.current.applicationContext
    val key = "$uri|${settings.hashCode()}"
    val cached = cache[key]
    val state = produceState(
        initialValue = if (cached != null) LabelThumbnail(cached, false) else LabelThumbnail(),
        key1 = key,
    ) {
        cache[key]?.let {
            value = LabelThumbnail(it, false)
            return@produceState
        }
        delay(150)
        val image = withContext(Dispatchers.IO) {
            renderLock.withLock { load(context, uri, settings) }
        }
        if (image != null) cache[key] = image
        value = LabelThumbnail(image, false)
    }
    return state.value
}

private fun load(context: Context, uri: String, settings: PrinterSettings): ImageBitmap? = runCatching {
    PdfLabels.withRenderer(context, Uri.parse(uri)) { renderer ->
        if (renderer.pageCount == 0) return@withRenderer null
        val page = PdfLabels.renderPage(renderer, 0)
        try {
            val cell = PdfLabels.cells(page.width, page.height, settings).firstOrNull()
                ?: return@withRenderer null
            val full = PdfLabels.previewBitmap(
                PdfLabels.labelBytes(page, cell, settings),
                settings.labelWidthDots,
                settings.labelHeightDots,
            )
            val scale = minOf(
                THUMB_WIDTH.toFloat() / full.width,
                THUMB_HEIGHT.toFloat() / full.height,
            )
            val width = (full.width * scale).toInt().coerceAtLeast(1)
            val height = (full.height * scale).toInt().coerceAtLeast(1)
            val scaled = Bitmap.createScaledBitmap(full, width, height, true)
            if (scaled !== full) full.recycle()
            scaled.asImageBitmap()
        } finally {
            page.recycle()
        }
    }
}.getOrNull()
