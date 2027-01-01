package com.ik.keyboard

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val crashFile = File(filesDir, "ik-last-crash.txt")
        val crashReport = crashFile.takeIf { it.exists() }?.readText().orEmpty()
        setContent {
            MaterialTheme {
                SetupScreen(
                    crashReport = crashReport,
                    onOpenSettings = { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) },
                    onShowPicker = {
                        (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
                            .showInputMethodPicker()
                    },
                    onCopyCrash = {
                        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("ik. crash report", crashReport))
                    }
                )
            }
        }
    }
}

@Composable
private fun SetupScreen(
    crashReport: String,
    onOpenSettings: () -> Unit,
    onShowPicker: () -> Unit,
    onCopyCrash: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().background(Color(0xFF101116)).padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("ik.", color = Color.White, style = MaterialTheme.typography.displayLarge)
        Spacer(Modifier.height(8.dp))
        Text("A Liquid Glass keyboard for Android.", color = Color(0xFFB8BAC5), style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(28.dp))
        Button(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth()) { Text("Enable ik. keyboard") }
        Spacer(Modifier.height(12.dp))
        Button(onClick = onShowPicker, modifier = Modifier.fillMaxWidth()) { Text("Switch to ik.") }
        Spacer(Modifier.height(18.dp))
        Text(
            "To try it: enable ik. in system keyboard settings, then choose it from the keyboard picker.",
            color = Color(0xFF8E91A0),
            style = MaterialTheme.typography.bodySmall
        )
        if (crashReport.isNotBlank()) {
            Spacer(Modifier.height(24.dp))
            Text("A crash report was captured.", color = Color(0xFFFFC66D))
            Spacer(Modifier.height(8.dp))
            Button(onClick = onCopyCrash, modifier = Modifier.fillMaxWidth()) {
                Text("Copy crash report")
            }
        }
    }
}
