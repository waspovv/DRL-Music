package com.drl.music.data

import android.content.Context
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject

data class UserProfile(val username: String, val email: String)
data class UserPlaylist(val name: String, val trackIds: List<Long>)
data class CommunitySnippet(val title: String, val author: String, val audioUri: String)

class DrlStorage(context: Context) {
    private val prefs = context.getSharedPreferences("drl_music_vault", Context.MODE_PRIVATE)

    fun saveUser(username: String, email: String) {
        prefs.edit().putString("user_name", username).putString("user_email", email).apply()
    }

    fun getUser(): UserProfile? {
        val name = prefs.getString("user_name", null) ?: return null
        val email = prefs.getString("user_email", "") ?: ""
        return UserProfile(name, email)
    }

    fun logout() {
        prefs.edit().remove("user_name").remove("user_email").apply()
    }
    fun getPlaylists(): List<UserPlaylist> {
        val raw = prefs.getString("playlists_json", "[]") ?: "[]"
        val arr = JSONArray(raw)
        return List(arr.length()) { i ->
            val obj = arr.getJSONObject(i)
            val idsArr = obj.getJSONArray("ids")
            UserPlaylist(obj.getString("name"), List(idsArr.length()) { j -> idsArr.getLong(j) })
        }
    }

    fun createPlaylist(name: String, trackIds: List<Long>) {
        val list = getPlaylists().toMutableList()
        list.add(UserPlaylist(name, trackIds))
        val arr = JSONArray()
        list.forEach { pl ->
            arr.put(JSONObject().put("name", pl.name).put("ids", JSONArray(pl.trackIds)))
        }
        prefs.edit().putString("playlists_json", arr.toString()).apply()
    }

    fun getSnippets(): List<CommunitySnippet> {
        val raw = prefs.getString("snippets_json", "[]") ?: "[]"
        val arr = JSONArray(raw)
        return List(arr.length()) { i ->
            val obj = arr.getJSONObject(i)
            CommunitySnippet(obj.getString("title"), obj.getString("author"), obj.getString("uri"))
        }
    }

    fun publishSnippet(title: String, author: String, uri: Uri) {
        val list = getSnippets().toMutableList()
        list.add(0, CommunitySnippet(title, author, uri.toString()))
        val arr = JSONArray()
        list.forEach { s ->
            arr.put(JSONObject().put("title", s.title).put("author", s.author).put("uri", s.audioUri))
        }
        prefs.edit().putString("snippets_json", arr.toString()).apply()
    }
}
