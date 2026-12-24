package com.copydeep.deepkey.keyboard

import com.copydeep.deepkey.keyboard.t9.T9Metrics
import kotlin.math.abs

/**
 * Geometry and hit testing for the two buttons in the keyboard's bottom blank
 * area: keyboard dismiss on the left and clipboard picker on the right.
 */
object BottomBarButtons {

    const val NONE = -1
    const val HIDE_KEYBOARD = 0
    const val CLIPBOARD = 1

    /** Buttons appear only when the user's bottom blank area is tall enough to host them. */
    const val MIN_VISIBLE_BOTTOM_AREA_PT = 34f
    const val SIDE_CENTER_INSET_PT = 46f
    const val CENTER_TOP_OFFSET_PT = 22f
    const val HIT_HALF_PT = 24f

    const val KEYBOARD_ICON_WIDTH_PT = 26f
    const val KEYBOARD_ICON_HEIGHT_PT = 30f
    const val CLIPBOARD_ICON_WIDTH_PT = 24f
    const val CLIPBOARD_ICON_HEIGHT_PT = 30f
    const val PRESSED_BACKGROUND_PT = 18f

    /**
     * Resolved frame used for both painting and hit-testing. T9 passes its own
     * bottom-area top/height while reusing QWERTY's horizontal scale and visual
     * point size so both layouts place the corner controls identically.
     */
    data class Geometry(
        val contentLeftPx: Float,
        val contentWidthPx: Float,
        val bottomAreaTopPx: Float,
        val bottomAreaHeightPx: Float,
        val scaleX: Float,
        val visualPtPx: Float,
    ) {
        fun isVisible(): Boolean =
            visualPtPx > 0f &&
                bottomAreaHeightPx >= MIN_VISIBLE_BOTTOM_AREA_PT * visualPtPx

        fun centerX(button: Int): Float {
            val inset = SIDE_CENTER_INSET_PT * scaleX
            return when (button) {
                HIDE_KEYBOARD -> contentLeftPx + inset
                else -> contentLeftPx + contentWidthPx - inset
            }
        }

        fun centerY(): Float =
            bottomAreaTopPx + CENTER_TOP_OFFSET_PT * visualPtPx

        fun buttonAt(x: Float, y: Float): Int {
            if (!isVisible()) return NONE
            val halfY = HIT_HALF_PT * visualPtPx
            if (abs(y - centerY()) > halfY) return NONE
            val halfX = HIT_HALF_PT * scaleX
            if (abs(x - centerX(HIDE_KEYBOARD)) <= halfX) return HIDE_KEYBOARD
            if (abs(x - centerX(CLIPBOARD)) <= halfX) return CLIPBOARD
            return NONE
        }
    }

    fun geometry(metrics: KeyboardMetrics): Geometry = Geometry(
        contentLeftPx = metrics.contentLeftPx,
        contentWidthPx = metrics.contentWidthPx,
        bottomAreaTopPx = metrics.bottomAreaTopPx,
        bottomAreaHeightPx = metrics.bottomAreaHeightPx,
        scaleX = metrics.scaleX,
        visualPtPx = metrics.appearance.visualPtPx,
    )

    fun geometry(t9: T9Metrics, qwerty: KeyboardMetrics): Geometry = Geometry(
        contentLeftPx = qwerty.contentLeftPx,
        contentWidthPx = qwerty.contentWidthPx,
        bottomAreaTopPx = t9.bottomAreaTopPx,
        bottomAreaHeightPx = t9.bottomAreaHeightPx,
        scaleX = qwerty.scaleX,
        visualPtPx = qwerty.appearance.visualPtPx,
    )

    fun isVisible(metrics: KeyboardMetrics): Boolean {
        return geometry(metrics).isVisible()
    }

    fun centerX(metrics: KeyboardMetrics, button: Int): Float {
        return geometry(metrics).centerX(button)
    }

    fun centerY(metrics: KeyboardMetrics): Float =
        geometry(metrics).centerY()

    /** Returns [HIDE_KEYBOARD], [CLIPBOARD] or [NONE] for the touch point. */
    fun buttonAt(metrics: KeyboardMetrics, x: Float, y: Float): Int {
        return geometry(metrics).buttonAt(x, y)
    }
}
