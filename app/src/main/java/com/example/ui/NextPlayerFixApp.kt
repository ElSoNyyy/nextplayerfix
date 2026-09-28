package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Launch
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.LogEntry
import com.example.NextPlayerFixViewModel
import com.example.NextPlayerUiState
import com.example.ui.theme.AmberPending
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.CyanDark
import com.example.ui.theme.CyanLight
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.IndigoLight
import com.example.ui.theme.RoseError
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate850
import com.example.ui.theme.Slate900
import com.example.ui.theme.Slate950
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NextPlayerFixApp(
    viewModel: NextPlayerFixViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    LaunchedEffect(uiState.statusMessage) {
        uiState.statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(CyanDark),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "NextPlayer Fix Icon",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "NextPlayer Fix",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "LSPosed Module by elsony",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyanAccent
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.refreshStatus() },
                        modifier = Modifier.testTag("refresh_status_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh Status",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = { viewModel.resetToDefaults() },
                        modifier = Modifier.testTag("reset_defaults_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.RestartAlt,
                            contentDescription = "Reset Settings",
                            tint = Slate400
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Slate950
                )
            )
        },
        containerColor = Slate950
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Status banner header
            StatusHeaderBanner(
                isLsposedActive = uiState.isLsposedActive,
                onOpenLsposed = { viewModel.openLsposedManager(context) },
                onSelfTest = { viewModel.triggerSelfTest() }
            )

            // Primary Tab Navigation
            TabRow(
                selectedTabIndex = uiState.selectedTab,
                containerColor = Slate900,
                contentColor = CyanAccent,
                indicator = { tabPositions ->
                    if (uiState.selectedTab < tabPositions.size) {
                        SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[uiState.selectedTab]),
                            color = CyanAccent,
                            height = 3.dp
                        )
                    }
                }
            ) {
                Tab(
                    selected = uiState.selectedTab == 0,
                    onClick = { viewModel.selectTab(0) },
                    text = { Text("Tweaks", fontWeight = FontWeight.SemiBold) },
                    icon = { Icon(Icons.Default.Tune, contentDescription = "Tweaks") },
                    selectedContentColor = CyanAccent,
                    unselectedContentColor = Slate400,
                    modifier = Modifier.testTag("tab_tweaks")
                )
                Tab(
                    selected = uiState.selectedTab == 1,
                    onClick = { viewModel.selectTab(1) },
                    text = { Text("LSPosed Guide", fontWeight = FontWeight.SemiBold) },
                    icon = { Icon(Icons.Default.Info, contentDescription = "LSPosed Guide") },
                    selectedContentColor = CyanAccent,
                    unselectedContentColor = Slate400,
                    modifier = Modifier.testTag("tab_guide")
                )
                Tab(
                    selected = uiState.selectedTab == 2,
                    onClick = { viewModel.selectTab(2) },
                    text = { Text("Diagnostics", fontWeight = FontWeight.SemiBold) },
                    icon = { Icon(Icons.Default.GraphicEq, contentDescription = "Diagnostics") },
                    selectedContentColor = CyanAccent,
                    unselectedContentColor = Slate400,
                    modifier = Modifier.testTag("tab_diagnostics")
                )
            }

            // Tab Content
            when (uiState.selectedTab) {
                0 -> TweaksTabContent(
                    uiState = uiState,
                    onUpdateConfig = { viewModel.updateConfig(it) },
                    onOpenNextPlayer = { viewModel.openNextPlayer(context) }
                )
                1 -> SetupGuideTabContent(
                    onOpenLsposed = { viewModel.openLsposedManager(context) },
                    onCopyText = { text ->
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = ClipData.newPlainText("module.prop", text)
                        clipboard.setPrimaryClip(clip)
                        scope.launch { snackbarHostState.showSnackbar("Copied module.prop to clipboard!") }
                    }
                )
                2 -> DiagnosticsTabContent(
                    uiState = uiState,
                    onTriggerSelfTest = { viewModel.triggerSelfTest() },
                    onClearLogs = { viewModel.clearLogs() }
                )
            }
        }
    }
}

