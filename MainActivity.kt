package com.venomwk.gamebooster

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.BatteryManager
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.net.Uri

private val Bg = Color(0xFF050706)
private val Panel = Color(0xFF111713)
private val Toxic = Color(0xFFB7FF35)
private val Muted = Color(0xFF9AA69C)

data class Game(val name: String, val packageName: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { VenomApp(this) }
    }
}

@Composable
fun VenomApp(activity: MainActivity) {
    var page by remember { mutableStateOf("HOME") }
    var games by remember { mutableStateOf(loadGames(activity)) }
    var selectedGame by remember { mutableStateOf<Game?>(null) }
    var dns by remember { mutableStateOf("Automatic") }
    var showDns by remember { mutableStateOf(false) }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel, primary = Toxic,
        onPrimary = Bg, onBackground = Color.White, onSurface = Color.White
    )) {
        Scaffold(
            containerColor = Bg,
            bottomBar = {
                NavigationBar(containerColor = Panel, contentColor = Toxic) {
                    listOf("HOME", "GAMES", "TOOLS", "SETTINGS").forEach { item ->
                        NavigationBarItem(
                            selected = page == item,
                            onClick = { page = item },
                            icon = {
                                Icon(
                                    when(item) {
                                        "HOME" -> Icons.Default.Dashboard
                                        "GAMES" -> Icons.Default.SportsEsports
                                        "TOOLS" -> Icons.Default.Speed
                                        else -> Icons.Default.Settings
                                    }, contentDescription = item
                                )
                            },
                            label = { Text(item, fontSize = 9.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Toxic, selectedTextColor = Toxic,
                                indicatorColor = Color(0xFF26351D),
                                unselectedIconColor = Muted, unselectedTextColor = Muted
                            )
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("VENOM", color = Toxic, fontSize = 25.sp, fontWeight = FontWeight.Black)
                    Text("WK", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Black)
                    Spacer(Modifier.weight(1f))
                    Text("SYMBIOTE ENGINE  •  v0.1", color = Muted, fontSize = 9.sp)
                }
                Spacer(Modifier.height(18.dp))
                when(page) {
                    "HOME" -> HomeScreen(activity, games.size) { page = "GAMES" }
                    "GAMES" -> GamesScreen(games, onRefresh = { games = loadGames(activity) },
                        onLaunch = { launchGame(activity, it) })
                    "TOOLS" -> ToolsScreen(dns, { showDns = true })
                    else -> SettingsScreen()
                }
            }
        }
        if (showDns) {
            AlertDialog(
                onDismissRequest = { showDns = false },
                containerColor = Panel,
                title = { Text("DNS PROFILE", color = Toxic) },
                text = {
                    Column {
                        listOf("Automatic", "Cloudflare (1.1.1.1)", "Google (8.8.8.8)", "Quad9 (9.9.9.9)").forEach {
                            Row(Modifier.fillMaxWidth().clickable { dns = it; showDns = false }.padding(10.dp)) {
                                RadioButton(selected = dns == it, onClick = { dns = it; showDns = false })
                                Text(it, Modifier.padding(top = 12.dp))
                            }
                        }
                        Text("این نسخه پروفایل انتخابی را ذخیره می‌کند؛ برای اعمال DNS خصوصی، تنظیمات Android را باز کنید.",
                            color = Muted, fontSize = 11.sp)
                    }
                },
                confirmButton = { TextButton(onClick = { showDns = false }) { Text("CLOSE", color = Toxic) } }
            )
        }
    }
}

@Composable
fun HomeScreen(activity: MainActivity, gameCount: Int, goGames: () -> Unit) {
    val battery = remember {
        val bm = activity.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).coerceIn(0, 100)
    }
    Text("PERFORMANCE OVERVIEW", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(12.dp))
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
        Column(Modifier.fillMaxWidth().padding(20.dp)) {
            Text("READY TO PLAY?", color = Muted, fontSize = 11.sp)
            Text("VENOM BOOST", color = Toxic, fontSize = 27.sp, fontWeight = FontWeight.Black)
            Text("Quick access to your gaming tools", color = Muted, fontSize = 12.sp)
            Spacer(Modifier.height(18.dp))
            Button(onClick = goGames, colors = ButtonDefaults.buttonColors(containerColor = Toxic),
                modifier = Modifier.fillMaxWidth()) {
                Text("OPEN GAME LIBRARY", color = Bg, fontWeight = FontWeight.Bold)
            }
        }
    }
    Spacer(Modifier.height(14.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        MetricCard("BATTERY", "$battery%", Modifier.weight(1f))
        MetricCard("GAMES", "$gameCount", Modifier.weight(1f))
    }
    Spacer(Modifier.height(10.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        MetricCard("FPS", "Not available", Modifier.weight(1f))
        MetricCard("CPU TEMP", "Restricted", Modifier.weight(1f))
    }
    Spacer(Modifier.height(16.dp))
    Text("QUICK NOTE", color = Toxic, fontWeight = FontWeight.Bold)
    Text("Android limits cross-app FPS, CPU temperature and graphics control. VenomWK only displays verified data and supported actions.",
        color = Muted, fontSize = 12.sp)
}

@Composable
fun MetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(15.dp)) {
            Text(label, color = Muted, fontSize = 10.sp)
            Spacer(Modifier.height(8.dp))
            Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

@Composable
fun GamesScreen(games: List<Game>, onRefresh: () -> Unit, onLaunch: (Game) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("YOUR GAMES", color = Toxic, fontWeight = FontWeight.Black, fontSize = 20.sp)
        Spacer(Modifier.weight(1f))
        TextButton(onClick = onRefresh) { Text("REFRESH", color = Toxic) }
    }
    Text("${games.size} launchable apps found", color = Muted, fontSize = 11.sp)
    Spacer(Modifier.height(10.dp))
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(games) { game ->
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp)) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.SportsEsports, null, tint = Toxic)
                    Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                        Text(game.name, fontWeight = FontWeight.Bold)
                        Text(game.packageName, color = Muted, fontSize = 9.sp)
                    }
                    TextButton(onClick = { onLaunch(game) }) { Text("PLAY", color = Toxic) }
                }
            }
        }
    }
}

