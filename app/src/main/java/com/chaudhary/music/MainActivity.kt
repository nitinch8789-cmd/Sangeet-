package com.chaudhary.music

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import coil.compose.AsyncImage
import com.google.common.util.concurrent.ListenableFuture

private val Ink = Color(0xFF071B1A)
private val Glass = Color(0xB8183431)
private val Accent = Color(0xFFB9F36A)
private val Aqua = Color(0xFF67D8C5)

data class Song(val id: Long, val title: String, val artist: String, val album: String, val uri: Uri, val art: Uri?, val duration: Long)

class MainActivity : ComponentActivity() {
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController by mutableStateOf<MediaController?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val token = SessionToken(this, ComponentName(this, PlaybackService::class.java))
        controllerFuture = MediaController.Builder(this, token).buildAsync()
        controllerFuture?.addListener({
            try { mediaController = controllerFuture?.get() } catch (_: Exception) { }
        }, ContextCompat.getMainExecutor(this))
        setContent { SangeetApp(mediaController) }
    }

    override fun onDestroy() {
        controllerFuture?.let { MediaController.releaseFuture(it) }
        super.onDestroy()
    }
}

@Composable
private fun SangeetApp(controller: MediaController?) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var songs by remember { mutableStateOf(emptyList<Song>()) }
    var query by remember { mutableStateOf("") }
    var permission by remember { mutableStateOf(hasAudioPermission(context)) }
    var refresh by remember { mutableIntStateOf(0) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        permission = it
        if (it) songs = readSongs(context)
    }

    LaunchedEffect(Unit) {
        if (permission) songs = readSongs(context)
        else permissionLauncher.launch(audioPermission())
    }
    DisposableEffect(controller) {
        if (controller == null) onDispose { }
        else {
            val listener = object : Player.Listener {
                override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) { refresh++ }
                override fun onIsPlayingChanged(isPlaying: Boolean) { refresh++ }
            }
            controller.addListener(listener)
            onDispose { controller.removeListener(listener) }
        }
    }

    val current = controller?.currentMediaItem
    val currentTitle = current?.mediaMetadata?.title?.toString() ?: "Choose a song"
    val currentArtist = current?.mediaMetadata?.artist?.toString() ?: "Your music, your mood"
    val filtered = songs.filter { it.title.contains(query, true) || it.artist.contains(query, true) || it.album.contains(query, true) }

    MaterialTheme(colorScheme = darkColorScheme(primary = Accent, secondary = Aqua, background = Ink, surface = Color(0xFF102B28))) {
        Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF06131F), Color(0xFF123B43), Color(0xFF171D3A), Ink)))) {
            Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 18.dp)) {
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(48.dp).clip(RoundedCornerShape(16.dp)).background(Brush.linearGradient(listOf(Accent, Aqua))).border(1.dp, Color.White.copy(.65f), RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.GraphicEq, null, tint = Ink, modifier = Modifier.size(30.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Sangeet", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        Text("Meri Pasand Ke Gaane", color = Aqua, style = MaterialTheme.typography.labelMedium, letterSpacing = .5.sp)
                    }
                    IconButton(onClick = { songs = readSongs(context) }) { Icon(Icons.Default.Refresh, "Refresh library", tint = Color.White) }
                }
                Spacer(Modifier.height(24.dp))
                Text("YOUR LIBRARY", color = Accent, style = MaterialTheme.typography.labelMedium, letterSpacing = 2.sp)
                Text("${filtered.size} tracks", color = Color.White.copy(.7f), style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search songs, artists or albums") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    singleLine = true, shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Accent, unfocusedBorderColor = Color.White.copy(.2f),
                        focusedContainerColor = Color.White.copy(.10f), unfocusedContainerColor = Color.White.copy(.06f),
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                        focusedLeadingIconColor = Aqua, unfocusedLeadingIconColor = Aqua
                    )
                )
                Spacer(Modifier.height(14.dp))
                if (!permission) {
                    EmptyGlass("Audio permission needed", "Allow access to show music stored on this phone.") {
                        permissionLauncher.launch(audioPermission())
                    }
                } else if (filtered.isEmpty()) {
                    EmptyGlass("No songs found", "Add music to your phone or refresh the library.") { songs = readSongs(context) }
                } else {
                    LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(filtered, key = { it.id }) { song ->
                            SongCard(song, isPlaying = current?.mediaId == song.id.toString() && controller?.isPlaying == true) {
                                playSongs(controller, songs, song)
                            }
                        }
                    }
                }
                if (controller?.currentMediaItem != null) {
                    MiniGlassPlayer(currentTitle, currentArtist, controller, refresh)
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
private fun SongCard(song: Song, isPlaying: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(listOf(Color.White.copy(.17f), Color.White.copy(.06f), Color(0x2220BDA7))))
            .border(1.dp, Brush.linearGradient(listOf(Color.White.copy(.42f), Aqua.copy(.24f), Color.White.copy(.08f))), RoundedCornerShape(22.dp))
            .clickable(onClick = onClick).padding(11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(56.dp).clip(RoundedCornerShape(16.dp)).background(Brush.linearGradient(listOf(Color(0xFF1F7868), Accent))), contentAlignment = Alignment.Center) {
            if (song.art != null) AsyncImage(song.art, null, modifier = Modifier.fillMaxSize())
            else Icon(Icons.Default.MusicNote, null, tint = Color.White, modifier = Modifier.size(28.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(song.title, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("${song.artist} • ${song.album}", color = Color.White.copy(.68f), style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(if (isPlaying) Icons.Default.GraphicEq else Icons.Default.PlayCircle, null, tint = if (isPlaying) Accent else Aqua, modifier = Modifier.size(28.dp))
    }
}

@Composable
private fun MiniGlassPlayer(title: String, artist: String, controller: MediaController, refresh: Int) {
    val playing = controller.isPlaying
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(25.dp))
            .background(Brush.linearGradient(listOf(Color(0xCCFFFFFF).copy(.14f), Color(0xB0208175), Color(0xA80B2829))))
            .border(1.dp, Brush.linearGradient(listOf(Color.White.copy(.48f), Accent.copy(.55f), Aqua.copy(.22f))), RoundedCornerShape(25.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.Album, null, tint = Accent, modifier = Modifier.size(30.dp))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(artist, color = Color.White.copy(.7f), style = MaterialTheme.typography.labelSmall, maxLines = 1)
        }
        IconButton(onClick = { controller.seekToPreviousMediaItem() }) { Icon(Icons.Default.SkipPrevious, "Previous", tint = Color.White) }
        IconButton(onClick = { if (playing) controller.pause() else controller.play() }) {
            Icon(if (playing) Icons.Default.PauseCircleFilled else Icons.Default.PlayCircleFilled, "Play or pause", tint = Accent, modifier = Modifier.size(34.dp))
        }
        IconButton(onClick = { controller.seekToNextMediaItem() }) { Icon(Icons.Default.SkipNext, "Next", tint = Color.White) }
    }
}

@Composable
private fun EmptyGlass(title: String, message: String, action: () -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
        .background(Glass).border(1.dp, Color.White.copy(.22f), RoundedCornerShape(24.dp)).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.LibraryMusic, null, tint = Aqua, modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(10.dp))
        Text(title, color = Color.White, fontWeight = FontWeight.Bold)
        Text(message, color = Color.White.copy(.7f), style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(12.dp))
        Button(onClick = action) { Text("Try again") }
    }
}

