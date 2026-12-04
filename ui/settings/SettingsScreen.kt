import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.xcplayer.data.model.AppSettings
import com.example.xcplayer.ui.theme.*

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onUpdateSettings: (AppSettings) -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDarkNavy)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Başlık
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Settings, contentDescription = null, tint = AccentYellow, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(10.dp))
            Text("Ayarlar", color = TextWhite, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(8.dp))

        // 1. Başlangıçta en son oynatılan kanalı oynat
        SettingToggleRow(
            title = "Başlangıçta en son oynatılan kanalı oynat",
            checked = settings.autoPlayLastChannel,
            onToggle = { onUpdateSettings(settings.copy(autoPlayLastChannel = it)) }
        )

        // 2. Kategorileri sırala
        SettingActionRow(
            title = "Kategorileri sırala",
            valueText = settings.sortCategories,
            onClick = {
                val next = if (settings.sortCategories == "Default") "A-Z" else "Default"
                onUpdateSettings(settings.copy(sortCategories = next))
            }
        )

        // 3. İçerik listesini sırala
        SettingActionRow(
            title = "İçerik listesini sırala",
            valueText = settings.sortContent,
            onClick = {
                val next = if (settings.sortContent == "Default") "A-Z" else "Default"
                onUpdateSettings(settings.copy(sortContent = next))
            }
        )

        // 4. Kategorileri Gizle/Göster
        SettingActionRow(
            title = "Kategorileri Gizle/Göster",
            valueText = "${settings.hiddenCategories.size} Categories Hided",
            onClick = { /* Kategori seçim diyaloğu açılır */ }
        )

        // 5. Kategorileri Sabitle
        SettingActionRow(
            title = "Kategorileri Sabitle",
            valueText = "${settings.pinnedCategories.size} Categories Pined",
            onClick = { /* Sabitleme diyaloğu açılır */ }
        )

        // 6. Seçili kategori içinde ara
        SettingToggleRow(
            title = "Seçili kategori içinde ara",
            checked = settings.searchInSelectedCategory,
            onToggle = { onUpdateSettings(settings.copy(searchInSelectedCategory = it)) }
        )

        // 7. MAC adresinizi kilitleyin
        SettingToggleRow(
            title = "MAC adresinizi kilitleyin",
            checked = settings.lockMacAddress,
            onToggle = { onUpdateSettings(settings.copy(lockMacAddress = it)) }
        )

        // 8. EPG saat farkı (- 0 h +)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(PanelBlueLight, RoundedCornerShape(8.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("EPG saat farkı", color = TextWhite, fontSize = 16.sp)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SmallStepButton("-") { onUpdateSettings(settings.copy(epgOffsetHours = settings.epgOffsetHours - 1)) }
                Box(
                    modifier = Modifier
                        .background(AccentYellow, RoundedCornerShape(6.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text("${settings.epgOffsetHours} h", color = TextDark, fontWeight = FontWeight.Bold)
                }
                SmallStepButton("+") { onUpdateSettings(settings.copy(epgOffsetHours = settings.epgOffsetHours + 1)) }
            }
        }

        // 9. Boşta içerik ekranı göster
        SettingToggleRow(
            title = "Boşta içerik ekranı göster",
            checked = settings.showEmptyContentScreen,
            onToggle = { onUpdateSettings(settings.copy(showEmptyContentScreen = it)) }
        )

        Spacer(Modifier.height(12.dp))

        // Kapat Butonu
        var closeFocused by remember { mutableStateOf(false) }
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .width(240.dp)
                .onFocusChanged { closeFocused = it.isFocused }
                .focusable()
                .clickable { onClose() }
                .background(if (closeFocused) AccentYellow else PanelBlue, RoundedCornerShape(8.dp))
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("Kapat", color = if (closeFocused) TextDark else TextWhite, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SettingToggleRow(title: String, checked: Boolean, onToggle: (Boolean) -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable { onToggle(!checked) }
            .background(if (focused) AccentYellow else PanelBlueLight, RoundedCornerShape(8.dp))
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, color = if (focused) TextDark else TextWhite, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        Switch(checked = checked, onCheckedChange = onToggle)
    }
}

@Composable
private fun SettingActionRow(title: String, valueText: String, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable { onClick() }
            .background(if (focused) PanelBlue else PanelBlueLight, RoundedCornerShape(8.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, color = TextWhite, fontSize = 16.sp)
        Box(
            modifier = Modifier
                .background(AccentYellow, RoundedCornerShape(6.dp))
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Text(valueText, color = TextDark, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}

@Composable
private fun SmallStepButton(symbol: String, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .size(32.dp)
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable { onClick() }
            .background(if (focused) AccentYellow else PanelBlue, RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(symbol, color = if (focused) TextDark else TextWhite, fontWeight = FontWeight.Bold, fontSize = 18.sp)
    }
}
