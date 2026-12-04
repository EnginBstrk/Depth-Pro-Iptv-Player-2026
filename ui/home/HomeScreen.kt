package com.example.xcplayer.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.xcplayer.ui.theme.*

@Composable
fun HomeScreen(
    playlistName: String = "Playlist 1",
    expireDate: String = "12/11/2027 13:30",
    onNavigateLive: () -> Unit,
    onNavigateMovies: () -> Unit,
    onNavigateSeries: () -> Unit,
    onNavigateRadio: () -> Unit,
    onNavigateSettings: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BgDarkNavy, PanelBlue)))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Üst Başlık ve Playlist Bilgisi
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("XC Player", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = TextWhite)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Geçerli çalma listesi: $playlistName", color = TextWhite, fontSize = 16.sp)
            Text("Aktif  •  Bu tarihte sona eriyor: $expireDate", color = AccentYellow, fontSize = 14.sp)
        }

        // 4 Ana Kart (Canlı TV, Filmler, Diziler, Radyolar)
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            MenuCard("Canlı TV", "Yerel Erişim", Modifier.weight(1f), onNavigateLive)
            MenuCard("Filmler", "Yerel Erişim", Modifier.weight(1f), onNavigateMovies)
            MenuCard("Diziler", "Yerel Erişim", Modifier.weight(1f), onNavigateSeries)
            MenuCard("Radyolar", "", Modifier.weight(1f), onNavigateRadio)
        }

        // Alt Kontrol Butonları (Yenile, Çalma Listesi, Dil, Ayarlar)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BottomActionButton("Yenile") { }
            BottomActionButton("Çalma Listesini Değiştir") { }
            BottomActionButton("Dil (TR)") { }
            BottomActionButton("Ayarlar", onNavigateSettings)
        }
    }
}

@Composable
fun MenuCard(title: String, subtitle: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    var isFocused by remember { mutableStateOf(false) }
    val borderColor = if (isFocused) AccentYellow else Color.White.copy(alpha = 0.3f)

    Column(
        modifier = modifier
            .height(180.dp)
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable { onClick() }
            .background(if (isFocused) PanelBlueLight else PanelBlue, RoundedCornerShape(12.dp))
            .border(if (isFocused) 3.dp else 1.dp, borderColor, RoundedCornerShape(12.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextWhite)
        if (subtitle.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .background(AccentYellow, RoundedCornerShape(6.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(subtitle, fontSize = 11.sp, color = Color.Black, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun BottomActionButton(label: String, onClick: () -> Unit) {
    var isFocused by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable { onClick() }
            .background(if (isFocused) AccentYellow else PanelBlueLight, RoundedCornerShape(8.dp))
            .padding(horizontal = 18.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            color = if (isFocused) Color.Black else TextWhite,
            fontWeight = FontWeight.Medium
        )
    }
}
