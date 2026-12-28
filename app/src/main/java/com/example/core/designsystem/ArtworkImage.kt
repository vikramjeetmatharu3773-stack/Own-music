package com.example.core.designsystem

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.R

@Composable
fun ArtworkImage(
    drawableRes: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    artworkUri: String? = null,
    artworkBitmap: Bitmap? = null,
    contentScale: ContentScale = ContentScale.Crop
) {
    when {
        artworkBitmap != null -> {
            Image(
                bitmap = artworkBitmap.asImageBitmap(),
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = contentScale
            )
        }
        !artworkUri.isNullOrBlank() -> {
            val previewPainter = if (LocalInspectionMode.current && drawableRes != 0) {
                painterResource(drawableRes)
            } else {
                null
            }
            AsyncImage(
                model = artworkUri,
                contentDescription = contentDescription,
                placeholder = previewPainter,
                error = if (drawableRes != 0) painterResource(drawableRes) else previewPainter,
                modifier = modifier,
                contentScale = contentScale
            )
        }
        drawableRes != 0 -> {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(drawableRes)
            } else {
                null
            }
            AsyncImage(
                model = drawableRes,
                contentDescription = contentDescription,
                placeholder = previewPainter,
                error = previewPainter,
                modifier = modifier,
                contentScale = contentScale
            )
        }
        else -> {
            Box(
                modifier = modifier.background(Color(0xFF1A1E29)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = contentDescription,
                    tint = Color.White.copy(alpha = 0.45f)
                )
            }
        }
    }
}

fun artworkResForKey(key: String): Int = when (key.lowercase()) {
    "bluehour", "blue_hour" -> R.drawable.img_cover_bluehour
    "saffron" -> R.drawable.img_cover_saffron
    "tidewater" -> R.drawable.img_cover_tidewater
    else -> R.drawable.img_cover_monsoon
}
