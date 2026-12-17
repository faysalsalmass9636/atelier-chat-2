package com.atelier.generated.ui

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.* 

enum class Screen { HOME, LIBRARY, SETTINGS }

data class AppInfo(
    val name: String,
    val icon: ImageVector,
    val color: Color,
    val packageName: String = ""
)

@Composable
fun AppScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("launcher_prefs", Context.MODE_PRIVATE) }

    var currentScreen by remember { mutableStateOf(Screen.HOME) }
    var iconSize by remember { mutableStateOf(prefs.getFloat("icon_size", 60f)) }
    var showLabels by remember { mutableStateOf(prefs.getBoolean("show_labels", true)) }
    var wallpaperIndex by remember { mutableStateOf(prefs.getInt("wallpaper_index", 0)) }
    var searchQuery by remember { mutableStateOf("") }
    var launchingApp by remember { mutableStateOf<AppInfo?>(null) }

    val wallpapers = listOf(
        Brush.linearGradient(listOf(Color(0xFF5574f7), Color(0xFF9355f7))),
        Brush.linearGradient(listOf(Color(0xFFf75555), Color(0xFFf7a255))),
        Brush.linearGradient(listOf(Color(0xFF55f78d), Color(0xFF55e9f7))),
        Brush.linearGradient(listOf(Color(0xFF2c3e50), Color(0xFF000000)))
    )

    val apps = listOf(
        AppInfo("Photos", Icons.Default.Image, Color(0xFFFFD60A)),
        AppInfo("Camera", Icons.Default.PhotoCamera, Color(0xFF8E8E93)),
        AppInfo("Calendar", Icons.Default.CalendarToday, Color(0xFFFF3B30)),
        AppInfo("Notes", Icons.Default.StickyNote2, Color(0xFFFFCC00)),
        AppInfo("Music", Icons.Default.MusicNote, Color(0xFFFF2D55)),
        AppInfo("Maps", Icons.Default.Map, Color(0xFF34C759)),
        AppInfo("Weather", Icons.Default.Cloud, Color(0xFF5AC8FA)),
        AppInfo("Calculator", Icons.Default.Calculate, Color(0xFFFF9500)),
        AppInfo("Facebook", Icons.Default.Facebook, Color(0xFF007AFF)),
        AppInfo("WhatsApp", Icons.Default.Chat, Color(0xFF34C759)),
        AppInfo("YouTube", Icons.Default.PlayArrow, Color(0xFFFF0000)),
        AppInfo("Settings", Icons.Default.Settings, Color(0xFF8E8E93))
    )

    val dockApps = listOf(
        AppInfo("Phone", Icons.Default.Phone, Color(0xFF34C759)),
        AppInfo("Messages", Icons.Default.Message, Color(0xFF007AFF)),
        AppInfo("Safari", Icons.Default.Explore, Color(0xFFFFFFFF)),
        AppInfo("Settings", Icons.Default.Settings, Color(0xFF8E8E93))
    )

    BackHandler(enabled = currentScreen != Screen.HOME) {
        currentScreen = Screen.HOME
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Wallpaper
        Box(modifier = Modifier.fillMaxSize().background(wallpapers[wallpaperIndex]))

        Column(modifier = Modifier.fillMaxSize()) {
            StatusBar()
            
            Box(modifier = Modifier.weight(1f)) {
                when (currentScreen) {
                    Screen.HOME -> HomeScreen(apps, iconSize, showLabels) { launchingApp = it }
                    Screen.LIBRARY -> LibraryScreen(apps, searchQuery, { searchQuery = it }) { launchingApp = it }
                    Screen.SETTINGS -> SettingsScreen(
                        iconSize, { iconSize = it; prefs.edit().putFloat("icon_size", it).apply() },
                        showLabels, { showLabels = it; prefs.edit().putBoolean("show_labels", it).apply() },
                        wallpaperIndex, { wallpaperIndex = it; prefs.edit().putInt("wallpaper_index", it).apply() },
                        onBack = { currentScreen = Screen.HOME }
                    )
                }
            }

            if (currentScreen == Screen.HOME) {
                Dock(dockApps, iconSize) { 
                    if (it.name == "Settings") currentScreen = Screen.SETTINGS else launchingApp = it 
                }
            }
        }

        // Notch
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .width(160.dp)
                .height(32.dp)
                .clip(RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp))
                .background(Color.Black)
        )

        // Launch Overlay
        launchingApp?.let {
            AppLaunchOverlay(it) { launchingApp = null }
        }
    }
}

