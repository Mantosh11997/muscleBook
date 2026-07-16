package com.example.fittrack

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

class MusicFragment : Fragment() {

    private val permission: String
        get() = if (Build.VERSION.SDK_INT >= 33)
            Manifest.permission.READ_MEDIA_AUDIO
        else
            Manifest.permission.READ_EXTERNAL_STORAGE

    private val permLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> if (granted) showSongs() else showPermissionPrompt() }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_music, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        view.findViewById<MaterialButton>(R.id.btn_grant).setOnClickListener {
            permLauncher.launch(permission)
        }
        view.findViewById<ImageButton>(R.id.btn_play).setOnClickListener {
            MusicPlayer.togglePlayPause()
        }
        view.findViewById<ImageButton>(R.id.btn_next).setOnClickListener {
            MusicPlayer.next(requireContext())
        }
        view.findViewById<ImageButton>(R.id.btn_prev).setOnClickListener {
            MusicPlayer.previous(requireContext())
        }

        MusicPlayer.onStateChanged = { if (isAdded) updateControls() }

        if (ContextCompat.checkSelfPermission(requireContext(), permission)
            == PackageManager.PERMISSION_GRANTED
        ) showSongs() else showPermissionPrompt()

        updateControls()
    }

    private fun showPermissionPrompt() {
        view?.findViewById<View>(R.id.perm_group)?.visibility = View.VISIBLE
        view?.findViewById<View>(R.id.recycler_songs)?.visibility = View.GONE
    }

    private fun showSongs() {
        val v = view ?: return
        v.findViewById<View>(R.id.perm_group).visibility = View.GONE
        val recycler = v.findViewById<RecyclerView>(R.id.recycler_songs)
        recycler.visibility = View.VISIBLE
        val songs = MusicPlayer.loadSongs(requireContext())
        v.findViewById<TextView>(R.id.text_no_songs).visibility =
            if (songs.isEmpty()) View.VISIBLE else View.GONE
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = SongAdapter(songs) { index ->
            MusicPlayer.play(requireContext(), index)
        }
    }

    private fun updateControls() {
        val v = view ?: return
        val song = MusicPlayer.currentSong
        v.findViewById<TextView>(R.id.now_playing).text =
            song?.let { "${it.title} — ${it.artist}" } ?: getString(R.string.nothing_playing)
        v.findViewById<ImageButton>(R.id.btn_play).setImageResource(
            if (MusicPlayer.isPlaying) android.R.drawable.ic_media_pause
            else android.R.drawable.ic_media_play
        )
    }

    override fun onDestroyView() {
        MusicPlayer.onStateChanged = null
        super.onDestroyView()
    }
}
