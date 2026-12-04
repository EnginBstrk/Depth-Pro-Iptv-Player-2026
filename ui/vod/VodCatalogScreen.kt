package com.example.xcplayer.ui.vod

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.xcplayer.data.model.CategoryDto
import com.example.xcplayer.data.model.VodStreamDto
import com.example.xcplayer.ui.components.ExoPlayerView
import com.example.xcplayer.ui.theme.*

@Composable
fun VodCatalogScreen(
    title: String, // "Filmler" veya "Diziler"
    categories: List<CategoryDto>,
    items: List<VodStreamDto>,
    buildStreamUrl: (VodStreamDto) -> String,
    onBack: () -> Unit
) {
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    var playingUrl by remember { mutableStateOf<String?>(null) }

    BackHandler {
        if (playingUrl != null) {
            playingUrl = null
        } else {
            onBack()
        }
    }

    // Tam Ekran Film/Dizi Oynatıcı
    if (playingUrl != null) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            ExoPlayerView(streamUrl = playingUrl!!, isFullscreen = true, modifier = Modifier.fillMaxSize())
        }
        return
    }

    val filteredItems = remember(items, selectedCategoryId) {
        if (selectedCategoryId == null) items
        else items.filter { it.categoryId == selectedCategoryId }
    }

    Row(modifier = Modifier.fillMaxSize().background(BgDarkNavy).padding(12.dp)) {
        // Sol Kategori Listesi
        Column(
            modifier = Modifier
                .weight(0.25f)
                .fillMaxHeight()
                .background(PanelBlue, RoundedCornerShape(10.dp))
                .padding(8.dp)
        ) {
            Text(title, color = AccentYellow, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(8.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    CategoryChip("Tümü (${items.size})", selectedCategoryId == null) { selectedCategoryId = null }
                }
                items(categories) { cat ->
                    CategoryChip(cat.categoryName, selectedCategoryId == cat.categoryId) {
                        selectedCategoryId = cat.categoryId
                    }
                }
            }
        }

        Spacer(Modifier.width(12.dp))

        // Sağ Poster Izgarası (Grid)
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 140.dp),
            modifier = Modifier.weight(0.75f).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filteredItems) { item ->
                var focused by remember { mutableStateOf(false) }
                Column(
                    modifier = Modifier
                        .onFocusChanged { focused = it.isFocused }
                        .focusable()
                        .clickable { playingUrl = buildStreamUrl(item) }
                        .background(if (focused) AccentYellow else PanelBlueLight, RoundedCornerShape(10.dp))
                        .border(if (focused) 3.dp else 0.dp, Color.White, RoundedCornerShape(10.dp))
                        .padding(6.dp)
                ) {
                    AsyncImage(
                        model = item.streamIcon,
                        contentDescription = item.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(185.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(BgDarkNavy)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = item.name,
                        color = if (focused) TextDark else TextWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryChip(name: String, selected: Boolean, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable { onClick() }
            .background(if (selected || focused) AccentYellow else PanelBlueLight, RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text = name,
            color = if (selected || focused) TextDark else TextWhite,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

