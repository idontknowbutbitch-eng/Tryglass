package com.ik.keyboard

import android.inputmethodservice.InputMethodService
import android.view.View
import android.view.ViewGroup
import android.view.KeyEvent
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
        imeLifecycleOwner?.destroy()
        imeLifecycleOwner = owner

        val height = (286 * resources.displayMetrics.density).toInt()
        return ComposeView(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                height
            )
            minimumHeight = height
            setViewTreeLifecycleOwner(owner)
            owner.start()
            setContent {
                IkKeyboard(
                    onText = { value -> currentInputConnection?.commitText(value, 1) },
                    onDelete = {
                        currentInputConnection?.deleteSurroundingText(1, 0)
                    },
                    onEnter = {
                        val connection = currentInputConnection
                        val action = currentInputEditorInfo?.imeOptions?.and(0xff) ?: 0
                        if (connection != null) {
                            if (action != 0) {
                                connection.performEditorAction(action)
                            } else {
                                connection.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
                                connection.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
                            }
                        }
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
            if (registry.currentState != Lifecycle.State.DESTROYED) {
                registry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
                registry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
                registry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
            }
        }
    }
}
