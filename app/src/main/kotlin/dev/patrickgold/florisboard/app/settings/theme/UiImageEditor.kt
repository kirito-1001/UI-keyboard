package dev.patrickgold.florisboard.app.settings.theme

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.graphics.Paint
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import dev.patrickgold.jetpref.datastore.ui.UiSlider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import dev.patrickgold.florisboard.R
import dev.patrickgold.florisboard.ime.uikb.UiCustomSlot
import org.florisboard.lib.compose.stringRes

/** The edits of one picture: crop (zoom + pan inside a frame), rotation, mirror and color tools. */
data class UiImageEdit(
    /** 0, 90, 180 or 270 degrees. */
    val rotation: Int = 0,
    val mirror: Boolean = false,
    /** -1..1 */
    val brightness: Float = 0f,
    /** 0.5..1.5 */
    val contrast: Float = 1f,
    /** 0..2 */
    val saturation: Float = 1f,
    /** 1..5, 1 = the picture just covers the frame */
    val zoom: Float = 1f,
    /** Shift of the picture as a fraction of the frame width / height. */
    val panX: Float = 0f,
    val panY: Float = 0f,
)

/** Shape (width / height) of the frame used for the crop of a custom theme slot. */
fun uiSlotAspect(slot: UiCustomSlot): Float = when (slot) {
    UiCustomSlot.BACKGROUND -> 1.4f
    UiCustomSlot.LETTERS -> 0.7f
    UiCustomSlot.SPACE -> 3.3f
    UiCustomSlot.EDIT -> 1.2f
    else -> 1.0f
}

/** Width in pixels of the saved picture of a slot. */
fun uiSlotOutWidth(slot: UiCustomSlot): Int = when (slot) {
    UiCustomSlot.BACKGROUND -> 1600
    UiCustomSlot.SPACE -> 768
    else -> 512
}

/** Decodes the image behind [uri], scaled down so that its longest side is at most [maxSide]. Call it off the main thread. */
fun uiDecodeBitmap(context: Context, uri: Uri, maxSide: Int): Bitmap? {
    return try {
        if (Build.VERSION.SDK_INT >= 28) {
            ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri)) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val longest = maxOf(info.size.width, info.size.height)
                if (longest > maxSide) {
                    val scale = maxSide.toFloat() / longest
                    decoder.setTargetSize(
                        (info.size.width * scale).toInt().coerceAtLeast(1),
                        (info.size.height * scale).toInt().coerceAtLeast(1),
                    )
                }
            }
        } else {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            var sample = 1
            while (maxOf(bounds.outWidth, bounds.outHeight) / sample > maxSide * 2) sample *= 2
            val options = BitmapFactory.Options().apply { inSampleSize = sample }
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
        }
    } catch (e: Throwable) {
        null
    }
}

/** Keeps the picture covering the whole frame: limits the pan for the current zoom and rotation. */
private fun clampEdit(edit: UiImageEdit, bw: Int, bh: Int, aspect: Float): UiImageEdit {
    val rotated = edit.rotation % 180 != 0
    val rw = (if (rotated) bh else bw).toFloat()
    val rh = (if (rotated) bw else bh).toFloat()
    val fw = 1000f
    val fh = 1000f / aspect
    val s = maxOf(fw / rw, fh / rh) * edit.zoom
    val maxX = maxOf(0f, (rw * s - fw) / 2f) / fw
    val maxY = maxOf(0f, (rh * s - fh) / 2f) / fh
    return edit.copy(panX = edit.panX.coerceIn(-maxX, maxX), panY = edit.panY.coerceIn(-maxY, maxY))
}

/** Draws [src] with [rawEdit] into a frame of [w] x [h] pixels. Used for the preview and for the saved picture alike. */
fun uiDrawEdited(canvas: android.graphics.Canvas, src: Bitmap, rawEdit: UiImageEdit, w: Float, h: Float) {
    val edit = clampEdit(rawEdit, src.width, src.height, w / h)
    val rotated = edit.rotation % 180 != 0
    val rw = (if (rotated) src.height else src.width).toFloat()
    val rh = (if (rotated) src.width else src.height).toFloat()
    val s = maxOf(w / rw, h / rh) * edit.zoom
    val m = Matrix()
    m.postTranslate(-src.width / 2f, -src.height / 2f)
    if (edit.mirror) m.postScale(-1f, 1f)
    m.postRotate(edit.rotation.toFloat())
    m.postScale(s, s)
    m.postTranslate(w / 2f + edit.panX * w, h / 2f + edit.panY * h)
    val c = edit.contrast
    val t = 128f * (1f - c) + 255f * edit.brightness
    val colors = ColorMatrix().apply { setSaturation(edit.saturation) }
    colors.postConcat(
        ColorMatrix(
            floatArrayOf(
                c, 0f, 0f, 0f, t,
                0f, c, 0f, 0f, t,
                0f, 0f, c, 0f, t,
                0f, 0f, 0f, 1f, 0f,
            ),
        ),
    )
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
        colorFilter = ColorMatrixColorFilter(colors)
    }
    canvas.save()
    canvas.clipRect(0f, 0f, w, h)
    canvas.drawBitmap(src, m, paint)
    canvas.restore()
}

