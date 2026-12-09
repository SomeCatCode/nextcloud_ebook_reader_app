package com.somecatcode.ebookreader.ui.screens

import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalConfiguration
import com.somecatcode.ebookreader.reader.AndroidSpeechEngine
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Toc
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.somecatcode.ebookreader.R
import com.somecatcode.ebookreader.data.repo.ANNOTATION_MAX_PER_BOOK
import com.somecatcode.ebookreader.data.repo.BookKey
import com.somecatcode.ebookreader.data.repo.ProgressConflict
import com.somecatcode.ebookreader.reader.HostToReader
import com.somecatcode.ebookreader.reader.ReaderHost
import com.somecatcode.ebookreader.reader.ReaderSettings
import com.somecatcode.ebookreader.reader.TocItem
import com.somecatcode.ebookreader.ui.components.BackButton
import com.somecatcode.ebookreader.ui.components.EmptyState
import com.somecatcode.ebookreader.ui.components.READER_THEMES
import com.somecatcode.ebookreader.ui.components.ReaderTextSettings
import com.somecatcode.ebookreader.ui.components.SwitchRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import kotlinx.coroutines.delay
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.somecatcode.ebookreader.ui.util.LocalAppContainer
import com.somecatcode.ebookreader.ui.util.UiPrefs
import com.somecatcode.ebookreader.ui.util.containerViewModel
import com.somecatcode.ebookreader.ui.util.percentText
import kotlin.math.roundToInt

