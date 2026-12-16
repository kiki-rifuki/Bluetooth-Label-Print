package com.labelprint.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.labelprint.app.AppViewModel
import com.labelprint.app.R
import com.labelprint.app.data.PdfFileItem
import com.labelprint.app.data.PrinterSettings

@Composable
fun FileScreen(model: AppViewModel, onPrint: () -> Unit) {
    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris -> model.addFiles(uris) }
    val settings = model.settings
    val pages = model.files.sumOf { it.pageCount }
    val labels = pages * settings.cellCount
    val pick = { picker.launch(arrayOf("application/pdf")) }

    Column(modifier = Modifier.fillMaxSize()) {
        if (model.files.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.file_empty),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LineButton(
                    text = stringResource(R.string.action_add_pdf),
                    onClick = pick,
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                LineButton(
                    text = stringResource(R.string.action_add_pdf),
                    onClick = pick,
                )
            }
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp),
            ) {
                items(model.files, key = { it.id }) { file ->
                    FileRow(
                        file = file,
                        onCopies = { model.updateCopies(file.id, it) },
                        onDelete = { model.removeFile(file.id) },
                    )
                }
            }
        }
        model.fileError?.let { message ->
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
        }
        ActionBar(
            count = labels,
            enabled = labels > 0,
            onPrint = onPrint,
        )
    }
}

@Composable
private fun FileRow(
    file: PdfFileItem,
    onCopies: (Int) -> Unit,
    onDelete: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 72.dp)
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Thumbnail(file = file)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
            ) {
                Text(
                    text = middleEllipsis(file.name),
                    style = Tech.Data,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.file_pages_short, file.pageCount),
                    style = Tech.Small,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Stepper(
                value = file.copies,
                range = PrinterSettings.COPIES_RANGE,
                onChange = onCopies,
            )
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.action_delete_file),
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        DashedDivider()
    }
}

@Composable
private fun Thumbnail(file: PdfFileItem) {
    val bitmap = rememberPdfThumbnail(file.uri)
    val description = stringResource(R.string.file_thumbnail, file.name)
    Surface(
        shape = RoundedCornerShape(4.dp),
        color = Color.White,
        shadowElevation = 1.dp,
        modifier = Modifier
            .size(width = 48.dp, height = 72.dp)
            .semantics { contentDescription = description },
    ) {
        if (bitmap == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            )
        } else {
            Image(
                bitmap = bitmap,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

private fun middleEllipsis(name: String, max: Int = 28): String {
    if (name.length <= max) return name
    val dot = name.lastIndexOf('.')
    val extension = if (dot > 0 && name.length - dot <= 6) name.substring(dot) else ""
    val base = name.substring(0, name.length - extension.length)
    val keep = max - extension.length - 1
    if (keep < 2) return name.take(max - 1) + "\u2026"
    val head = (keep + 1) / 2
    val tail = keep - head
    return base.take(head) + "\u2026" + base.takeLast(tail) + extension
}
