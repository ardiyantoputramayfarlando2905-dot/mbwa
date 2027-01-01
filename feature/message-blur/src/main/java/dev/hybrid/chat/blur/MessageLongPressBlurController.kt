package dev.hybrid.chat.blur

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Independent UI helper: blurs a chat snapshot while keeping one selected
 * message clear through a transparent cutout.
 *
 * overlayHost must be a FrameLayout covering the chat area.
 * captureTarget must be inside overlayHost and contain messageView.
 * Call showFor from the existing long-press handler, then call hide whenever
 * selection ends, the chat scrolls, or the message view is recycled.
 *
 * Invoke all methods on the Android main thread.
 */
class MessageLongPressBlurController(
    private val overlayHost: FrameLayout,
    private val captureTarget: View,
    private val blurRadiusDp: Float = 18f,
    private val cutoutPaddingDp: Float = 7f,
    private val downsampleFactor: Int = 4
) {
    private var overlay: BlurCutoutOverlay? = null

    /**
     * Shows the blur layer and leaves the original selected message visible.
     * Returns false if the required views are detached, empty, or unrelated.
     */
    fun showFor(messageView: View): Boolean {
        hide()

        if (!overlayHost.isAttachedToWindow ||
            !captureTarget.isAttachedToWindow ||
            !messageView.isAttachedToWindow
        ) return false

        if (captureTarget.width <= 0 || captureTarget.height <= 0 ||
            messageView.width <= 0 || messageView.height <= 0
        ) return false

        if (!isDescendantOf(captureTarget, overlayHost) ||
            !isDescendantOf(messageView, captureTarget)
        ) return false

        val hostLocation = IntArray(2)
        val targetLocation = IntArray(2)
        val messageLocation = IntArray(2)
        overlayHost.getLocationOnScreen(hostLocation)
        captureTarget.getLocationOnScreen(targetLocation)
        messageView.getLocationOnScreen(messageLocation)

        val targetRect = RectF(
            (targetLocation[0] - hostLocation[0]).toFloat(),
            (targetLocation[1] - hostLocation[1]).toFloat(),
            (targetLocation[0] - hostLocation[0] + captureTarget.width).toFloat(),
            (targetLocation[1] - hostLocation[1] + captureTarget.height).toFloat()
        )

        val density = overlayHost.resources.displayMetrics.density
        val padding = cutoutPaddingDp * density
        val cutoutRect = RectF(
            (messageLocation[0] - hostLocation[0]).toFloat(),
            (messageLocation[1] - hostLocation[1]).toFloat(),
            (messageLocation[0] - hostLocation[0] + messageView.width).toFloat(),
            (messageLocation[1] - hostLocation[1] + messageView.height).toFloat()
        )
        cutoutRect.inset(-padding, -padding)
        if (!cutoutRect.intersect(targetRect)) return false

        var snapshot: Bitmap? = null
        var workingBitmap: Bitmap? = null

        return try {
            val sourceBitmap = Bitmap.createBitmap(
                captureTarget.width,
                captureTarget.height,
                Bitmap.Config.ARGB_8888
            )
            snapshot = sourceBitmap
            captureTarget.draw(Canvas(sourceBitmap))

            val factor = downsampleFactor.coerceAtLeast(1)
            val scaledWidth = max(1, sourceBitmap.width / factor)
            val scaledHeight = max(1, sourceBitmap.height / factor)
            val scaledBitmap = Bitmap.createScaledBitmap(
                sourceBitmap,
                scaledWidth,
                scaledHeight,
                true
            )

            if (scaledBitmap === sourceBitmap) {
                workingBitmap = sourceBitmap
                snapshot = null
            } else {
                workingBitmap = scaledBitmap
                sourceBitmap.recycle()
                snapshot = null
            }

            val radius = (blurRadiusDp * density / factor)
                .roundToInt()
                .coerceIn(1, 32)
            val readyBitmap = workingBitmap ?: return false
            FastBoxBlur.applyInPlace(readyBitmap, radius, passes = 2)

            val blurView = BlurCutoutOverlay(
                context = overlayHost.context,
                bitmap = readyBitmap,
                targetRect = targetRect,
                cutoutRect = cutoutRect,
                cutoutRadiusPx = 12f * density
            )

            overlayHost.addView(
                blurView,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            )
            blurView.bringToFront()
            blurView.elevation = max(overlayHost.elevation + 1f, 1f)
            overlay = blurView

            // The overlay now owns the bitmap.
            workingBitmap = null
            true
        } catch (_: RuntimeException) {
            false
        } finally {
            snapshot?.let { if (!it.isRecycled) it.recycle() }
            workingBitmap?.let { if (!it.isRecycled) it.recycle() }
        }
    }

    /** Removes the overlay and releases the temporary bitmap. */
    fun hide() {
        val current = overlay ?: return
        overlay = null
        if (current.parent === overlayHost) {
            overlayHost.removeView(current)
        }
        current.release()
    }

    private fun isDescendantOf(child: View, ancestor: View): Boolean {
        var parent = child.parent
        while (parent is View) {
            if (parent === ancestor) return true
            parent = parent.parent
        }
        return false
    }
}

