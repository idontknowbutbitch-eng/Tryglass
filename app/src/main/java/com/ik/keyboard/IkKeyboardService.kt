package com.ik.keyboard

import android.inputmethodservice.InputMethodService
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner

/**
 * Compose normally receives lifecycle and saved-state owners from an Activity.
 * An InputMethodService is not an Activity, so the IME view must provide them.
 */
class IkKeyboardService : InputMethodService() {
    private var imeLifecycleOwner: ImeLifecycleOwner? = null

    override fun onEvaluateInputViewShown(): Boolean = true

    override fun onCreateInputView(): View {
        imeLifecycleOwner?.destroy()

        val owner = ImeLifecycleOwner()
        imeLifecycleOwner = owner
        owner.create()

        // The IME is hosted in a Dialog-backed window. Some Glasmio internals
        // resolve ViewTree owners from the window's parentPanel, not from the
        // ComposeView itself, so install the owners on the window decor BEFORE
        // InputMethodService attaches the returned input view.
        getWindow()?.window?.decorView?.let { decor ->
            decor.setViewTreeLifecycleOwner(owner)
            decor.setViewTreeSavedStateRegistryOwner(owner)
        }

        val height = (286 * resources.displayMetrics.density).toInt()
        return ComposeView(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                height
            )
            minimumHeight = height

            // Install both owners before Compose content is set.
            setViewTreeLifecycleOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)

            setContent {
                IkKeyboard(
                    onText = { value ->
                        currentInputConnection?.commitText(value, 1)
                    },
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
                                connection.sendKeyEvent(
                                    KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER)
                                )
                                connection.sendKeyEvent(
                                    KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER)
                                )
                            }
                        }
                    }
                )
            }
        }
    }

    override fun onStartInputView(info: android.view.inputmethod.EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        imeLifecycleOwner?.resume()
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        imeLifecycleOwner?.pause()
        super.onFinishInputView(finishingInput)
    }

    override fun onDestroy() {
        imeLifecycleOwner?.destroy()
        imeLifecycleOwner = null
        super.onDestroy()
    }

    private class ImeLifecycleOwner : LifecycleOwner, SavedStateRegistryOwner {
        private val lifecycleRegistry = LifecycleRegistry(this)
        private val savedStateController = SavedStateRegistryController.create(this)

        override val lifecycle: Lifecycle
            get() = lifecycleRegistry

        override val savedStateRegistry: SavedStateRegistry
            get() = savedStateController.savedStateRegistry

        init {
            savedStateController.performAttach()
            savedStateController.performRestore(null)
        }

        fun create() {
            if (lifecycleRegistry.currentState == Lifecycle.State.INITIALIZED) {
                lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
            }
        }

        fun resume() {
            if (lifecycleRegistry.currentState == Lifecycle.State.CREATED) {
                lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
            }
            if (lifecycleRegistry.currentState == Lifecycle.State.STARTED) {
                lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
            }
        }

        fun pause() {
            if (lifecycleRegistry.currentState == Lifecycle.State.RESUMED) {
                lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
            }
            if (lifecycleRegistry.currentState == Lifecycle.State.STARTED) {
                lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
            }
        }

        fun destroy() {
            pause()
            if (lifecycleRegistry.currentState != Lifecycle.State.DESTROYED) {
                lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
            }
        }
    }
}
