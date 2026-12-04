package com.example.xcplayer.ui.live

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.xcplayer.data.api.XtreamRepository
import com.example.xcplayer.data.model.*
import com.example.xcplayer.ui.components.ExoPlayerView
import com.example.xcplayer.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun LiveTvScreen(
    repository: XtreamRepository,
    settings: AppSettings,
    onlyCatchupChannels: Boolean = false,
    onOpenSettings: () -> Unit,
    onBackToHome: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var categories by remember { mutableStateOf<List<CategoryDto>>(emptyList()) }
    var allStreams by remember { mutableStateOf<List<StreamDto>>(emptyList()) }
    var selectedCategory by remember { mutableStateOf<CategoryDto?>(null) }
    var selectedStream by remember { mutableStateOf<StreamDto?>(null) }
    var currentPlayUrl by remember { mutableStateOf("") }
    var activeProgramTitle by remember { mutableStateOf("Canlı Yayın") }
    var epgList by remember { mutableStateOf<List<EpgItem>>(emptyList()) }
    var favoriteIds by remember { mutableStateOf<Set<Int>>(emptySet()) }

    var isFullscreen by remember { mutableStateOf(false) }
    var showCategoryColumn by remember { mutableStateOf(true) }
    var searchQuery by remember { mutableStateOf("") }
    var showSearchBar by remember { mutableStateOf(false) }

    // Xiaomi Kumanda Geri (Back) Tuşu Yönetimi
    BackHandler {
        if (isFullscreen) {
            isFullscreen = false
        } else {
            onBackToHome()
        }
    }

    // Kategorileri ve Kanalları Yükle
    LaunchedEffect(Unit) {
        try {
            val cats = repository.api.getCategories(
                repository.api.toString(), "", "get_live_categories"
            )
            // Not: Repository üzerinden creds ile çağrılacak şekilde MainActivity'den geçirilir
        } catch (_: Exception) { }
    }

    // Tam Ekran Modu
    if (isFullscreen && currentPlayUrl.isNotBlank()) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            ExoPlayerView(streamUrl = currentPlayUrl, isFullscreen = true, modifier = Modifier.fillMaxSize())
            Text(
                text = "${selectedStream?.name ?: ""} - $activeProgramTitle",
                color = AccentYellow,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
                    .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
        return
    }

    // Filtrelenmiş Kanal Listesi
    val displayedStreams = remember(allStreams, selectedCategory, searchQuery, favoriteIds, onlyCatchupChannels) {
        allStreams.filter { stream ->
            val matchCat = when (selectedCategory?.categoryId) {
                null, "ALL" -> true
                "FAV" -> favoriteIds.contains(stream.streamId)
                else -> stream.categoryId == selectedCategory?.categoryId
            }
            val matchCatchup = if (onlyCatchupChannels) (stream.tvArchive == 1) else true
            val matchSearch = if (searchQuery.isBlank()) true else stream.name.contains(searchQuery, ignoreCase = true)
            matchCat && matchCatchup && matchSearch
        }
    }

    Row(modifier = Modifier.fillMaxSize().background(BgDarkNavy)) {
        // 1. EN SOL DİKEY İKON ÇUBUĞU (Görsel 2 & 3'teki gri-beyaz sol bar)
        Column(
            modifier = Modifier
                .width(52.dp)
                .fillMaxHeight()
                .background(SidebarGray)
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            SidebarIcon(Icons.Default.ViewSidebar) { showCategoryColumn = !showCategoryColumn }
            SidebarIcon(Icons.Default.Fullscreen) { if (currentPlayUrl.isNotBlank()) isFullscreen = true }
            SidebarIcon(Icons.Default.Favorite) {
                selectedCategory = CategoryDto("FAV", "Favori Listesi")
            }
            SidebarIcon(Icons.Default.Search) { showSearchBar = !showSearchBar }
            SidebarIcon(Icons.Default.Settings) { onOpenSettings() }
            SidebarIcon(Icons.Default.History) {
                // Sadece Catch-Up destekli kanalları göster
                selectedCategory = CategoryDto("ALL", "Tekrar İzle (Catch-Up)")
            }
            SidebarIcon(Icons.Default.ExitToApp) { onBackToHome() }
        }

        // 2. KATEGORİLER SÜTUNU
        if (showCategoryColumn) {
            Column(
                modifier = Modifier
                    .weight(0.24f)
                    .fillMaxHeight()
                    .background(PanelBlue)
                    .padding(8.dp)
            ) {
                val fullCategories = listOf(
                    CategoryDto("FAV", "Favori Listesi"),
                    CategoryDto("ALL", "Tüm Kanallar")
                ) + categories.filterNot { settings.hiddenCategories.contains(it.categoryId) }

                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(fullCategories) { cat ->
                        val isSelected = selectedCategory?.categoryId == cat.categoryId
                        var isFocused by remember { mutableStateOf(false) }
                        val count = when (cat.categoryId) {
                            "FAV" -> favoriteIds.size
                            "ALL" -> allStreams.size
                            else -> allStreams.count { it.categoryId == cat.categoryId }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .onFocusChanged { isFocused = it.isFocused }
                                .focusable()
                                .clickable { selectedCategory = cat }
                                .background(
                                    if (isSelected || isFocused) AccentYellow else PanelBlueLight,
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = cat.categoryName,
                                color = if (isSelected || isFocused) TextDark else TextWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Toplam: $count",
                                color = if (isSelected || isFocused) TextDark.copy(alpha = 0.8f) else Color.LightGray,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }

        // 3. KANAL LİSTESİ SÜTUNU
        Column(
            modifier = Modifier
                .weight(0.36f)
                .fillMaxHeight()
                .background(BgDarkNavy)
                .padding(8.dp)
        ) {
            if (showSearchBar) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Kanal ara...", color = Color.LightGray, fontSize = 13.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                )
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                itemsIndexed(displayedStreams) { index, stream ->
                    val isSelected = selectedStream?.streamId == stream.streamId
                    var isFocused by remember { mutableStateOf(false) }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { isFocused = it.isFocused }
                            .focusable()
                            .clickable {
                                if (selectedStream?.streamId == stream.streamId) {
                                    // İkinci kez OK tuşuna basınca Tam Ekran
                                    isFullscreen = true
                                } else {
                                    selectedStream = stream
                                    currentPlayUrl = repository.buildLiveUrl(stream.streamId)