@Composable
fun StatusHeaderBanner(
    isLsposedActive: Boolean,
    onOpenLsposed: () -> Unit,
    onSelfTest: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag("lsposed_status_card"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isLsposedActive) Slate850 else Color(0xFF1E1710)
        ),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(
                if (isLsposedActive) EmeraldActive.copy(alpha = 0.5f) else AmberPending.copy(alpha = 0.5f)
            )
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(if (isLsposedActive) EmeraldActive else AmberPending)
                )
                Column {
                    Text(
                        text = if (isLsposedActive) "LSPosed Hook Active" else "LSPosed Hook Inactive",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isLsposedActive) EmeraldLight else AmberPending
                    )
                    Text(
                        text = if (isLsposedActive)
                            "Runtime hooks injected into Next Player"
                        else
                            "Enable module in LSPosed Manager & reboot Next Player",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate400
                    )
                }
            }

            if (!isLsposedActive) {
                Button(
                    onClick = onOpenLsposed,
                    colors = ButtonDefaults.buttonColors(containerColor = AmberPending),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("activate_module_button")
                ) {
                    Text("Activate", color = Slate950, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                IconButton(onClick = onSelfTest) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Hook Verified",
                        tint = EmeraldActive
                    )
                }
            }
        }
    }
}

@Composable
fun TweaksTabContent(
    uiState: NextPlayerUiState,
    onUpdateConfig: (com.elsony.nextplayerfix.FixConfig) -> Unit,
    onOpenNextPlayer: () -> Unit
) {
    val config = uiState.config

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Target App Status Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("target_app_card"),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Slate900)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Slate800),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.VideoLibrary,
                                contentDescription = "Next Player App",
                                tint = CyanAccent,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Next Player",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = if (uiState.isNextPlayerInstalled)
                                    "Installed: v${uiState.nextPlayerVersion}"
                                else
                                    "Target app not installed",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (uiState.isNextPlayerInstalled) EmeraldLight else AmberPending
                            )
                        }
                    }

                    Button(
                        onClick = onOpenNextPlayer,
                        colors = ButtonDefaults.buttonColors(containerColor = Slate800),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("open_nextplayer_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (uiState.isNextPlayerInstalled) "Launch" else "Get App",
                                color = CyanAccent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = Icons.Default.Launch,
                                contentDescription = "Open Next Player",
                                tint = CyanAccent,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }

        // Section: Playback & Background
        item {
            SectionHeader(title = "Background & Playback", icon = Icons.Default.PlayCircle)
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Slate900)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    FeatureToggleRow(
                        title = "Background Playback",
                        subtitle = "Keep video audio playing when switching apps or locking the screen",
                        checked = config.backgroundPlayback,
                        onCheckedChange = { onUpdateConfig(config.copy(backgroundPlayback = it)) },
                        testTag = "toggle_background_playback"
                    )

                    FeatureToggleRow(
                        title = "Remember Playback Position",
                        subtitle = "Always resume playback from where you left off across all video sources",
                        checked = config.rememberPosition,
                        onCheckedChange = { onUpdateConfig(config.copy(rememberPosition = it)) },
                        testTag = "toggle_remember_position"
                    )

                    FeatureToggleRow(
                        title = "Preserve on Headset Disconnect",
                        subtitle = "Do not auto-pause when Bluetooth earphones or wired headset disconnect",
                        checked = config.preventPauseHeadset,
                        onCheckedChange = { onUpdateConfig(config.copy(preventPauseHeadset = it)) },
                        testTag = "toggle_prevent_pause"
                    )
                }
            }
        }

        // Section: Audio & Sound
        item {
            SectionHeader(title = "Audio & Focus Management", icon = Icons.Default.VolumeUp)
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Slate900)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    FeatureToggleRow(
                        title = "Ignore Audio Focus Loss",
                        subtitle = "Prevent notification chimes and navigation voice alerts from pausing or lowering (ducking) your media audio",
                        checked = config.ignoreAudioFocus,
                        onCheckedChange = { onUpdateConfig(config.copy(ignoreAudioFocus = it)) },
                        testTag = "toggle_ignore_audio_focus"
                    )

                    FeatureToggleRow(
                        title = "Volume Boost",
                        subtitle = "Exceed standard Android 100% volume ceiling up to 200%",
                        checked = config.volumeBoost,
                        onCheckedChange = { onUpdateConfig(config.copy(volumeBoost = it)) },
                        testTag = "toggle_volume_boost"
                    )

                    AnimatedVisibility(visible = config.volumeBoost) {
                        Column(modifier = Modifier.padding(top = 4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Maximum Volume Ceiling",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Slate200
                                )
                                Text(
                                    text = "${config.volumeBoostPercent}%",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = CyanAccent
                                )
                            }
                            Slider(
                                value = config.volumeBoostPercent.toFloat(),
                                onValueChange = { onUpdateConfig(config.copy(volumeBoostPercent = it.roundToInt())) },
                                valueRange = 100f..200f,
                                steps = 9,
                                colors = SliderDefaults.colors(
                                    thumbColor = CyanAccent,
                                    activeTrackColor = CyanAccent,
                                    inactiveTrackColor = Slate800
                                ),
                                modifier = Modifier.testTag("slider_volume_boost")
                            )
                        }
                    }
                }
            }
        }

        // Section: Video Performance & Codecs
        item {
            SectionHeader(title = "Video & Codec Overrides", icon = Icons.Default.Speed)
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Slate900)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    FeatureToggleRow(
                        title = "Unlock High Playback Speeds",
                        subtitle = "Permits high playback speed settings up to 5.0x without distortion",
                        checked = config.unlockSpeed,
                        onCheckedChange = { onUpdateConfig(config.copy(unlockSpeed = it)) },
                        testTag = "toggle_unlock_speed"
                    )

                    AnimatedVisibility(visible = config.unlockSpeed) {
                        Column(modifier = Modifier.padding(top = 4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Max Permitted Speed",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Slate200
                                )
                                Text(
                                    text = String.format(java.util.Locale.US, "%.1fx", config.maxSpeed),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = IndigoLight
                                )
                            }
                            Slider(
                                value = config.maxSpeed,
                                onValueChange = { onUpdateConfig(config.copy(maxSpeed = it)) },
                                valueRange = 2.0f..5.0f,
                                steps = 11,
                                colors = SliderDefaults.colors(
                                    thumbColor = IndigoLight,
                                    activeTrackColor = IndigoLight,
                                    inactiveTrackColor = Slate800
                                ),
                                modifier = Modifier.testTag("slider_max_speed")
                            )
                        }
                    }

                    FeatureToggleRow(
                        title = "Hardware Codec Fallback",
                        subtitle = "Fixes black screen rendering on Exynos/Snapdragon chips with Dolby Vision Profile 7 & 10-bit HEVC by prioritizing stable decoders",
                        checked = config.codecFallback,
                        onCheckedChange = { onUpdateConfig(config.copy(codecFallback = it)) },
                        testTag = "toggle_codec_fallback"
                    )
                }
            }
        }

        // Section: Gestures & Seek
        item {
            SectionHeader(title = "Navigation & Gestures", icon = Icons.Default.Tune)
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Slate900)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Double Tap Seek Duration",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Text(
                        text = "Choose the jump interval for double-tapping the left/right screen edges:",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate400
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(5, 10, 15, 30).forEach { seconds ->
                            val isSelected = config.seekSeconds == seconds
                            FilterChip(
                                selected = isSelected,
                                onClick = { onUpdateConfig(config.copy(seekSeconds = seconds)) },
                                label = { Text("${seconds}s", fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyanDark,
                                    selectedLabelColor = Color.White,
                                    containerColor = Slate800,
                                    labelColor = Slate200
                                ),
                                modifier = Modifier.testTag("seek_step_${seconds}s")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FeatureToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Slate400
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = CyanAccent,
                uncheckedThumbColor = Slate400,
                uncheckedTrackColor = Slate800
            )
        )
    }
}

