package com.example.xcplayer.data.local

import android.content.Context
import com.example.xcplayer.data.model.AppSettings
import com.example.xcplayer.data.model.XtreamCredentials
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class PrefsManager(context: Context) {
    private val prefs = context.getSharedPreferences("xc_player_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    // 1. Xtream Giriş Bilgilerini Kaydet / Oku
    fun saveCredentials(creds: XtreamCredentials) {
        prefs.edit().putString("credentials", gson.toJson(creds)).apply()
    }

    fun getCredentials(): XtreamCredentials? {
        val json = prefs.getString("credentials", null) ?: return null
        return try {
            gson.fromJson(json, XtreamCredentials::class.java)
        } catch (e: Exception) {
            null
        }
    }

    fun clearCredentials() {
        prefs.edit().remove("credentials").apply()
    }

    // 2. Uygulama Ayarlarını Kaydet / Oku (1. Görseldeki tüm ayarlar)
    fun saveSettings(settings: AppSettings) {
        prefs.edit().putString("app_settings", gson.toJson(settings)).apply()
    }

    fun getSettings(): AppSettings {
        val json = prefs.getString("app_settings", null) ?: return AppSettings()
        return try {
            gson.fromJson(json, AppSettings::class.java)
        } catch (e: Exception) {
            AppSettings()
        }
    }

    // 3. Favori Kanalları Kaydet / Oku
    fun saveFavorites(favIds: Set<Int>) {
        prefs.edit().putString("favorites", gson.toJson(favIds)).apply()
    }

    fun getFavorites(): Set<Int> {
        val json = prefs.getString("favorites", null) ?: return emptySet()
        val type = object : TypeToken<Set<Int>>() {}.type
        return try {
            gson.fromJson(json, type)
        } catch (e: Exception) {
            emptySet()
        }
    }

    // 4. Başlangıçta Otomatik Oynatma İçin Son Kanal ID'si
    fun saveLastChannelId(streamId: Int) {
        prefs.edit().putInt("last_channel_id", streamId).apply()
    }

    fun getLastChannelId(): Int = prefs.getInt("last_channel_id", -1)
}