/** The finished picture: [src] cropped and edited into a frame of the given shape, [outWidth] pixels wide. */
fun uiRenderEdited(src: Bitmap, edit: UiImageEdit, aspect: Float, outWidth: Int): Bitmap {
    val outHeight = (outWidth / aspect).toInt().coerceAtLeast(1)
    val out = Bitmap.createBitmap(outWidth, outHeight, Bitmap.Config.ARGB_8888)
    uiDrawEdited(android.graphics.Canvas(out), src, edit, outWidth.toFloat(), outHeight.toFloat())
    return out
}

/**
 * Full-screen editor shown after a picture was chosen: move it with one finger and zoom it with two fingers inside a frame
 * of the needed shape, rotate, mirror, and change brightness, contrast and saturation. [onDone] gets the edits.
 */
@Composable
fun UiImageEditorDialog(
    bitmap: Bitmap,
    aspect: Float,
    onDone: (UiImageEdit) -> Unit,
    onCancel: () -> Unit,
) {
    var edit by remember { mutableStateOf(UiImageEdit()) }
    fun set(e: UiImageEdit) {
        edit = clampEdit(e, bitmap.width, bitmap.height, aspect)
    }
    val rim = MaterialTheme.colorScheme.outline

    Dialog(onDismissRequest = onCancel, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            ) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        modifier = Modifier.weight(1f),
                        text = stringRes(R.string.ui__image__title),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    TextButton(onClick = onCancel) { Text(stringRes(R.string.ui__image__cancel)) }
                    Button(
                        onClick = { onDone(edit) },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2FB36A), contentColor = Color.White),
                    ) { Text(stringRes(R.string.ui__image__done)) }
                }
                Text(
                    modifier = Modifier.padding(vertical = 8.dp),
                    text = stringRes(R.string.ui__image__hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                BoxWithConstraints(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    val maxFrameHeight = 320.dp
                    val frameWidth = if (maxWidth / aspect <= maxFrameHeight) maxWidth else maxFrameHeight * aspect
                    val frameHeight = frameWidth / aspect
                    Canvas(
                        modifier = Modifier
                            .size(frameWidth, frameHeight)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, rim, RoundedCornerShape(12.dp))
                            .pointerInput(Unit) {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    val w = size.width.toFloat()
                                    val h = size.height.toFloat()
                                    val e = edit
                                    set(
                                        e.copy(
                                            zoom = (e.zoom * zoom).coerceIn(1f, 5f),
                                            panX = e.panX + pan.x / w,
                                            panY = e.panY + pan.y / h,
                                        ),
                                    )
                                }
                            },
                    ) {
                        drawIntoCanvas { uiDrawEdited(it.nativeCanvas, bitmap, edit, size.width, size.height) }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        modifier = Modifier.weight(1f),
                        onClick = { set(edit.copy(rotation = (edit.rotation + 90) % 360)) },
                    ) {
                        Icon(Icons.Default.RotateRight, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringRes(R.string.ui__image__rotate))
                    }
                    OutlinedButton(
                        modifier = Modifier.weight(1f),
                        onClick = { set(edit.copy(mirror = !edit.mirror)) },
                    ) {
                        Icon(Icons.Default.Flip, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringRes(R.string.ui__image__mirror))
                    }
                    OutlinedButton(
                        modifier = Modifier.weight(1f),
                        onClick = { edit = UiImageEdit() },
                    ) {
                        Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(stringRes(R.string.ui__image__reset))
                    }
                }
                EditSlider(stringRes(R.string.ui__image__brightness), edit.brightness, -0.6f..0.6f) {
                    edit = edit.copy(brightness = it)
                }
                EditSlider(stringRes(R.string.ui__image__contrast), edit.contrast, 0.5f..1.6f) {
                    edit = edit.copy(contrast = it)
                }
                EditSlider(stringRes(R.string.ui__image__saturation), edit.saturation, 0f..2f) {
                    edit = edit.copy(saturation = it)
                }
            }
        }
    }
}

@Composable
private fun EditSlider(label: String, value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        // Left to right in every language, so that "more" is always to the right
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            UiSlider(value = value, onValueChange = onChange, valueRange = range)
        }
    }
}
