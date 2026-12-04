package com.example.xcplayer.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.xcplayer.ui.theme.*

@Composable
fun HomeScreen(
    playlistName: String,
    expireDate: String,
    onOpenLive: () -> Unit,
    onOpenMovies: () -> Unit,
    onOpenSeries: () -> Unit,
    onOpenRadio: () -> Unit,
    onOpenCatchup: () -> Unit,
    onOpenSettings: () -> Unit,
    onRefresh: () -> Unit,
    onChangePlaylist: () -> Unit
) {
    val firstCardFocus = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        firstCardFocus.requestFocus()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BgDarkNavy, PanelBlue)))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Üst Logo ve Abonelik Bilgisi
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Whatshot, contentDescription = null, tint = AccentYellow, modifier = Modifier.size(36.dp))
                Spacer(Modifier.width(8.dp))
                Text("XC Player", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = TextWhite)
            }
            Spacer(Modifier.height(6.dp))
            Text("Geçerli çalma listesi: $playlistName", color = TextWhite, fontSize = 15.sp)
            Text("Aktif  •  Bu tarihte sona eriyor: $expireDate", color = AccentYellow, fontSize = 13.sp)
        }

        // 4 Ana Kategori Kartı
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            MainTileCard("Canlı TV", "Yerel Erişim", Icons.Default.LiveTv, Modifier.weight(1f).focusRequester(firstCardFocus), onOpenLive)
            MainTileCard("Filmler", "Yerel Erişim", Icons.Default.Movie, Modifier.weight(1f), onOpenMovies)
            MainTileCard("Diziler", "Yerel Erişim", Icons.Default.VideoLibrary, Modifier.weight(1f), onOpenSeries)
            MainTileCard("Radyolar", "", Icons.Default.Radio, Modifier.weight(1f), onOpenRadio)
        }

        // Alt Kontrol Barı (Yenile, Çalma Listesi, Dil, Tekrar İzle TV / Catch-Up, Ayarlar)
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomPillButton("Yenile", onRefresh)
            BottomPillButton("Çalma Listesini Değiştir", onChangePlaylist)
            BottomPillButton("Dil (TR)") { }
            BottomPillButton("Tekrar İzle TV", onOpenCatchup, highlight = true)
            BottomIconButton(Icons.Default.Settings, onOpenSettings)
        }
    }
}

@Composable
fun MainTileCard(
    title: String,
    badge: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .height(175.dp)
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable { onClick() }
            .background(if (focused) PanelBlueLight else PanelBlue, RoundedCornerShape(14.dp))
            .border(if (focused) 3.dp else 1.dp, if (focused) AccentYellow else Color.White.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = title, tint = TextWhite, modifier = Modifier.size(54.dp))
        Spacer(Modifier.height(12.dp))
        Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextWhite)
        if (badge.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .background(AccentYellow, RoundedCornerShape(6.dp))
                    .padding(horizontal = 12.dp, vertical = 3.dp)
            ) {
                Text(badge, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextDark)
            }
        }
    }
}

@Composable
fun BottomPillButton(text: String, onClick: () -> Unit, highlight: Boolean = false) {
    var focused by remember { mutableStateOf(false) }
    val bg = when {
        focused -> AccentYellow
        highlight -> CatchupGreen
        else -> PanelBlueLight
    }
    Box(
        modifier = Modifier
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable { onClick() }
            .background(bg, RoundedCornerShape(8.dp))
            .border(if (focused) 2.dp else 0.dp, Color.White, RoundedCornerShape(8.dp))
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(text, color = if (focused) TextDark else TextWhite, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
    }
}

@Composable
fun BottomIconButton(icon: ImageVector, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .size(40.dp)
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable { onClick() }
            .background(if (focused) AccentYellow else PanelBlueLight, RoundedCornerShape(20.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = if (focused) TextDark else TextWhite, modifier = Modifier.size(20.dp))
    }
}
