package com.ik.keyboard

import android.inputmethodservice.InputMethodService
import android.view.View
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner

class IkKeyboardService : InputMethodService() {
    private var imeLifecycleOwner: ImeLifecycleOwner? = null

    override fun onCreateInputView(): View {
        val owner = ImeLifecycleOwner()
        imeLifecycleOwner = owner
        val composeView = ComposeView(this)
        composeView.setViewTreeLifecycleOwner(owner)
        owner.start()
        composeView.setContent {
            IkKeyboard(
                onText = { currentInputConnection?.commitText(it, 1) },
                onDelete = { currentInputConnection?.deleteSurroundingText(1, 0) },
                onEnter = {
                    currentInputConnection?.sendKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_ENTER))
                    currentInputConnection?.sendKeyEvent(android.view.KeyEvent(android.view.KeyEvent.ACTION_UP, android.view.KeyEvent.KEYCODE_ENTER))
                }
            )
        }
        return composeView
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
