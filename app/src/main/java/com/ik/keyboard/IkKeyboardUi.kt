package com.ik.keyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.capsule.ContinuousRoundedRectangle
import io.github.neoruaa.glasmio.core.GlasmioTheme
import io.github.neoruaa.glasmio.glass.GlasmioBackdropHost
import io.github.neoruaa.glasmio.glass.GlassSurface
import io.github.neoruaa.glasmio.glass.NavigationGlassMaterial

@Composable
fun IkKeyboard(onText: (String) -> Unit, onDelete: () -> Unit, onEnter: () -> Unit) {
    var shifted by remember { mutableStateOf(false) }
    var symbols by remember { mutableStateOf(false) }

    GlasmioTheme(isDark = true) {
        GlasmioBackdropHost(
            modifier = Modifier.fillMaxWidth().height(272.dp),
            sampledContent = {
                Box(Modifier.fillMaxSize().background(
                    Brush.linearGradient(listOf(Color(0xFF182333), Color(0xFF34384E), Color(0xFF172A3C), Color(0xFF20202C)))
                )) {
                    Box(Modifier.align(Alignment.TopStart).padding(start = 35.dp, top = 18.dp).clip(CircleShape).background(Color(0xFF7BBEFF).copy(alpha = .55f)).height(90.dp).fillMaxWidth(.32f))
                    Box(Modifier.align(Alignment.BottomEnd).padding(end = 24.dp, bottom = 18.dp).clip(CircleShape).background(Color(0xFFB68CFF).copy(alpha = .45f)).height(105.dp).fillMaxWidth(.34f))
                }
            },
            overlayContent = {
                Column(
                    Modifier.fillMaxSize().padding(start = 5.dp, end = 5.dp, top = 7.dp, bottom = 5.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(Modifier.fillMaxWidth().height(34.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        listOf("ik.", "✦", "⋯").forEach { item ->
                            GlassSurface(Modifier.weight(1f).height(32.dp), shape = ContinuousRoundedRectangle(18.dp), material = NavigationGlassMaterial.RegularSmall, onClick = {}) {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text(item, color = Color.White.copy(.92f), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                    if (!symbols) {
                        KeyRow(listOf("q","w","e","r","t","y","u","i","o","p"), shifted, onText)
                        KeyRow(listOf("a","s","d","f","g","h","j","k","l"), shifted, onText, inset = 14.dp)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            SpecialKey("⇧", Modifier.weight(1.35f)) { shifted = !shifted }
                            listOf("z","x","c","v","b","n","m").forEach { key ->
                                LetterKey(key, shifted, Modifier.weight(1f)) { onText(if (shifted) key.uppercase() else key) }
                            }
                            SpecialKey("⌫", Modifier.weight(1.35f), onClick = onDelete)
                        }
                    } else {
                        KeyRow(listOf("1","2","3","4","5","6","7","8","9","0"), false, onText)
                        KeyRow(listOf("@","#","$","%","&","-","+","(",")","/"), false, onText, inset = 5.dp)
                        KeyRow(listOf("*","'",";",":","!","?"), false, onText, inset = 18.dp)
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        SpecialKey(if (symbols) "ABC" else "123", Modifier.weight(1.25f)) { symbols = !symbols }
                        SpecialKey(",", Modifier.weight(.85f)) { onText(",") }
                        GlassSurface(Modifier.weight(4.6f).height(43.dp), shape = ContinuousRoundedRectangle(12.dp), material = NavigationGlassMaterial.RegularMedium, onClick = { onText(" ") }) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("English (US)", color = Color.White.copy(.82f), fontSize = 11.sp)
                            }
                        }
                        SpecialKey(".", Modifier.weight(.85f)) { onText(".") }
                        SpecialKey("↵", Modifier.weight(1.25f), onClick = onEnter)
                    }
                }
            }
        )
    }
}

@Composable
private fun KeyRow(keys: List<String>, shifted: Boolean, onText: (String) -> Unit, inset: androidx.compose.ui.unit.Dp = 0.dp) {
    Row(Modifier.fillMaxWidth().padding(horizontal = inset), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        keys.forEach { key ->
            LetterKey(key, shifted, Modifier.weight(1f)) { onText(if (shifted) key.uppercase() else key) }
        }
    }
}

@Composable
private fun LetterKey(key: String, shifted: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    GlassSurface(modifier.height(43.dp), shape = ContinuousRoundedRectangle(11.dp), material = NavigationGlassMaterial.RegularSmall, onClick = onClick) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(if (shifted) key.uppercase() else key, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun SpecialKey(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    GlassSurface(modifier.height(43.dp), shape = ContinuousRoundedRectangle(12.dp), material = NavigationGlassMaterial.RegularMedium, onClick = onClick) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}