@Composable
fun StatusBar() {
    var time by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        while (true) {
            time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            delay(1000)
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(time, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Default.SignalCellularAlt, null, tint = Color.White, modifier = Modifier.size(16.dp))
            Icon(Icons.Default.Wifi, null, tint = Color.White, modifier = Modifier.size(16.dp))
            Icon(Icons.Default.BatteryFull, null, tint = Color.White, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
fun HomeScreen(apps: List<AppInfo>, iconSize: Float, showLabels: Boolean, onLaunch: (AppInfo) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        contentPadding = PaddingValues(20.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(apps) {
            AppIconItem(it, iconSize, showLabels, onLaunch)
        }
    }
}

@Composable
fun AppIconItem(app: AppInfo, size: Float, showLabels: Boolean, onClick: (AppInfo) -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick(app) }
    ) {
        Box(
            modifier = Modifier
                .size(size.dp)
                .clip(RoundedCornerShape(22))
                .background(app.color),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                app.icon,
                contentDescription = app.name,
                tint = if (app.color == Color.White) Color(0xFF007AFF) else Color.White,
                modifier = Modifier.size((size * 0.6f).dp)
            )
        }
        if (showLabels) {
            Text(
                app.name,
                color = Color.White,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 4.dp),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun Dock(apps: List<AppInfo>, iconSize: Float, onLaunch: (AppInfo) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .height(90.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(Color.White.copy(alpha = 0.2f))
            .blur(15.dp)
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(30.dp))
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            apps.forEach { app ->
                AppIconItem(app, iconSize, false, onLaunch)
            }
        }
    }
}

@Composable
fun LibraryScreen(apps: List<AppInfo>, query: String, onQueryChange: (String) -> Unit, onLaunch: (AppInfo) -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.4f))) {
        TextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text("Search Apps...", color = Color.LightGray) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .clip(RoundedCornerShape(12.dp)),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White.copy(alpha = 0.2f),
                unfocusedContainerColor = Color.White.copy(alpha = 0.2f),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            leadingIcon = { Icon(Icons.Default.Search, null, tint = Color.LightGray) }
        )

        LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            val filtered = apps.filter { it.name.contains(query, ignoreCase = true) }
            items(filtered) { app ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.1f))
                        .clickable { onLaunch(app) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(app.color),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(app.icon, null, tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(app.name, color = Color.White, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(iconSize: Float, onSizeChange: (Float) -> Unit, showLabels: Boolean, onLabelsChange: (Boolean) -> Unit, wallpaperIndex: Int, onWallpaperChange: (Int) -> Unit, onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF2F2F7)).padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 24.dp)) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ChevronLeft, null, tint = Color(0xFF007AFF)) }
            Text("Launcher Settings", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Wallpaper", color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val brushes = listOf(Color(0xFF5574f7), Color(0xFFf75555), Color(0xFF55f78d), Color(0xFF2c3e50))
                    brushes.forEachIndexed { index, color ->
                        Box(
                            modifier = Modifier
                                .size(50.dp, 75.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(color)
                                .border(if (wallpaperIndex == index) 3.dp else 0.dp, Color(0xFF007AFF), RoundedCornerShape(8.dp))
                                .clickable { onWallpaperChange(index) }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Show Icon Labels")
                    Switch(checked = showLabels, onCheckedChange = onLabelsChange)
                }
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                Text("Icon Size", color = Color.Gray, fontSize = 12.sp)
                Slider(value = iconSize, onValueChange = onSizeChange, valueRange = 45f..75f)
            }
        }
    }
}

@Composable
fun AppLaunchOverlay(app: AppInfo, onDismiss: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (visible) 1f else 1.2f, animationSpec = tween(500))
    val opacity by animateFloatAsState(if (visible) 1f else 0f, animationSpec = tween(500))

    LaunchedEffect(Unit) {
        visible = true
        delay(1500)
        visible = false
        delay(500)
        onDismiss()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .scale(scale)
            .alpha(opacity),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(22))
                    .background(app.color),
                contentAlignment = Alignment.Center
            ) {
                Icon(app.icon, null, tint = Color.White, modifier = Modifier.size(60.dp))
            }
            Spacer(Modifier.height(16.dp))
            Text(app.name, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun Modifier.alpha(alpha: Float): Modifier = this.then(
    androidx.compose.ui.draw.alpha(alpha)
)