private class BlurCutoutOverlay(
    context: Context,
    bitmap: Bitmap,
    targetRect: RectF,
    cutoutRect: RectF,
    private val cutoutRadiusPx: Float
) : View(context) {

    private var image: Bitmap? = bitmap
    private val imageBounds = RectF(targetRect)
    private val clearBounds = RectF(cutoutRect)

    private val imagePaint = Paint(
        Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG
    )
    private val clearPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
    }

    init {
        // CLEAR is applied to this view's own off-screen layer.
        setLayerType(View.LAYER_TYPE_SOFTWARE, null)
        isClickable = false
        isFocusable = false
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val currentImage = image ?: return
        val saveCount = canvas.saveLayer(
            0f, 0f, width.toFloat(), height.toFloat(), null
        )
        canvas.drawBitmap(currentImage, null, imageBounds, imagePaint)
        // The transparent hole reveals the original message underneath.
        canvas.drawRoundRect(
            clearBounds,
            cutoutRadiusPx,
            cutoutRadiusPx,
            clearPaint
        )
        canvas.restoreToCount(saveCount)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean = false

    fun release() {
        image?.let { if (!it.isRecycled) it.recycle() }
        image = null
    }

    override fun onDetachedFromWindow() {
        release()
        super.onDetachedFromWindow()
    }
}

/**
 * Separable box blur. The source is downscaled first to keep processing
 * lightweight on mid-range Android devices. No third-party library required.
 */
private object FastBoxBlur {

    fun applyInPlace(bitmap: Bitmap, radius: Int, passes: Int) {
        if (bitmap.isRecycled || bitmap.width < 1 || bitmap.height < 1) return

        val width = bitmap.width
        val height = bitmap.height
        val blurRadius = radius.coerceAtLeast(1)
        val pixels = IntArray(width * height)
        val temporary = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

        repeat(passes.coerceAtLeast(1)) {
            blurHorizontal(pixels, temporary, width, height, blurRadius)
            blurVertical(temporary, pixels, width, height, blurRadius)
        }

        bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
    }

    private fun blurHorizontal(
        source: IntArray,
        destination: IntArray,
        width: Int,
        height: Int,
        radius: Int
    ) {
        val windowSize = radius * 2 + 1
        for (y in 0 until height) {
            var a = 0
            var r = 0
            var g = 0
            var b = 0

            for (offset in -radius..radius) {
                val pixel = source[y * width + offset.coerceIn(0, width - 1)]
                a += Color.alpha(pixel)
                r += Color.red(pixel)
                g += Color.green(pixel)
                b += Color.blue(pixel)
            }

            for (x in 0 until width) {
                destination[y * width + x] = Color.argb(
                    a / windowSize, r / windowSize,
                    g / windowSize, b / windowSize
                )

                val removeX = (x - radius).coerceIn(0, width - 1)
                val addX = (x + radius + 1).coerceIn(0, width - 1)
                val removed = source[y * width + removeX]
                val added = source[y * width + addX]
                a += Color.alpha(added) - Color.alpha(removed)
                r += Color.red(added) - Color.red(removed)
                g += Color.green(added) - Color.green(removed)
                b += Color.blue(added) - Color.blue(removed)
            }
        }
    }

    private fun blurVertical(
        source: IntArray,
        destination: IntArray,
        width: Int,
        height: Int,
        radius: Int
    ) {
        val windowSize = radius * 2 + 1
        for (x in 0 until width) {
            var a = 0
            var r = 0
            var g = 0
            var b = 0

            for (offset in -radius..radius) {
                val pixel = source[offset.coerceIn(0, height - 1) * width + x]
                a += Color.alpha(pixel)
                r += Color.red(pixel)
                g += Color.green(pixel)
                b += Color.blue(pixel)
            }

            for (y in 0 until height) {
                destination[y * width + x] = Color.argb(
                    a / windowSize, r / windowSize,
                    g / windowSize, b / windowSize
                )

                val removeY = (y - radius).coerceIn(0, height - 1)
                val addY = (y + radius + 1).coerceIn(0, height - 1)
                val removed = source[removeY * width + x]
                val added = source[addY * width + x]
                a += Color.alpha(added) - Color.alpha(removed)
                r += Color.red(added) - Color.red(removed)
                g += Color.green(added) - Color.green(removed)
                b += Color.blue(added) - Color.blue(removed)
            }
        }
    }
}
