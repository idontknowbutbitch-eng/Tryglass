package com.ik.keyboard

import android.inputmethodservice.InputMethodService
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner

class IkKeyboardService : InputMethodService() {
    private var imeLifecycleOwner: ImeLifecycleOwner? = null

    override fun onEvaluateInputViewShown(): Boolean = true

    override fun onCreateInputView(): View {
        val owner = ImeLifecycleOwner()
        imeLifecycleOwner = owner

        return ComposeView(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                (280 * resources.displayMetrics.density).toInt()
            )
            minimumHeight = (280 * resources.displayMetrics.density).toInt()
            setViewTreeLifecycleOwner(owner)
            owner.start()
            setContent {
                IkKeyboard(
                    onText = { currentInputConnection?.commitText(it, 1) },
                    onDelete = { currentInputConnection?.deleteSurroundingText(1, 0) },
                    onEnter = {
                        currentInputConnection?.sendKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_ENTER))
                        currentInputConnection?.sendKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_UP, android.view.KeyEvent.KEYCODE_ENTER))
                    }
                )
            }
        }
    }

    override fun onDestroy() {
        imeLifecycleOwner?.destroy()
        imeLifecycleOwner = null
        super.onDestroy()
    }

    private class ImeLifecycleOwner : LifecycleOwner {
        private val registry = LifecycleRegistry(this)
        override val lifecycle: Lifecycle get() = registry
        fun start() {
            registry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
            registry.handleLifecycleEvent(Lifecycle.Event.ON_START)
            registry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        }
        fun destroy() {
            registry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
            registry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
            registry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        }
    }
}
