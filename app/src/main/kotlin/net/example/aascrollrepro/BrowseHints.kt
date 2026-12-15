package net.example.aascrollrepro

import android.os.Bundle
import androidx.media3.session.MediaConstants

/**
 * Every content-style hint in one place, each switchable for bisecting.
 * Defaults mirror the production app where the bug was first seen.
 */
object BrowseHints {
    const val GRID = MediaConstants.EXTRAS_VALUE_CONTENT_STYLE_GRID_ITEM
    const val LIST = MediaConstants.EXTRAS_VALUE_CONTENT_STYLE_LIST_ITEM

    // Root extras: browsable=GRID, playable=LIST.
    const val ROOT_HINTS_ENABLED = true
    const val ROOT_BROWSABLE_STYLE = GRID
    const val ROOT_PLAYABLE_STYLE = LIST

    // "Albums" node (stands in for a library chunk node): list/list, single item LIST.
    const val ALBUMS_NODE_CHILD_STYLE_ENABLED = true
    const val ALBUMS_NODE_CHILD_BROWSABLE = LIST
    const val ALBUMS_NODE_CHILD_PLAYABLE = LIST
    const val ALBUMS_NODE_SINGLE_ITEM_ENABLED = true
    const val ALBUMS_NODE_SINGLE_ITEM_STYLE = LIST

    // Album row: children shown as a list.
    const val ALBUM_CHILD_STYLE_ENABLED = true
    const val ALBUM_CHILD_BROWSABLE = LIST
    const val ALBUM_CHILD_PLAYABLE = LIST

    // Album row in an alphabetical listing carries singleItemStyle list.
    const val ALBUM_SINGLE_ITEM_ENABLED = true
    const val ALBUM_SINGLE_ITEM_STYLE = LIST

    // Optional section heading per row.
    const val ALBUM_GROUP_TITLE_ENABLED = false
    const val ALBUM_GROUP_TITLE = "Albums"

    fun rootExtras(): Bundle? {
        if (!ROOT_HINTS_ENABLED) return null
        return Bundle().apply {
            putInt(MediaConstants.EXTRAS_KEY_CONTENT_STYLE_BROWSABLE, ROOT_BROWSABLE_STYLE)
            putInt(MediaConstants.EXTRAS_KEY_CONTENT_STYLE_PLAYABLE, ROOT_PLAYABLE_STYLE)
        }
    }

    fun albumsNodeExtras(): Bundle = Bundle().apply {
        if (ALBUMS_NODE_CHILD_STYLE_ENABLED) {
            putInt(MediaConstants.EXTRAS_KEY_CONTENT_STYLE_BROWSABLE, ALBUMS_NODE_CHILD_BROWSABLE)
            putInt(MediaConstants.EXTRAS_KEY_CONTENT_STYLE_PLAYABLE, ALBUMS_NODE_CHILD_PLAYABLE)
        }
        if (ALBUMS_NODE_SINGLE_ITEM_ENABLED) {
            putInt(MediaConstants.EXTRAS_KEY_CONTENT_STYLE_SINGLE_ITEM, ALBUMS_NODE_SINGLE_ITEM_STYLE)
        }
    }

    fun albumExtras(): Bundle = Bundle().apply {
        if (ALBUM_CHILD_STYLE_ENABLED) {
            putInt(MediaConstants.EXTRAS_KEY_CONTENT_STYLE_BROWSABLE, ALBUM_CHILD_BROWSABLE)
            putInt(MediaConstants.EXTRAS_KEY_CONTENT_STYLE_PLAYABLE, ALBUM_CHILD_PLAYABLE)
        }
        if (ALBUM_SINGLE_ITEM_ENABLED) {
            putInt(MediaConstants.EXTRAS_KEY_CONTENT_STYLE_SINGLE_ITEM, ALBUM_SINGLE_ITEM_STYLE)
        }
        if (ALBUM_GROUP_TITLE_ENABLED) {
            putString(MediaConstants.EXTRAS_KEY_CONTENT_STYLE_GROUP_TITLE, ALBUM_GROUP_TITLE)
        }
    }
}
