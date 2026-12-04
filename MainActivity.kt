package com.example.xcplayer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.xcplayer.data.api.XtreamRepository
import com.example.xcplayer.data.model.AppSettings
import com.example.xcplayer.data.model.XtreamCredentials
import com.example.xcplayer.ui.home.HomeScreen
import com.example.xcplayer.ui.live.LiveTvScreen
import com.example.xcplayer.ui.settings.SettingsScreen
import com.example.xcplayer.ui.theme.*
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            XcPlayerApp()
        }
    }
}

@Composable
fun XcPlayerApp() {
    var credentials by remember { mutableStateOf<XtreamCredentials?>(null) }
    var currentScreen by remember { mutableStateOf("LOGIN") } // LOGIN, HOME, LIVE, CATCHUP, SETTINGS
    var settings by remember { mutableStateOf(AppSettings()) }

    val repository = remember(credentials) {
        credentials?.let { XtreamRepository(it) }
    }

    when (currentScreen) {
        "LOGIN" -> {
            LoginScreen(
                onLoginSuccess = { creds ->
                    credentials = creds
                    currentScreen = "HOME"
                }
            )
        }
        "HOME" -> {
            HomeScreen(
                playlistName = "Playlist 1",
                expireDate = "12/11/2027 13:30",
                onOpenLive = { currentScreen = "LIVE" },
                onOpenMovies = { currentScreen = "LIVE" },
                onOpenSeries = { currentScreen = "LIVE" },
                onOpenRadio = { currentScreen = "LIVE" },
                onOpenCatchup = { currentScreen = "CATCHUP" },
                onOpenSettings = { currentScreen = "SETTINGS" },
                onRefresh = { },
                onChangePlaylist = { currentScreen = "LOGIN" }
            )
        }
        "LIVE", "CATCHUP" -> {
            if (repository != null) {
                LiveTvScreen(
                    repository = repository,
                    settings = settings,
                    onlyCatchupChannels = (currentScreen == "CATCHUP"),
                    onOpenSettings = { currentScreen = "SETTINGS" },
                    onBackToHome = { currentScreen = "HOME" }
                )
            }
        }
        "SETTINGS" -> {
            SettingsScreen(
                settings = settings,
                onUpdateSettings = { settings = it },
                onClose = { currentScreen = "HOME" }
            )
        }
    }
}

@Composable
fun LoginScreen(onLoginSuccess: (XtreamCredentials) -> Unit) {
    var server by remember { mutableStateOf("http://") }
    var user by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDarkNavy)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("XC IPTV Giriş", color = AccentYellow, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = server,
            onValueChange = { server = it },
            label = { Text("Sunucu URL (http://domain:port)") },
            singleLine = true,
            modifier = Modifier.width(380.dp)
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = user,
            onValueChange = { user = it },
            label = { Text("Kullanıcı Adı") },
            singleLine = true,
            modifier = Modifier.width(380.dp)
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = pass,
            onValueChange = { pass = it },
            label = { Text("Şifre") },
            singleLine = true,
            modifier = Modifier.width(380.dp)
        )
        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                if (server.isNotBlank() && user.isNotBlank()) {
                    onLoginSuccess(XtreamCredentials(server.trim(), user.trim(), pass.trim()))
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = AccentYellow),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.width(380.dp).height(48.dp)
        ) {
            Text("Giriş Yap", color = TextDark, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}
