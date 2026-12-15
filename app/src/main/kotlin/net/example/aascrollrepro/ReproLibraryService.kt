package net.example.aascrollrepro

import android.os.Bundle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.LibraryResult
import androidx.media3.session.MediaLibraryService
import androidx.media3.session.MediaLibraryService.LibraryParams
import androidx.media3.session.MediaLibraryService.MediaLibrarySession
import androidx.media3.session.MediaSession
import com.google.common.collect.ImmutableList
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture

private const val ROOT_ID = "root"
private const val ALBUMS_ID = "albums"
private const val ALBUM_COUNT = 150
private const val TRACKS_PER_ALBUM = 12
private const val SAMPLE_AUDIO_URI = "https://example.invalid/silence.mp3"

class ReproLibraryService : MediaLibraryService() {
    private var session: MediaLibrarySession? = null

    override fun onCreate() {
        super.onCreate()
        val player = ExoPlayer.Builder(this).build()
        session = MediaLibrarySession.Builder(this, player, LibraryCallback()).build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaLibrarySession? =
        session

    override fun onDestroy() {
        session?.run {
            player.release()
            release()
        }
        session = null
        super.onDestroy()
    }
}

private class LibraryCallback : MediaLibrarySession.Callback {
    override fun onGetLibraryRoot(
        session: MediaLibrarySession,
        browser: MediaSession.ControllerInfo,
        params: LibraryParams?,
    ): ListenableFuture<LibraryResult<MediaItem>> {
        val rootParams = BrowseHints.rootExtras()?.let {
            LibraryParams.Builder().setExtras(it).build()
        }
        return Futures.immediateFuture(
            LibraryResult.ofItem(folder(ROOT_ID, "Root", null), rootParams),
        )
    }

    override fun onGetItem(
        session: MediaLibrarySession,
        browser: MediaSession.ControllerInfo,
        mediaId: String,
    ): ListenableFuture<LibraryResult<MediaItem>> {
        val item = when {
            mediaId == ROOT_ID -> folder(ROOT_ID, "Root", null)
            mediaId == ALBUMS_ID -> albumsNode()
            mediaId.startsWith("album/") -> album(mediaId.removePrefix("album/").toInt())
            mediaId.startsWith("track/") -> trackFromId(mediaId)
            else -> null
        }
        return Futures.immediateFuture(
            item?.let { LibraryResult.ofItem(it, null) }
                ?: LibraryResult.ofError(LibraryResult.RESULT_ERROR_BAD_VALUE),
        )
    }

    override fun onGetChildren(
        session: MediaLibrarySession,
        browser: MediaSession.ControllerInfo,
        parentId: String,
        page: Int,
        pageSize: Int,
        params: LibraryParams?,
    ): ListenableFuture<LibraryResult<ImmutableList<MediaItem>>> {
        val children = when {
            parentId == ROOT_ID -> listOf(albumsNode())
            parentId == ALBUMS_ID -> (1..ALBUM_COUNT).map(::album)
            parentId.startsWith("album/") -> {
                val albumNumber = parentId.removePrefix("album/").toInt()
                (1..TRACKS_PER_ALBUM).map { track(albumNumber, it) }
            }
            else -> return Futures.immediateFuture(
                LibraryResult.ofError(LibraryResult.RESULT_ERROR_BAD_VALUE),
            )
        }
        return Futures.immediateFuture(LibraryResult.ofItemList(ImmutableList.copyOf(children), null))
    }

    override fun onAddMediaItems(
        mediaSession: MediaSession,
        controller: MediaSession.ControllerInfo,
        mediaItems: MutableList<MediaItem>,
    ): ListenableFuture<MutableList<MediaItem>> = Futures.immediateFuture(
        mediaItems.map { it.buildUpon().setUri(SAMPLE_AUDIO_URI).build() }.toMutableList(),
    )

    private fun albumsNode(): MediaItem = folder(ALBUMS_ID, "Albums", BrowseHints.albumsNodeExtras())

    private fun album(number: Int): MediaItem =
        folder("album/$number", "Album %03d".format(number), BrowseHints.albumExtras())
            .let { item ->
                item.buildUpon()
                    .setMediaMetadata(
                        item.mediaMetadata.buildUpon()
                            .setMediaType(MediaMetadata.MEDIA_TYPE_ALBUM)
                            .build(),
                    )
                    .build()
            }

    private fun track(albumNumber: Int, trackNumber: Int): MediaItem =
        MediaItem.Builder()
            .setMediaId("track/$albumNumber/$trackNumber")
            .setUri(SAMPLE_AUDIO_URI)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle("Track %02d".format(trackNumber))
                    .setIsBrowsable(false)
                    .setIsPlayable(true)
                    .setMediaType(MediaMetadata.MEDIA_TYPE_MUSIC)
                    .build(),
            )
            .build()

    private fun trackFromId(mediaId: String): MediaItem? {
        val parts = mediaId.removePrefix("track/").split("/")
        val albumNumber = parts.getOrNull(0)?.toIntOrNull() ?: return null
        val trackNumber = parts.getOrNull(1)?.toIntOrNull() ?: return null
        return track(albumNumber, trackNumber)
    }

    private fun folder(id: String, title: String, extras: Bundle?): MediaItem =
        MediaItem.Builder()
            .setMediaId(id)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(title)
                    .setIsBrowsable(true)
                    .setIsPlayable(false)
                    .setMediaType(MediaMetadata.MEDIA_TYPE_FOLDER_MIXED)
                    .setExtras(extras)
                    .build(),
            )
            .build()
}
