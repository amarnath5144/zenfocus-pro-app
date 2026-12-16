package com.zenfocus.pro.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.zenfocus.pro.R
import com.zenfocus.pro.data.model.SanataniThemeMode
import com.zenfocus.pro.ui.theme.ObsidianDeep
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Lightweight Sanatani backdrop renderer with single-pass dimness overlay.
 * Avoids heavy GPU blur shaders or continuous frame loops.
 */
@Composable
fun SanataniBackground(
    themeMode: SanataniThemeMode,
    dimness: Float,
    customImagePath: String?,
    modifier: Modifier = Modifier
) {
    val customBitmap by produceState<ImageBitmap?>(initialValue = null, customImagePath, themeMode) {
        value = if (themeMode == SanataniThemeMode.CUSTOM_GALLERY && !customImagePath.isNullOrBlank()) {
            withContext(Dispatchers.IO) {
                val file = File(customImagePath)
                if (file.exists()) {
                    BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
                } else {
                    null
                }
            }
        } else {
            null
        }
    }

    Box(modifier = modifier.fillMaxSize().background(ObsidianDeep)) {
        when {
            themeMode == SanataniThemeMode.CUSTOM_GALLERY && customBitmap != null -> {
                Image(
                    bitmap = customBitmap!!,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            themeMode == SanataniThemeMode.BAJRANGBALI -> {
                Image(
                    painter = painterResource(id = R.drawable.img_bajrangbali_bg),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            else -> {
                Image(
                    painter = painterResource(id = R.drawable.img_sacred_om_bg),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Single lightweight dimness scrim + subtle bottom legibility gradient
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = dimness.coerceIn(0.15f, 0.88f)))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            ObsidianDeep.copy(alpha = 0.55f)
                        )
                    )
                )
        )
    }
}