private fun audioPermission(): String =
    if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE

private fun hasAudioPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, audioPermission()) == PackageManager.PERMISSION_GRANTED

private fun readSongs(context: Context): List<Song> {
    val result = mutableListOf<Song>()
    val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
    val columns = arrayOf(MediaStore.Audio.Media._ID, MediaStore.Audio.Media.TITLE, MediaStore.Audio.Media.ARTIST,
        MediaStore.Audio.Media.ALBUM, MediaStore.Audio.Media.DURATION, MediaStore.Audio.Media.ALBUM_ID)
    val cursor: Cursor? = context.contentResolver.query(collection, columns, "${MediaStore.Audio.Media.IS_MUSIC} != 0", null,
        "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC")
    cursor?.use {
        val idCol = it.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
        val titleCol = it.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
        val artistCol = it.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
        val albumCol = it.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
        val durationCol = it.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
        val albumIdCol = it.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
        while (it.moveToNext()) {
            val id = it.getLong(idCol)
            val uri = Uri.withAppendedPath(collection, id.toString())
            val art = Uri.parse("content://media/external/audio/albumart/${it.getLong(albumIdCol)}")
            result += Song(id, it.getString(titleCol) ?: "Unknown title", it.getString(artistCol) ?: "Unknown artist",
                it.getString(albumCol) ?: "Unknown album", uri, art, it.getLong(durationCol))
        }
    }
    return result
}

private fun playSongs(controller: MediaController?, songs: List<Song>, selected: Song) {
    if (controller == null) return
    val mediaItems = songs.map { song ->
        MediaItem.Builder().setUri(song.uri).setMediaId(song.id.toString())
            .setMediaMetadata(MediaMetadata.Builder().setTitle(song.title).setArtist(song.artist)
                .setAlbumTitle(song.album).setArtworkUri(song.art).build()).build()
    }
    controller.setMediaItems(mediaItems, songs.indexOfFirst { it.id == selected.id }.coerceAtLeast(0), 0L)
    controller.prepare()
    controller.play()
}
