@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.filemanager.ui.media

import android.content.ComponentName
import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.PlaybackParameters
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.filemanager.playback.PlaybackService
import com.example.filemanager.ui.screen.FileIcon
import com.example.filemanager.ui.screen.kindLabel
import com.example.filemanager.util.AlbumArt
import com.example.filemanager.util.FileKind
import com.example.filemanager.util.MediaPlaylist
import com.example.filemanager.util.MimeTypes
import com.example.filemanager.util.ShareUtils
import com.example.filemanager.util.TimeFormat
import kotlinx.coroutines.delay
import java.io.File

@Composable
fun MediaPlayerScreen(path: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val initialFile = remember(path) { File(path) }
    val playlist = remember(path) { MediaPlaylist.around(initialFile) }
    val startIndex = remember(path) { MediaPlaylist.indexOf(playlist, initialFile) }

    val sessionToken = remember {
        SessionToken(context, ComponentName(context, PlaybackService::class.java))
    }
    val controllerFuture = remember(sessionToken) {
        MediaController.Builder(context, sessionToken).buildAsync()
    }
    var controller by remember { mutableStateOf<MediaController?>(null) }
    val executor = remember { ContextCompat.getMainExecutor(context) }
    val controllerListener = remember {
        Runnable { controller = runCatching { controllerFuture.get() }.getOrNull() }
    }
    DisposableEffect(controllerFuture, controllerListener, executor) {
        controllerFuture.addListener(controllerListener, executor)
        // The ExoPlayer and session live in PlaybackService; this screen only removes its connection listener.
        onDispose { MediaController.releaseFuture(controllerFuture) }
    }

    val mediaItems = remember(playlist) {
        playlist.map { file ->
            val uri = runCatching { ShareUtils.uri(context, file) }.getOrElse { Uri.fromFile(file) }
            val coverUri = AlbumArt.coverFile(file)?.let { cover ->
                runCatching { ShareUtils.uri(context, cover) }.getOrElse { Uri.fromFile(cover) }
            }
            val metadata = MediaMetadata.Builder()
                .setTitle(file.name)
                .setArtist(file.parentFile?.name)
                .setArtworkUri(coverUri)
                .build()
            MediaItem.fromUri(uri).buildUpon()
                .setMediaMetadata(metadata)
                .build()
        }
    }

    LaunchedEffect(controller, mediaItems, startIndex) {
        controller?.setMediaItems(mediaItems, startIndex, 0L)
        controller?.prepare()
    }

    var playing by remember { mutableStateOf(false) }
    var position by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }
    var currentIndex by remember { mutableIntStateOf(startIndex) }
    val speeds = remember { listOf(0.75f, 1f, 1.25f, 1.5f, 2f) }
    var speedIndex by remember { mutableIntStateOf(1) }
    var showSleepMenu by remember { mutableStateOf(false) }
    var sleepMinutes by remember { mutableIntStateOf(0) }
    var repeatMode by remember { mutableIntStateOf(Player.REPEAT_MODE_OFF) }
    var shuffleEnabled by remember { mutableStateOf(false) }

    fun toggleRepeat() {
        val player = controller ?: return
        player.repeatMode = when (player.repeatMode) {
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            Player.REPEAT_MODE_ONE -> Player.REPEAT_MODE_OFF
            else -> Player.REPEAT_MODE_ALL
        }
        repeatMode = player.repeatMode
    }

    fun toggleShuffle() {
        val player = controller ?: return
        player.shuffleModeEnabled = !player.shuffleModeEnabled
        shuffleEnabled = player.shuffleModeEnabled
    }

    LaunchedEffect(controller, speedIndex) {
        controller?.playbackParameters = PlaybackParameters(speeds[speedIndex])
    }

    LaunchedEffect(sleepMinutes, controller) {
        if (sleepMinutes > 0 && controller != null) {
            delay(sleepMinutes * 60_000L)
            controller?.pause()
            sleepMinutes = 0
        }
    }

    LaunchedEffect(controller) {
        while (controller != null) {
            delay(500)
            position = controller?.currentPosition ?: 0L
            duration = controller?.duration?.takeIf { it >= 0 } ?: 0L
            playing = controller?.isPlaying == true
            currentIndex = controller?.currentMediaItemIndex?.coerceIn(0, playlist.lastIndex) ?: startIndex
            repeatMode = controller?.repeatMode ?: Player.REPEAT_MODE_OFF
            shuffleEnabled = controller?.shuffleModeEnabled == true
        }
    }

    val currentFile = playlist.getOrElse(currentIndex) { initialFile }
    val kind = remember(currentFile.absolutePath) {
        MimeTypes.kind(currentFile.name, currentFile.isDirectory)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "بازگشت")
                    }
                },
                title = { Text(currentFile.name, maxLines = 1) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "قطعه ${currentIndex + 1} از ${playlist.size} · ${kindLabel(kind)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            if (kind == FileKind.VIDEO) {
                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                            useController = true
                        }
                    },
                    update = { view -> view.player = controller },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                )
                Spacer(Modifier.height(12.dp))
            } else {
                FileIcon(kind, Modifier.size(96.dp))
                Spacer(Modifier.height(16.dp))
                Text(
                    currentFile.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1
                )
                Spacer(Modifier.height(16.dp))
            }

            Slider(
                value = position.toFloat(),
                onValueChange = { controller?.seekTo(it.toLong()) },
                valueRange = 0f..duration.coerceAtLeast(1L).toFloat(),
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                "${TimeFormat.formatMs(position)} / ${TimeFormat.formatMs(duration)}",
                style = MaterialTheme.typography.bodySmall
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { controller?.seekToPreviousMediaItem() }) {
                    Icon(Icons.Default.FastRewind, "قبلی")
                }
                IconButton(onClick = {
                    if (playing) controller?.pause() else controller?.play()
                }) {
                    Icon(
                        if (playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "پخش / توقف",
                        modifier = Modifier.size(44.dp)
                    )
                }
                IconButton(onClick = { controller?.seekToNextMediaItem() }) {
                    Icon(Icons.Default.FastForward, "بعدی")
                }
                IconButton(onClick = { toggleRepeat() }) {
                    val icon = when (repeatMode) {
                        Player.REPEAT_MODE_ONE -> Icons.Default.RepeatOne
                        Player.REPEAT_MODE_ALL -> Icons.Default.Repeat
                        else -> Icons.Default.Repeat
                    }
                    Icon(
                        icon,
                        contentDescription = "حالت تکرار",
                        tint = if (repeatMode == Player.REPEAT_MODE_OFF)
                            MaterialTheme.colorScheme.onSurfaceVariant
                        else MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = { toggleShuffle() }) {
                    Icon(
                        Icons.Default.Shuffle,
                        contentDescription = "پخش تصادفی",
                        tint = if (shuffleEnabled) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(onClick = { speedIndex = (speedIndex + 1) % speeds.size }) {
                    Text("×${speeds[speedIndex]}")
                }
                Box {
                    IconButton(onClick = { showSleepMenu = true }) {
                        Icon(Icons.Default.Timer, "زمان‌بند خواب")
                    }
                    DropdownMenu(
                        expanded = showSleepMenu,
                        onDismissRequest = { showSleepMenu = false }
                    ) {
                        listOf(0 to "خاموش", 15 to "۱۵ دقیقه", 30 to "۳۰ دقیقه", 45 to "۴۵ دقیقه", 60 to "۶۰ دقیقه")
                            .forEach { (minutes, label) ->
                                DropdownMenuItem(
                                    text = { Text(label) },
                                    onClick = {
                                        sleepMinutes = minutes
                                        showSleepMenu = false
                                    }
                                )
                            }
                    }
                }
            }
            if (sleepMinutes > 0) {
                Text(
                    "خودکار توقف پس از $sleepMinutes دقیقه",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "حجم: ${MimeTypes.humanSize(currentFile.length())} · پخش صوت در پس‌زمینه فعال است",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
