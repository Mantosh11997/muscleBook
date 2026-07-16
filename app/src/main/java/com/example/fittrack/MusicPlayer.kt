package com.example.fittrack

import android.content.ContentUris
import android.content.Context
import android.media.MediaPlayer
import android.provider.MediaStore

/**
 * Simple app-wide player so music keeps playing while you log workouts
 * or browse charts. Lives as long as the app process.
 */
object MusicPlayer {

    var songs: List<Song> = emptyList()
        private set
    var currentIndex: Int = -1
        private set
    var onStateChanged: (() -> Unit)? = null

    private var player: MediaPlayer? = null

    val currentSong: Song? get() = songs.getOrNull(currentIndex)
    val isPlaying: Boolean
        get() = try {
            player?.isPlaying == true
        } catch (e: IllegalStateException) {
            false
        }

    fun loadSongs(ctx: Context): List<Song> {
        val list = mutableListOf<Song>()
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.DURATION
        )
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        ctx.contentResolver.query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            projection, selection, null,
            "${MediaStore.Audio.Media.TITLE} ASC"
        )?.use { c ->
            val idCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val durCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            while (c.moveToNext()) {
                val id = c.getLong(idCol)
                list.add(
                    Song(
                        id = id,
                        title = c.getString(titleCol) ?: "Unknown",
                        artist = c.getString(artistCol) ?: "Unknown artist",
                        durationMs = c.getLong(durCol),
                        uri = ContentUris.withAppendedId(
                            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id
                        )
                    )
                )
            }
        }
        songs = list
        return list
    }

    fun play(ctx: Context, index: Int) {
        if (index !in songs.indices) return
        release()
        currentIndex = index
        val appCtx = ctx.applicationContext
        player = MediaPlayer().apply {
            setDataSource(appCtx, songs[index].uri)
            setOnPreparedListener {
                it.start()
                onStateChanged?.invoke()
            }
            setOnCompletionListener { next(appCtx) }
            prepareAsync()
        }
        onStateChanged?.invoke()
    }

    fun togglePlayPause() {
        val p = player ?: return
        try {
            if (p.isPlaying) p.pause() else p.start()
        } catch (e: IllegalStateException) {
            // Player not prepared yet; ignore the tap
        }
        onStateChanged?.invoke()
    }

    fun next(ctx: Context) {
        if (songs.isEmpty()) return
        play(ctx, (currentIndex + 1) % songs.size)
    }

    fun previous(ctx: Context) {
        if (songs.isEmpty()) return
        play(ctx, if (currentIndex <= 0) songs.size - 1 else currentIndex - 1)
    }

    fun release() {
        player?.release()
        player = null
    }
}
