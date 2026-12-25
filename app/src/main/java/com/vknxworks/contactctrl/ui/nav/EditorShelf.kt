package com.vknxworks.contactctrl.ui.nav

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavBackStackEntry

/** What is being typed in one editor page. */
class EditorPage {
    private val kept = HashMap<String, Any>()

    @Suppress("UNCHECKED_CAST")
    fun <T : Any> keep(name: String, make: () -> T): T = kept.getOrPut(name) { make() } as T

    /** Saved or given up: nothing of it stays. */
    fun forget() = kept.clear()
}

/**
 * Keeps what is typed in an editor while another page lies on top of it (something opened from another app).
 * Only in memory, and only as long as the editor is open under the main page: going back, or locking the app, forgets it.
 */
class EditorShelf {
    private val pages = HashMap<String, EditorPage>()

    fun page(id: String): EditorPage = pages.getOrPut(id) { EditorPage() }

    /** The editor is closed for good. */
    fun drop(id: String) {
        pages.remove(id)?.forget()
    }
}

val LocalEditorShelf = staticCompositionLocalOf<EditorShelf?> { null }

/** The page this editor is on; without a shelf (an editor in a window of its own) it lives as long as the screen. */
@Composable
fun rememberEditorPage(): EditorPage {
    val shelf = LocalEditorShelf.current
    val entry = LocalLifecycleOwner.current as? NavBackStackEntry
    if (shelf != null && entry != null) DisposableEffect(shelf, entry) {
        // Stays after this screen left: another page on top doesn't end the entry, going back does.
        entry.lifecycle.addObserver(LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_DESTROY) shelf.drop(entry.id) })
        onDispose { }
    }
    return remember(shelf, entry) { if (shelf == null || entry == null) EditorPage() else shelf.page(entry.id) }
}
