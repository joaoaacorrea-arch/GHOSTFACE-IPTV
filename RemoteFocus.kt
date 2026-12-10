package com.ghostface.iptv.tv

import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup

/** Helpers para manter navegação previsível com D-pad em Android TV e Fire TV. */
object RemoteFocus {
    fun configure(view: View) {
        view.isFocusable = true
        view.isFocusableInTouchMode = true
        view.setOnFocusChangeListener { v, focused ->
            v.isSelected = focused
            v.scaleX = if (focused) 1.045f else 1f
            v.scaleY = if (focused) 1.045f else 1f
            v.alpha = if (focused) 1f else 0.88f
            v.elevation = if (focused) 12f else 0f
        }
    }

    fun focusFirst(container: ViewGroup) {
        container.post {
            if (container.hasFocus()) return@post
            val target = firstFocusable(container)
            target?.requestFocus()
        }
    }

    private fun firstFocusable(parent: ViewGroup): View? {
        for (i in 0 until parent.childCount) {
            val child = parent.getChildAt(i)
            if (child.isFocusable && child.visibility == View.VISIBLE && child.isEnabled) return child
            if (child is ViewGroup) firstFocusable(child)?.let { return it }
        }
        return null
    }

    /** Evita que teclas de transporte sejam confundidas com navegação de listas. */
    fun isTransportKey(keyCode: Int): Boolean = when (keyCode) {
        KeyEvent.KEYCODE_MEDIA_PLAY,
        KeyEvent.KEYCODE_MEDIA_PAUSE,
        KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,
        KeyEvent.KEYCODE_MEDIA_FAST_FORWARD,
        KeyEvent.KEYCODE_MEDIA_REWIND,
        KeyEvent.KEYCODE_MEDIA_NEXT,
        KeyEvent.KEYCODE_MEDIA_PREVIOUS -> true
        else -> false
    }
}