/** Full-screen reader: hosts W-READER's WebView through [ReaderHost], handles conflict, TOC, settings, links. */
@Composable
fun ReaderScreen(
    accountId: String,
    fileId: Long,
    onBack: () -> Unit,
    /** "Weiterlesen": opens the next volume in the reader (replaces this reader). */
    onReadNext: (BookKey) -> Unit = {},
    /** A similar title of the "Fertig gelesen" sheet: opens its details. */
    onOpenBook: (BookKey) -> Unit = {},
) {
    val key = BookKey(accountId, fileId)
    val context = LocalContext.current
    val container = LocalAppContainer.current
    val vm = containerViewModel(key = "reader/$accountId/$fileId") { c ->
        val prefs = UiPrefs(c.appContext)
        ReaderViewModel(
            key, c.libraryRepository, c.progressRepository, c.downloadRepository, c.settingsRepository, c.annotationRepository,
            keepScreenOn = prefs.readerKeepScreenOn,
            onKeepScreenOnChanged = { prefs.readerKeepScreenOn = it },
            volumeKeys = prefs.readerVolumeKeys,
            onVolumeKeysChanged = { prefs.readerVolumeKeys = it },
            gestureHintShown = prefs.readerGestureHintShown,
            onGestureHintShown = { prefs.readerGestureHintShown = true },
            edits = c.editRepository,
            speechEngine = { AndroidSpeechEngine(c.appContext) },
            readAloudPrefs = prefs,
        )
    }
    val host = remember(key) { createReaderHost(context, container, key) }
    DisposableEffect(host) {
        onDispose {
            vm.flushProgress()
            host.send(HostToReader.Destroy)
            host.destroy()
        }
    }
    LaunchedEffect(host) { host.events.collect(vm::onEvent) }
    LaunchedEffect(host) {
        host.selectionActions.collect { action -> if (vm.onSelectionAction(action)) host.send(HostToReader.ClearSelection) }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { vm.flushProgress() }
    // read aloud: requests to the page, in the language of the app when the book declares none
    val readAloud = vm.readAloud
    LaunchedEffect(host, readAloud) { readAloud?.commands?.collect(host::send) }
    val appLocale = LocalConfiguration.current.locales[0]
    SideEffect { if (appLocale != null) readAloud?.appLocale = appLocale }
    val readAloudState = readAloud?.state?.collectAsState()?.value
    val noSpeechText = stringResource(R.string.read_aloud_unavailable)
    LaunchedEffect(readAloudState?.unavailable) {
        if (readAloudState?.unavailable == true) Toast.makeText(context, noSpeechText, Toast.LENGTH_LONG).show()
    }

    val state by vm.state.collectAsState()
    // a new host (also after a rotation, which rebuilds the WebView) opens at the current position
    LaunchedEffect(host, state.openMessage) { state.openMessage?.let { host.send(vm.openMessageForPage(it)) } }
    LaunchedEffect(state.closeRequested) { if (state.closeRequested) onBack() }
    // stringResource (not context.getString): the text follows configuration changes such as the app language
    val noticeText = state.notice?.let { stringResource(it, ANNOTATION_MAX_PER_BOOK) }
    LaunchedEffect(noticeText) {
        noticeText?.let { text ->
            Toast.makeText(context, text, Toast.LENGTH_LONG).show()
            vm.consumeNotice()
        }
    }
    LaunchedEffect(state.settings, state.phase) {
        if (state.phase == ReaderPhase.READING) host.send(HostToReader.SetSettings(state.settings))
    }
    // highlights follow every change (local or synced); the page keeps the list across (re)opens
    val drawn = state.drawnAnnotations
    LaunchedEffect(drawn) { host.send(HostToReader.SetAnnotations(drawn)) }

    ReaderSystemBars(hidden = true)
    // reading aloud keeps the screen (and with it the page) on
    KeepScreenOn(state.keepScreenOn || readAloudState?.playing == true)
    BackHandler(enabled = state.showToc || state.showSettings || state.barsVisible || state.popup != null || state.showAnnotations || state.showGestureHint) {
        when {
            state.showGestureHint -> vm.dismissGestureHint()
            state.popup != null -> vm.dismissPopup()
            state.showAnnotations -> vm.showAnnotations(false)
            state.showToc -> vm.showToc(false)
            state.showSettings -> vm.showSettings(false)
            else -> vm.toggleBars()
        }
    }

    ReaderContent(
        state = state,
        readAloud = readAloudState,
        readAloudActions = readAloud?.let { r ->
            ReadAloudActions(
                onStart = r::start, onTogglePlay = r::togglePlay, onNext = r::next, onPrevious = r::previous,
                onStop = r::stop, onRate = r::setRate, onVoice = r::setVoice,
            )
        },
        // while the app reads aloud the volume keys keep their function
        surface = { modifier -> ReaderSurface(host, modifier, volumeKeysTurnPages = state.volumeKeys && readAloudState?.active != true) },
        onBack = onBack,
        onJumpRemote = { vm.resolveConflict(true) },
        onKeepLocal = { vm.resolveConflict(false) },
        onShowToc = { vm.showToc(true) },
        onHideToc = { vm.showToc(false) },
        onTocClick = { item ->
            host.send(HostToReader.GoTo(href = item.href))
            vm.showToc(false)
        },
        onShowSettings = { vm.showSettings(true) },
        onHideSettings = { vm.showSettings(false) },
        onSettings = vm::updateSettings,
        onKeepScreenOn = vm::setKeepScreenOn,
        onVolumeKeys = vm::setVolumeKeys,
        onLongstrip = vm::setLongstrip,
        onLongstripAuto = vm::resetLongstrip,
        onDismissFinished = vm::dismissFinished,
        onReadNext = { next ->
            vm.flushProgress()
            vm.dismissFinished()
            onReadNext(next)
        },
        onOpenSuggestion = { other ->
            vm.dismissFinished()
            onOpenBook(other)
        },
        onSeek = { fraction -> host.send(HostToReader.GoTo(locator = vm.seekLocator(fraction))) },
        onShowGestureHint = vm::showGestureHint,
        onDismissGestureHint = vm::dismissGestureHint,
        onConfirmLink = { url ->
            vm.dismissExternalLink()
            openExternal(context, url)
        },
        onDismissLink = vm::dismissExternalLink,
        annotationActions = AnnotationActions(
            onColor = vm::setColor,
            onEditNote = vm::editNote,
            onDelete = vm::deleteAnnotation,
            onDismissPopup = vm::dismissPopup,
            onSaveNote = vm::saveNote,
            onDismissNote = vm::dismissNoteEditor,
            onShowList = { vm.showAnnotations(true) },
            onHideList = { vm.showAnnotations(false) },
            onJump = { a ->
                host.send(HostToReader.GoTo(locator = a.locator))
                vm.showAnnotations(false)
            },
        ),
    )
}

private fun openExternal(context: Context, url: String) {
    if (!isSafeExternalUrl(url)) return
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: ActivityNotFoundException) {
        // Nothing can open the link.
    }
}

