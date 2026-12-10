package com.nexusliquid.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexusliquid.app.live.LiveActivityManager
import com.nexusliquid.app.ui.components.LiquidGlassButton
import com.nexusliquid.app.ui.components.LiquidGlassCard
import com.nexusliquid.app.ui.components.LiquidGlassChip
import com.nexusliquid.app.ui.components.LiquidGlassTopHeader
import com.nexusliquid.app.ui.theme.LocalLiquidGlassPalette
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LiveActivitiesScreen(
    onBack: () -> Unit
) {
    val palette = LocalLiquidGlassPalette.current
    val timer by LiveActivityManager.timer.collectAsState()
    val stopwatch by LiveActivityManager.stopwatch.collectAsState()
    val recording by LiveActivityManager.screenRecording.collectAsState()
    val battery by LiveActivityManager.battery.collectAsState()
    val audio by LiveActivityManager.audioActivity.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 114.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LiquidGlassTopHeader(
                title = "Live Activities",
                subtitle = "Timer, Stopwatch, Screen Recording, Battery & Audio pill",
                onBack = onBack
            )
        }

        // Countdown Timer
        item {
            LiquidGlassCard(accentColor = Color(0xFFF59E0B)) {
                Text("Countdown Timer", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (timer.isActive) {
                        val rem = timer.remainingSeconds
                        String.format(Locale.US, "%02d:%02d", rem / 60, rem % 60)
                    } else "Inactive",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFBBF24)
                )
                Spacer(Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LiquidGlassChip(
                        label = "1 min",
                        selected = false,
                        onClick = { LiveActivityManager.startTimer(60L, "1m Timer") },
                        accentColor = Color(0xFFF59E0B)
                    )
                    LiquidGlassChip(
                        label = "5 min",
                        selected = false,
                        onClick = { LiveActivityManager.startTimer(300L, "5m Focus") },
                        accentColor = Color(0xFFF59E0B)
                    )
                    if (timer.isActive) {
                        LiquidGlassChip(
                            label = if (timer.isPaused) "Resume" else "Pause",
                            selected = true,
                            onClick = { LiveActivityManager.toggleTimerPause() },
                            accentColor = Color(0xFFF59E0B)
                        )
                        LiquidGlassChip(
                            label = "Stop",
                            selected = false,
                            onClick = { LiveActivityManager.stopTimer() },
                            accentColor = Color(0xFFEF4444)
                        )
                    }
                }
            }
        }

        // Stopwatch
        item {
            LiquidGlassCard(accentColor = palette.accent) {
                Text("Stopwatch", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                Spacer(Modifier.height(4.dp))
                val sec = stopwatch.elapsedMillis / 1000L
                val tenths = (stopwatch.elapsedMillis % 1000L) / 100L
                Text(
                    text = String.format(Locale.US, "%02d:%02d.%d", sec / 60, sec % 60, tenths),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.accent
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LiquidGlassButton(
                        text = if (stopwatch.isRunning) "Pause" else if (stopwatch.isActive) "Resume" else "Start",
                        onClick = {
                            if (stopwatch.isRunning) LiveActivityManager.pauseStopwatch()
                            else LiveActivityManager.startOrResumeStopwatch()
                        },
                        primary = true,
                        modifier = Modifier.weight(1f)
                    )
                    if (stopwatch.isActive) {
                        LiquidGlassButton(
                            text = "Reset",
                            onClick = { LiveActivityManager.resetStopwatch() },
                            primary = false,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Screen Recording, Battery, Audio status
        item {
            LiquidGlassCard(accentColor = Color(0xFF22C55E)) {
                Text("System Activity Monitors", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Screen Recording: ${if (recording.isRecording) "Recording (${recording.elapsedSeconds}s)" else "Idle — starts automatically when One UI Screen Recorder runs"}",
                    fontSize = 13.sp,
                    color = palette.textSecondary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Battery: ${battery.levelPercent}% · ${if (battery.isCharging) "Charging" else "Discharging"}",
                    fontSize = 13.sp,
                    color = palette.textSecondary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Audio Activity: ${if (audio.isAudioActive) audio.modeLabel else "No active audio stream"}",
                    fontSize = 13.sp,
                    color = palette.textSecondary
                )
                Spacer(Modifier.height(14.dp))
                LiquidGlassButton(
                    text = "Preview Battery Banner in Island",
                    onClick = {
                        LiveActivityManager.updateBattery(
                            levelPercent = battery.levelPercent,
                            isCharging = battery.isCharging,
                            triggerBanner = true
                        )
                    },
                    primary = false,
                    icon = Icons.Rounded.BatteryChargingFull,
                    accentColor = Color(0xFF22C55E),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
