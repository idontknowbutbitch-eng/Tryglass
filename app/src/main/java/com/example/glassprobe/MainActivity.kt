package com.example.glassprobe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.neoruaa.glasmio.core.GlasmioTheme
import io.github.neoruaa.glasmio.glass.GlasmioBackdropHost
import io.github.neoruaa.glasmio.glass.GlassSurface
import io.github.neoruaa.glasmio.glass.NavigationGlassMaterial
import com.kyant.capsule.ContinuousRoundedRectangle

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { GlasmioTheme(isDark = true) { GlassProbeScreen() } }
    }
}

@Composable
private fun GlassProbeScreen() {
    GlasmioBackdropHost(
        modifier = Modifier.fillMaxSize(),
        sampledContent = {
            Box(
                Modifier.fillMaxSize().background(
                    Brush.linearGradient(
                        listOf(Color(0xFF07152F), Color(0xFF45206E), Color(0xFF087D91), Color(0xFF07152F))
                    )
                )
            ) {
                Box(Modifier.align(Alignment.TopStart).padding(start = 32.dp, top = 110.dp).size(170.dp).clip(CircleShape).background(Color(0xFFB04CFF).copy(alpha = .75f)))
                Box(Modifier.align(Alignment.BottomEnd).padding(end = 24.dp, bottom = 130.dp).size(210.dp).clip(CircleShape).background(Color(0xFF27D7E8).copy(alpha = .65f)))
                Box(Modifier.align(Alignment.Center).size(120.dp).clip(CircleShape).background(Color(0xFFFFB45C).copy(alpha = .55f)))
            }
        },
        overlayContent = {
            Column(
                Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 58.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Text("GLASMIO", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                Text("Liquid Glass\nRenderer Test", color = Color.White, fontSize = 34.sp, lineHeight = 39.sp, fontWeight = FontWeight.SemiBold)
                Text("A clean test using the real Glasmio glass module.", color = Color.White.copy(.78f), fontSize = 14.sp)
                Spacer(Modifier.height(10.dp))
                GlassSurface(
                    modifier = Modifier.fillMaxWidth().height(92.dp),
                    shape = ContinuousRoundedRectangle(26.dp),
                    material = NavigationGlassMaterial.RegularMedium,
                ) {
                    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.Center) {
                        Text("Regular Medium", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                        Text("Real backdrop blur + glass material", color = Color.White.copy(.78f), fontSize = 12.sp)
                    }
                }
                GlassSurface(
                    modifier = Modifier.fillMaxWidth().height(66.dp),
                    shape = ContinuousRoundedRectangle(22.dp),
                    material = NavigationGlassMaterial.RegularSmall,
                    onClick = {},
                ) {
                    Row(Modifier.fillMaxSize().padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Tap this glass control", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    }
                }
                GlassSurface(
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = ContinuousRoundedRectangle(27.dp),
                    material = NavigationGlassMaterial.Clear,
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("CLEAR MATERIAL", color = Color.White, fontSize = 12.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.weight(1f))
                Text("If these surfaces look glassy, the library is rendering correctly.", color = Color.White.copy(.8f), fontSize = 12.sp)
            }
        }
    )
}
