package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ArcCyan
import com.example.ui.theme.ArcCyanDark
import com.example.ui.theme.ArcGold
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.StatusGreen
import com.example.ui.viewmodel.JarvisViewModel

@Composable
fun SettingsScreen(viewModel: JarvisViewModel) {
    val isUrduMode by viewModel.isUrduMode.collectAsState()
    val customApiKey by viewModel.customApiKey.collectAsState()
    val pitch by viewModel.ttsPitch.collectAsState()
    val speed by viewModel.ttsSpeed.collectAsState()

    var apiKeyInput by remember(customApiKey) { mutableStateOf(customApiKey) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = if (isUrduMode) "JARVIS پروٹوکول اور ترتیبات" else "J.A.R.V.I.S. CONFIGURATION",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = ArcCyan
            )
            Text(
                text = "Voice, Language & AI Core Parameters",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                color = ArcGold
            )
        }

        // Language Config Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Language, contentDescription = "Language", tint = ArcCyan, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = if (isUrduMode) "زبان (Language Protocol)" else "Primary Language",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 13.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = if (isUrduMode) "اردو (Urdu Mode Active)" else "English (US Protocol)",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    color = ArcGold
                                )
                            }
                        }

                        Switch(
                            checked = isUrduMode,
                            onCheckedChange = { viewModel.toggleUrduMode(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ArcGold,
                                checkedTrackColor = DarkSurfaceVariant
                            ),
                            modifier = Modifier.testTag("language_switch")
                        )
                    }
                }
            }
        }

        // Voice Tone Config Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.RecordVoiceOver, contentDescription = "Voice", tint = ArcGold, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isUrduMode) "JARVIS آواز کی ترتیبات" else "VOICE SYNTHESIS TUNING",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = ArcGold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Voice Pitch: ${String.format("%.2f", pitch)}x", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = Color.White)
                    Slider(
                        value = pitch,
                        onValueChange = { viewModel.updateTtsSettings(it, speed) },
                        valueRange = 0.5f..1.5f,
                        colors = SliderDefaults.colors(thumbColor = ArcCyan, activeTrackColor = ArcCyan)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Speech Rate: ${String.format("%.2f", speed)}x", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = Color.White)
                    Slider(
                        value = speed,
                        onValueChange = { viewModel.updateTtsSettings(pitch, it) },
                        valueRange = 0.5f..1.5f,
                        colors = SliderDefaults.colors(thumbColor = ArcCyan, activeTrackColor = ArcCyan)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            val testMsg = if (isUrduMode) {
                                "سسٹم آواز کی ٹیسٹنگ مکمل ہے۔ میں جاروس ہوں۔"
                            } else {
                                "Testing voice synthesis frequency, sir. Audio core functional."
                            }
                            viewModel.speak(testMsg)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceVariant, contentColor = ArcCyan),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ArcCyanDark),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("TEST VOICE", fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                    }
                }
            }
        }

        // Gemini AI Secret Key Config
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Key, contentDescription = "API Key", tint = StatusGreen, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isUrduMode) "Gemini AI کیز (Secrets)" else "GEMINI AI CORE CREDENTIALS",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = StatusGreen
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "JARVIS uses Gemini 3.5 Flash for natural language reasoning. Keys configured in AI Studio secrets are loaded automatically.",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = Color.LightGray
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = apiKeyInput,
                        onValueChange = {
                            apiKeyInput = it
                            viewModel.updateApiKey(it)
                        },
                        label = { Text("Custom Gemini API Key (Optional)", fontFamily = FontFamily.Monospace) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ArcCyan,
                            unfocusedBorderColor = DarkCardBorder,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                }
            }
        }

        // Voice Wake Phrases Info Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkCardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Mic, contentDescription = "Wake Word", tint = ArcCyan, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isUrduMode) "آواز سے کمانڈ دینے والے جملے" else "VOICE WAKE PHRASES",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = ArcCyan
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val phrases = listOf(
                        "• \"Hey Jarvis, the system is activated\"",
                        "• \"Flashlight on / ٹارچ آن کریں\"",
                        "• \"Check battery / بیٹری کا کیا سٹیٹس ہے\"",
                        "• \"System status / ڈائیگنوسٹک رپورٹ\"",
                        "• \"Open camera / کیمرہ کھولیں\"",
                        "• \"Urdu mode / انگلش موڈ\""
                    )

                    phrases.forEach { phrase ->
                        Text(phrase, fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = Color.White, modifier = Modifier.padding(vertical = 2.dp))
                    }
                }
            }
        }
    }
}