@Composable
fun ToolsScreen(dns: String, openDns: () -> Unit) {
    Text("GAMING TOOLS", color = Toxic, fontWeight = FontWeight.Black, fontSize = 20.sp)
    Spacer(Modifier.height(12.dp))
    ToolCard("DNS PROFILE", dns, "Choose a DNS profile", openDns)
    ToolCard("GRAPHICS", "Android system controls", "Resolution and refresh-rate options depend on device support") {}
    ToolCard("NETWORK", "Diagnostics", "Ping and packet-loss monitoring are not yet implemented") {}
    ToolCard("THERMAL", "System status", "Battery temperature access can be added; CPU sensors vary by device") {}
}

@Composable
fun ToolCard(title: String, value: String, subtitle: String, action: () -> Unit) {
    Card(Modifier.fillMaxWidth().padding(bottom = 9.dp).clickable { action() },
        colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = Toxic, fontWeight = FontWeight.Bold)
            Text(value, color = Color.White, fontSize = 14.sp)
            Text(subtitle, color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
fun SettingsScreen() {
    Text("SETTINGS", color = Toxic, fontWeight = FontWeight.Black, fontSize = 20.sp)
    Spacer(Modifier.height(12.dp))
    Text("VenomWK v0.1.0", color = Color.White)
    Text("Dark symbiote interface", color = Muted, fontSize = 12.sp)
    Spacer(Modifier.height(12.dp))
    Text("Next milestones: per-game profiles, real network diagnostics, supported overlays, and ADB-assisted display profiles.",
        color = Muted, fontSize = 12.sp)
}

fun loadGames(context: Context): List<Game> {
    val pm = context.packageManager
    val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
    return pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
        .mapNotNull { info ->
            val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
            if (pkg == context.packageName) return@mapNotNull null
            Game(info.loadLabel(pm).toString(), pkg)
        }
        .distinctBy { it.packageName }
        .sortedBy { it.name.lowercase() }
}

fun launchGame(context: Context, game: Game) {
    val intent = context.packageManager.getLaunchIntentForPackage(game.packageName)
    intent?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    if (intent != null) context.startActivity(intent)
}
