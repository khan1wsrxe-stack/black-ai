package com.example.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ArcCrimson
import com.example.ui.theme.ArcCyan
import com.example.ui.theme.ArcCyanDark
import com.example.ui.theme.ArcGold
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.StatusGreen
import com.example.ui.viewmodel.JarvisViewModel
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ArcReactorScreen(viewModel: JarvisViewModel) {
    val isListening by viewModel.isListening.collectAsState()
    val isSpeaking by viewModel.isSpeaking.collectAsState()
    val transcript by viewModel.transcript.collectAsState()
    val lastResponse by viewModel.lastJarvisResponse.collectAsState()
    val isUrduMode by viewModel.isUrduMode.collectAsState()
    val voiceRms by viewModel.voiceRms.collectAsState()
    val battery by viewModel.batteryStatus.collectAsState()

    var textInput by remember { mutableStateOf("") }

    val infiniteTransition = rememberInfiniteTransition(label = "ArcRotation")
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ArcRotationAngle"
    )

    val innerRotationAngle by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "InnerArcRotationAngle"
    )

    val pulseScale = remember { Animatable(1f) }
    LaunchedEffect(isListening, isSpeaking, voiceRms) {
        if (isListening || isSpeaking) {
            val target = 1.0f + (voiceRms / 20f).coerceIn(0.05f, 0.3f)
            pulseScale.animateTo(target, tween(200))
        } else {
            pulseScale.animateTo(1.0f, tween(300))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Sci-Fi Status Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(if (isListening) ArcCrimson else StatusGreen)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isUrduMode) "سسٹم فعال اور آن لائن" else "SYSTEM ACTIVATED",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = ArcCyan
                )
            }

            // Language quick badge
            Surface(
                color = DarkSurfaceVariant,
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, ArcCyan.copy(alpha = 0.4f)),
                modifier = Modifier.clickable { viewModel.toggleUrduMode(!isUrduMode) }
            ) {
                Text(
                    text = if (isUrduMode) "اردو MODE" else "ENG MODE",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = ArcGold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Futuristic Arc Reactor Visualizer Core
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .size(240.dp)
                    .testTag("arc_reactor_canvas")
            ) {
                val center = Offset(size.width / 2, size.height / 2)
                val baseRadius = size.width / 2 * pulseScale.value

                // Outer Glow ring
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            if (isListening) ArcCrimson.copy(alpha = 0.6f) else ArcCyan.copy(alpha = 0.4f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = baseRadius * 1.2f
                    ),
                    radius = baseRadius * 1.2f,
                    center = center
                )

                // Rotating Outer Tech Dashes
                rotate(rotationAngle, center) {
                    val segments = 12
                    for (i in 0 until segments) {
                        val angle = (i * (360f / segments)) * (Math.PI / 180).toFloat()
                        val r1 = baseRadius * 0.85f
                        val r2 = baseRadius * 0.98f
                        val start = Offset(center.x + r1 * cos(angle), center.y + r1 * sin(angle))
                        val end = Offset(center.x + r2 * cos(angle), center.y + r2 * sin(angle))
                        drawLine(
                            color = ArcCyan,
                            start = start,
                            end = end,
                            strokeWidth = 3.dp.toPx()
                        )
                    }
                }

                // Rotating Inner Core Ring
                rotate(innerRotationAngle, center) {
                    drawCircle(
                        color = ArcGold,
                        radius = baseRadius * 0.7f,
                        center = center,
                        style = Stroke(width = 2.dp.toPx())
                    )

                    val innerSegments = 6
                    val path = Path()
                    for (i in 0 until innerSegments) {
                        val angle = (i * (360f / innerSegments)) * (Math.PI / 180).toFloat()
                        val r = baseRadius * 0.68f
                        val pt = Offset(center.x + r * cos(angle), center.y + r * sin(angle))
                        if (i == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
                    }
                    path.close()
                    drawPath(path = path, color = ArcGold.copy(alpha = 0.5f), style = Stroke(width = 1.5.dp.toPx()))
                }

                // Center Arc Reactor Light Core
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White,
                            ArcCyan,
                            ArcCyanDark,
                            Color.Transparent
                        ),
                        center = center,
                        radius = baseRadius * 0.45f
                    ),
                    radius = baseRadius * 0.45f,
                    center = center
                )
            }

            // Status center text overlay
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isListening) "LISTENING..." else if (isSpeaking) "SPEAKING..." else "J.A.R.V.I.S.",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.White
                )
                Text(
                    text = if (isUrduMode) "سسٹم تیار ہے" else "ONLINE",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    color = ArcCyan,
                    letterSpacing = 2.sp
                )
            }
        }

        // JARVIS Voice Output Display Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            color = DarkSurface,
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, ArcCyan.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Psychology,
                            contentDescription = "JARVIS AI",
                            tint = ArcGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "J.A.R.V.I.S. VOICE TERMINAL",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ArcGold
                        )
                    }
                    Text(
                        text = "PWR: ${battery.level}%",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = StatusGreen
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = lastResponse,
                    fontFamily = if (isUrduMode) FontFamily.Default else FontFamily.Monospace,
                    fontSize = 14.sp,
                    color = Color.White,
                    lineHeight = 20.sp,
                    modifier = Modifier.fillMaxWidth()
                )

                if (transcript.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "> User: $transcript",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        color = ArcCyan.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Quick Command Action Chips
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val chips = if (isUrduMode) {
                listOf("سسٹم سٹیٹس", "ٹارچ آن", "بیٹری چیک", "انگلش موڈ")
            } else {
                listOf("Hey Jarvis", "System Status", "Flashlight On", "Check Battery", "Urdu Mode")
            }

            chips.forEach { chipText ->
                AssistChip(
                    onClick = {
                        if (chipText == "Urdu Mode" || chipText == "اردو موڈ") {
                            viewModel.toggleUrduMode(true)
                        } else if (chipText == "English Mode" || chipText == "انگلش موڈ") {
                            viewModel.toggleUrduMode(false)
                        } else {
                            viewModel.processUserInput(chipText)
                        }
                    },
                    label = { Text(chipText, fontSize = 11.sp, fontFamily = FontFamily.Monospace) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = DarkSurfaceVariant,
                        labelColor = ArcCyan
                    ),
                    border = AssistChipDefaults.assistChipBorder(enabled = true, borderColor = ArcCyanDark.copy(alpha = 0.5f))
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Input Bar & Mic Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = textInput,
                onValueChange = { textInput = it },
                modifier = Modifier
                    .weight(1f)
                    .testTag("jarvis_input_field"),
                placeholder = {
                    Text(
                        text = if (isUrduMode) "حکم دیں (مثال: 'ٹارچ آن کریں')..." else "Command JARVIS (e.g. 'Hey Jarvis')...",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ArcCyan,
                    unfocusedBorderColor = DarkCardBorder,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = DarkSurface,
                    unfocusedContainerColor = DarkSurface
                ),
                shape = RoundedCornerShape(24.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (textInput.isNotBlank()) {
                            viewModel.processUserInput(textInput)
                            textInput = ""
                        }
                    }
                )
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Send Button
            if (textInput.isNotBlank()) {
                IconButton(
                    onClick = {
                        viewModel.processUserInput(textInput)
                        textInput = ""
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(ArcCyan)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send Command",
                        tint = DarkBackground
                    )
                }
            } else {
                // Voice Recognition Mic Orb
                IconButton(
                    onClick = {
                        if (isListening) viewModel.stopListening() else viewModel.startListening()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .shadow(8.dp, CircleShape)
                        .background(if (isListening) ArcCrimson else ArcCyan)
                        .testTag("mic_button")
                ) {
                    Icon(
                        imageVector = if (isListening) Icons.Default.MicOff else Icons.Default.Mic,
                        contentDescription = "Voice Activation",
                        tint = DarkBackground
                    )
                }
            }
        }
    }
}