@Composable
fun SectionHeader(title: String, icon: ImageVector) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = CyanAccent,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = Slate200
        )
    }
}

@Composable
fun SetupGuideTabContent(
    onOpenLsposed: () -> Unit,
    onCopyText: (String) -> Unit
) {
    val modulePropContent = """
        id=nextplayer-lsposed
        name=NextPlayer Fix (LSPosed Module)
        version=v1.0.0
        versionCode=100
        author=elsony
        description=LSPosed module to enhance Next Player with background playback, custom playback speeds, audio focus controls, and decoder fixes.
    """.trimIndent()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Installation & LSPosed Setup",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Text(
                text = "Follow these steps to activate NextPlayer Fix on your Android device:",
                style = MaterialTheme.typography.bodySmall,
                color = Slate400
            )
        }

        val steps = listOf(
            Triple("1", "Root & Zygisk Framework", "Ensure Magisk, KernelSU, or APatch is installed with Zygisk enabled in settings."),
            Triple("2", "LSPosed Zygisk Module", "Install LSPosed Zygisk release from GitHub releases and reboot your device."),
            Triple("3", "Enable Module in LSPosed Manager", "Open LSPosed Manager app -> Navigate to Modules tab -> Find 'NextPlayer Fix' and toggle it ON."),
            Triple("4", "Select Target App Scope", "Ensure 'Next Player' (dev.anilbeesetti.nextplayer) is checked under the module's target scope."),
            Triple("5", "Restart Next Player", "Force close Next Player or restart the app for all background and codec hooks to take effect.")
        )

        items(steps) { (num, title, desc) ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Slate900)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(CyanDark),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = num,
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate400
                        )
                    }
                }
            }
        }

        item {
            Button(
                onClick = onOpenLsposed,
                colors = ButtonDefaults.buttonColors(containerColor = CyanDark),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("launch_lsposed_button"),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Launch, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Open LSPosed Manager", fontWeight = FontWeight.Bold)
            }
        }

        // module.prop Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Slate900)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Magisk / KernelSU module.prop",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        IconButton(
                            onClick = { onCopyText(modulePropContent) },
                            modifier = Modifier.testTag("copy_module_prop_button")
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = CyanAccent)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Slate950)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = modulePropContent,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = CyanLight
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DiagnosticsTabContent(
    uiState: NextPlayerUiState,
    onTriggerSelfTest: () -> Unit,
    onClearLogs: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Slate900)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Module Self-Test",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Text(
                        text = "Triggers runtime reflection on ModuleStatus.isModuleActive() to verify if the LSPosed XposedBridge intercepted the method call.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate400
                    )

                    Button(
                        onClick = onTriggerSelfTest,
                        colors = ButtonDefaults.buttonColors(containerColor = IndigoAccent),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("run_self_test_button")
                    ) {
                        Text("Run Hook Self-Test", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Live Log Output
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Diagnostics & Event Log",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                IconButton(
                    onClick = onClearLogs,
                    modifier = Modifier.testTag("clear_logs_button")
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Clear Logs", tint = Slate400)
                }
            }
        }

        if (uiState.logs.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Slate900)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No diagnostic events yet. Use tweaks or run self-test.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate400
                        )
                    }
                }
            }
        } else {
            items(uiState.logs.reversed()) { log ->
                val badgeColor = when (log.level) {
                    "SUCCESS" -> EmeraldActive
                    "WARN" -> AmberPending
                    "ERROR" -> RoseError
                    "CONFIG" -> IndigoLight
                    else -> CyanAccent
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = Slate900)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = log.timestamp,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = Slate400
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(badgeColor.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = log.level,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = badgeColor
                            )
                        }
                        Text(
                            text = log.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate200,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