@Composable
private fun ReaderSystemBars(hidden: Boolean) {
    val view = LocalView.current
    DisposableEffect(hidden) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        if (controller != null && hidden) {
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        }
        onDispose { controller?.show(WindowInsetsCompat.Type.systemBars()) }
    }
}

@Composable
private fun KeepScreenOn(keep: Boolean) {
    val view = LocalView.current
    DisposableEffect(keep) {
        view.keepScreenOn = keep
        onDispose { view.keepScreenOn = false }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderContent(
    state: ReaderUiState,
    surface: @Composable (Modifier) -> Unit,
    onBack: () -> Unit,
    onJumpRemote: () -> Unit,
    onKeepLocal: () -> Unit,
    onShowToc: () -> Unit,
    onHideToc: () -> Unit,
    onTocClick: (TocItem) -> Unit,
    onShowSettings: () -> Unit,
    onHideSettings: () -> Unit,
    onSettings: ((ReaderSettings) -> ReaderSettings) -> Unit,
    onKeepScreenOn: (Boolean) -> Unit,
    onConfirmLink: (String) -> Unit,
    onDismissLink: () -> Unit,
    annotationActions: AnnotationActions = AnnotationActions(),
    onSeek: (Double) -> Unit = {},
    onShowGestureHint: () -> Unit = {},
    onDismissGestureHint: () -> Unit = {},
    onLongstrip: (Boolean) -> Unit = {},
    onLongstripAuto: () -> Unit = {},
    onVolumeKeys: (Boolean) -> Unit = {},
    onDismissFinished: () -> Unit = {},
    onReadNext: (BookKey) -> Unit = {},
    onOpenSuggestion: (BookKey) -> Unit = {},
    /** Read-aloud controls; null actions = no read aloud (no speech engine). */
    readAloud: ReadAloudState? = null,
    readAloudActions: ReadAloudActions? = null,
) {
    val canReadAloud = readAloudActions != null && !state.fixedLayout && state.phase == ReaderPhase.READING
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Box(Modifier.fillMaxSize()) {
            if (state.phase != ReaderPhase.CONFLICT && state.phase != ReaderPhase.ERROR) surface(Modifier.fillMaxSize())

            when (state.phase) {
                ReaderPhase.LOADING, ReaderPhase.OPENING -> CircularProgressIndicator(Modifier.align(Alignment.Center).testTag("reader_loading"))
                ReaderPhase.ERROR -> Column(Modifier.fillMaxSize()) {
                    Row(Modifier.statusBarsPadding()) { BackButton(onBack) }
                    EmptyState(
                        title = stringResource(R.string.reader_error_title),
                        body = stringResource(failureText(state.failure)),
                        actionLabel = stringResource(R.string.action_back),
                        onAction = onBack,
                    )
                }
                else -> Unit
            }

            if (state.phase == ReaderPhase.READING) AnnotationPopupOverlay(state, annotationActions)

            if (state.barsVisible && state.phase != ReaderPhase.ERROR) {
                Surface(Modifier.align(Alignment.TopCenter).fillMaxWidth(), color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f), tonalElevation = 2.dp) {
                    Row(Modifier.statusBarsPadding().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        BackButton(onBack)
                        Text(state.title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (state.supportsAnnotations || state.annotations.isNotEmpty()) {
                            IconButton(onClick = annotationActions.onShowList, modifier = Modifier.testTag("reader_annotations")) {
                                Icon(Icons.Filled.Bookmarks, contentDescription = stringResource(R.string.reader_annotations))
                            }
                        }
                        if (canReadAloud && readAloud?.active != true) {
                            IconButton(onClick = { readAloudActions?.onStart?.invoke() }, modifier = Modifier.testTag("reader_read_aloud")) {
                                Icon(Icons.Filled.RecordVoiceOver, contentDescription = stringResource(R.string.read_aloud_start))
                            }
                        }
                        IconButton(onClick = onShowToc, enabled = state.toc.isNotEmpty(), modifier = Modifier.testTag("reader_toc")) {
                            Icon(Icons.AutoMirrored.Filled.Toc, contentDescription = stringResource(R.string.reader_toc))
                        }
                        IconButton(onClick = onShowSettings, modifier = Modifier.testTag("reader_settings")) {
                            Icon(Icons.Filled.Settings, contentDescription = stringResource(R.string.reader_settings))
                        }
                    }
                }
            }
            val reading = canReadAloud && readAloud?.active == true
            val bars = state.barsVisible && state.phase != ReaderPhase.ERROR
            if (reading || bars) {
                Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth()) {
                    if (reading && readAloud != null && readAloudActions != null) {
                        ReadAloudBar(readAloud, readAloudActions, if (bars) Modifier else Modifier.navigationBarsPadding())
                    }
                    if (bars) {
                        Surface(Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f), tonalElevation = 2.dp) {
                            ProgressBar(state, onSeek, Modifier.navigationBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp))
                        }
                    }
                }
            }
            // scrolling has no page turn: a short note shows the chapter and the page
            val scrolling = (state.isComic && state.settings.comicLongstrip) || (state.settings.flow == "scrolled" && !state.fixedLayout)
            if (scrolling && !bars && state.phase == ReaderPhase.READING) {
                PositionHint(state, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 12.dp))
            }
            AnnotationsPage(state, annotationActions)
            if (state.showGestureHint && state.phase == ReaderPhase.READING) GestureHint(onDismissGestureHint)
        }
    }

    state.conflict?.let { ConflictDialog(it, onJumpRemote, onKeepLocal) }
    AnnotationsSheet(state, annotationActions)
    state.noteEditor?.let { NoteEditorDialog(it, annotationActions) }
    if (state.showToc) {
        ModalBottomSheet(onDismissRequest = onHideToc) { TocList(state.toc, onTocClick) }
    }
    if (state.showSettings) {
        ModalBottomSheet(onDismissRequest = onHideSettings) {
            ReaderSettingsSheet(
                state.settings, state.fixedLayout, state.keepScreenOn, onSettings, onKeepScreenOn, onShowGestureHint,
                isComic = state.isComic, longstripManual = state.longstripManual, onLongstrip = onLongstrip, onLongstripAuto = onLongstripAuto,
                volumeKeys = state.volumeKeys, onVolumeKeys = onVolumeKeys,
            )
        }
    }
    state.finished?.let { suggestions ->
        ModalBottomSheet(onDismissRequest = onDismissFinished) {
            Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp).testTag("reader_finished"), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.read_next_finished_title), style = MaterialTheme.typography.titleLarge)
                ReadNextBlock(suggestions, onReadNext, onOpenSuggestion)
                TextButton(onClick = onDismissFinished, modifier = Modifier.align(Alignment.End).testTag("finished_close")) {
                    Text(stringResource(R.string.action_close))
                }
            }
        }
    }
    state.externalLink?.let { url ->
        AlertDialog(
            onDismissRequest = onDismissLink,
            title = { Text(stringResource(R.string.reader_link_title)) },
            text = { Text(stringResource(R.string.reader_link_body, url)) },
            confirmButton = { TextButton(onClick = { onConfirmLink(url) }, modifier = Modifier.testTag("link_open")) { Text(stringResource(R.string.reader_link_open)) } },
            dismissButton = { TextButton(onClick = onDismissLink) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}

private fun failureText(failure: ReaderFailure?): Int = when (failure) {
    ReaderFailure.NOT_FOUND -> R.string.book_not_found
    ReaderFailure.NOT_DOWNLOADABLE -> R.string.book_view_only
    ReaderFailure.NETWORK -> R.string.reader_error_network
    ReaderFailure.UNAUTHORIZED -> R.string.banner_auth_expired
    ReaderFailure.UNSUPPORTED -> R.string.reader_error_unsupported
    ReaderFailure.OPEN_FAILED, null -> R.string.reader_error_open
}

@Composable
private fun ConflictDialog(conflict: ProgressConflict, onJump: () -> Unit, onKeep: () -> Unit) {
    val device = conflict.remoteDevice?.takeIf { it.isNotBlank() } ?: stringResource(R.string.reader_conflict_unknown_device)
    AlertDialog(
        onDismissRequest = {},
        title = { Text(stringResource(R.string.reader_conflict_title, device)) },
        text = {
            Text(stringResource(R.string.reader_conflict_body, percentText(conflict.remotePercentage), percentText(conflict.localPercentage)))
        },
        confirmButton = { TextButton(onClick = onJump, modifier = Modifier.testTag("conflict_jump")) { Text(stringResource(R.string.reader_conflict_jump)) } },
        dismissButton = { TextButton(onClick = onKeep, modifier = Modifier.testTag("conflict_keep")) { Text(stringResource(R.string.reader_conflict_keep)) } },
    )
}

private fun flatten(items: List<TocItem>, depth: Int = 0): List<Pair<Int, TocItem>> =
    items.flatMap { listOf(depth to it) + flatten(it.subitems, depth + 1) }

@Composable
private fun TocList(items: List<TocItem>, onClick: (TocItem) -> Unit) {
    val flat = remember(items) { flatten(items) }
    LazyColumn(Modifier.fillMaxWidth().navigationBarsPadding()) {
        items(flat.size) { index ->
            val (depth, item) = flat[index]
            Text(
                item.label.ifBlank { item.href },
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.fillMaxWidth().clickable { onClick(item) }.padding(start = (16 + depth * 16).dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReaderSettingsSheet(
    settings: ReaderSettings,
    fixedLayout: Boolean,
    keepScreenOn: Boolean,
    onChange: ((ReaderSettings) -> ReaderSettings) -> Unit,
    onKeepScreenOn: (Boolean) -> Unit,
    onShowGestureHint: () -> Unit,
    isComic: Boolean = false,
    longstripManual: Boolean = false,
    onLongstrip: (Boolean) -> Unit = {},
    onLongstripAuto: () -> Unit = {},
    volumeKeys: Boolean = false,
    onVolumeKeys: (Boolean) -> Unit = {},
) {
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(stringResource(R.string.settings_reader_font_size, settings.fontSize), style = MaterialTheme.typography.bodyLarge)
        Slider(
            value = settings.fontSize.toFloat(),
            onValueChange = { v -> onChange { it.copy(fontSize = (v / 5f).toInt() * 5) } },
            valueRange = 60f..200f,
        )
        Text(stringResource(R.string.settings_reader_theme), style = MaterialTheme.typography.bodyLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            READER_THEMES.forEach { (theme, label) ->
                FilterChip(settings.theme == theme, { onChange { it.copy(theme = theme) } }, { Text(stringResource(label)) }, Modifier.testTag("reader_theme_$theme"))
            }
        }
        Text(stringResource(R.string.reader_flow), style = MaterialTheme.typography.bodyLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("paginated" to R.string.reader_flow_paginated, "scrolled" to R.string.reader_flow_scrolled).forEach { (flow, label) ->
                FilterChip(settings.flow == flow, { onChange { it.copy(flow = flow) } }, { Text(stringResource(label)) }, Modifier.testTag("reader_flow_$flow"))
            }
        }
        // comics and fixed layouts have no text flow: no chapter scrolling, no text settings
        if (!isComic && !fixedLayout) {
            if (settings.flow == "scrolled") {
                Text(
                    stringResource(R.string.reader_flow_scrolled_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            ReaderTextSettings(settings, onChange)
        }
        if (isComic) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.reader_longstrip), style = MaterialTheme.typography.bodyLarge)
                    Text(
                        stringResource(R.string.reader_longstrip_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(settings.comicLongstrip, onLongstrip, Modifier.testTag("reader_longstrip"))
            }
            if (longstripManual) {
                TextButton(onClick = onLongstripAuto, modifier = Modifier.testTag("reader_longstrip_auto")) {
                    Text(stringResource(R.string.reader_longstrip_auto))
                }
            }
            ComicImageSettings(settings, onChange)
        }
        if (fixedLayout) {
            Text(stringResource(R.string.reader_comic_zoom), style = MaterialTheme.typography.bodyLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("fit-page" to R.string.reader_comic_zoom_fit_page, "fit-width" to R.string.reader_comic_zoom_fit_width).forEach { (zoom, label) ->
                    FilterChip(
                        settings.comicZoom == zoom,
                        { onChange { it.copy(comicZoom = zoom) } },
                        { Text(stringResource(label)) },
                        Modifier.testTag("comic_zoom_$zoom"),
                    )
                }
            }
            Text(
                stringResource(R.string.reader_comic_zoom_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.reader_keep_screen_on), Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            Switch(keepScreenOn, onKeepScreenOn)
        }
        SwitchRow(R.string.reader_volume_keys, volumeKeys, "reader_volume_keys", onVolumeKeys)
        TextButton(onClick = onShowGestureHint, modifier = Modifier.testTag("reader_gesture_help")) {
            Text(stringResource(R.string.reader_gestures_help))
        }
    }
}

/** Brightness, contrast and grayscale of comic page images (bad scans); they apply to all comics. */
@Composable
private fun ComicImageSettings(settings: ReaderSettings, onChange: ((ReaderSettings) -> ReaderSettings) -> Unit) {
    Text(stringResource(R.string.reader_comic_brightness, settings.comicBrightness), style = MaterialTheme.typography.bodyLarge)
    Slider(
        value = settings.comicBrightness.toFloat(),
        onValueChange = { v -> onChange { it.copy(comicBrightness = ((v / 5f).roundToInt() * 5).coerceIn(50, 200)) } },
        valueRange = 50f..200f,
        modifier = Modifier.testTag("comic_brightness"),
    )
    Text(stringResource(R.string.reader_comic_contrast, settings.comicContrast), style = MaterialTheme.typography.bodyLarge)
    Slider(
        value = settings.comicContrast.toFloat(),
        onValueChange = { v -> onChange { it.copy(comicContrast = ((v / 5f).roundToInt() * 5).coerceIn(50, 200)) } },
        valueRange = 50f..200f,
        modifier = Modifier.testTag("comic_contrast"),
    )
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(R.string.reader_comic_grayscale), Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Switch(settings.comicGrayscale, { on -> onChange { it.copy(comicGrayscale = on) } }, Modifier.testTag("comic_grayscale"))
    }
    if (settings.comicBrightness != 100 || settings.comicContrast != 100 || settings.comicGrayscale) {
        TextButton(
            onClick = { onChange { it.copy(comicBrightness = 100, comicContrast = 100, comicGrayscale = false) } },
            modifier = Modifier.testTag("comic_image_reset"),
        ) {
            Text(stringResource(R.string.reader_comic_image_reset))
        }
    }
    Text(
        stringResource(R.string.reader_comic_image_hint),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/**
 * Position label and a slider over the whole book: dragging previews the target, releasing jumps there
 * (comics by page, other books by overall progress).
 */
@Composable
private fun ProgressBar(state: ReaderUiState, onSeek: (Double) -> Unit, modifier: Modifier = Modifier) {
    var dragging by remember { mutableStateOf<Float?>(null) }
    val shown = dragging ?: state.percentage.toFloat().coerceIn(0f, 1f)
    Column(modifier) {
        PositionLine(state, MaterialTheme.typography.labelLarge, preview = dragging)
        val seekLabel = stringResource(R.string.reader_seek)
        Slider(
            value = shown,
            onValueChange = { dragging = it },
            onValueChangeFinished = {
                dragging?.let { onSeek(it.toDouble()) }
                dragging = null
            },
            modifier = Modifier.fillMaxWidth().testTag("reader_seek").semantics { contentDescription = seekLabel },
        )
    }
}

/**
 * Position in one line: chapter, page and percent. A long chapter name is cut. The page and the percent
 * always stay visible.
 *
 * @param preview slider position while the user drags (0..1); the chapter of the target is not known
 */
@Composable
private fun PositionLine(
    state: ReaderUiState,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    preview: Float? = null,
) {
    val label = state.label?.takeIf { preview == null && it.isNotBlank() }
    val numbers = positionNumbers(state, preview)
    Row(modifier) {
        if (label != null) {
            Text(
                label,
                Modifier.weight(1f, fill = false).testTag("reader_position_chapter"),
                color = color,
                style = style,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (numbers.isNotEmpty()) {
            Text(
                if (label != null) " · $numbers" else numbers,
                Modifier.testTag("reader_position_numbers"),
                color = color,
                style = style,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

/**
 * Page and percent as text. Comics count their pages. Text books count locations of equal length, so the
 * page does not change with the font size.
 *
 * @param preview slider position while the user drags (0..1)
 */
@Composable
private fun positionNumbers(state: ReaderUiState, preview: Float? = null): String {
    val shown = preview ?: state.percentage.toFloat().coerceIn(0f, 1f)
    val comicPages = state.pageCount.takeIf { state.isComic && it > 0 }
    val textPage = state.page?.takeIf { !state.isComic && it.total > 1 }
    val page = when {
        comicPages != null -> stringResource(R.string.reader_page_of, (shown * comicPages).roundToInt().coerceIn(1, comicPages), comicPages)
        textPage != null -> stringResource(
            R.string.reader_page_of,
            if (preview == null) textPage.current.coerceIn(1, textPage.total) else (shown * textPage.total).roundToInt().coerceIn(1, textPage.total),
            textPage.total,
        )
        else -> null
    }
    // a comic shows its page, a text book also shows the percent
    val percent = percentText(shown.toDouble()).takeIf { comicPages == null }
    return listOfNotNull(page, percent).joinToString(" · ")
}

/** Time the position note stays after the last scroll step. */
private const val POSITION_HINT_MS = 1_500L

/** Short note with chapter and page while the user scrolls (scrolled text, long strips). */
@Composable
private fun PositionHint(state: ReaderUiState, modifier: Modifier = Modifier) {
    var visible by remember { mutableStateOf(false) }
    var opened by remember { mutableStateOf(false) }
    LaunchedEffect(state.percentage, state.label) {
        // the first value is the position of the open book, not a scroll step
        if (!opened) {
            opened = true
            return@LaunchedEffect
        }
        visible = true
        delay(POSITION_HINT_MS)
        visible = false
    }
    if (visible) {
        // fixed colours: the note must be readable on every reader theme (white, sepia, dark, black)
        Surface(
            modifier.testTag("reader_position_hint"),
            shape = RoundedCornerShape(50),
            color = Color.Black.copy(alpha = 0.78f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
        ) {
            PositionLine(
                state,
                MaterialTheme.typography.labelMedium,
                Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                color = Color.White,
            )
        }
    }
}

/** First-run explanation of the reading gestures, drawn over the page; any tap closes it. */
@Composable
private fun GestureHint(onDismiss: () -> Unit) {
    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.8f)).clickable(onClick = onDismiss).testTag("reader_gesture_hint"),
    ) {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            GestureLabel(Icons.Filled.KeyboardArrowUp, stringResource(R.string.reader_gesture_up))
            // Gestures act on physical screen sides, so this row must not mirror in right-to-left languages.
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(Modifier.weight(1f).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                GestureLabel(Icons.AutoMirrored.Filled.KeyboardArrowLeft, stringResource(R.string.reader_gesture_prev), Modifier.weight(0.3f))
                Column(Modifier.weight(0.4f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(R.string.reader_gestures_title), color = Color.White, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                    GestureLabel(Icons.Filled.TouchApp, stringResource(R.string.reader_gesture_center), Modifier.padding(top = 16.dp))
                }
                GestureLabel(Icons.AutoMirrored.Filled.KeyboardArrowRight, stringResource(R.string.reader_gesture_next), Modifier.weight(0.3f))
            }
            }
            GestureLabel(Icons.Filled.KeyboardArrowDown, stringResource(R.string.reader_gesture_down))
            Button(onClick = onDismiss, modifier = Modifier.padding(top = 16.dp).testTag("reader_gesture_ok")) {
                Text(stringResource(R.string.reader_gestures_ok))
            }
        }
    }
}

@Composable
private fun GestureLabel(icon: ImageVector, text: String, modifier: Modifier = Modifier.fillMaxWidth()) {
    Column(modifier.padding(4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(36.dp))
        Text(text, color = Color.White, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
    }
}
