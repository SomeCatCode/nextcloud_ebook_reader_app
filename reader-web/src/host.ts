/**
 * SPDX-FileCopyrightText: 2026 Felix Kurth
 * SPDX-License-Identifier: LicenseRef-Proprietary
 *
 * JS side of the Android bridge (docs/CONTRACTS.md section 6): turns host messages into reader-core
 * calls and reader events into bridge messages. DOM free so it can be unit tested with a fake reader.
 */
import type {
	ReaderAnnotation,
	ReaderHandle,
	ReaderLayout,
	ReaderLocator,
	ReaderOptions,
	ReaderThemeName,
	ReaderTypography,
} from '../../third_party/nextcloud_ebook_reader/packages/reader-core/src/types.ts'
import type { HostToReaderMsg, ReaderSettings, ReaderToHostMsg, TocItemMsg } from './protocol.ts'

import type { TtsApi, TtsBlock } from './tts.ts'

import { toBridgeError } from './errors.ts'
import { DEFAULT_SETTINGS } from './protocol.ts'
import { buildSource } from './source.ts'

export interface HostDeps {
	createReader: (options: ReaderOptions) => ReaderHandle
	send: (message: ReaderToHostMsg) => void
	fetchFn: typeof fetch
	/** Comic page width in device pixels */
	pageWidth: () => number
	loadLibarchive?: ReaderOptions['loadLibarchive']
	/** E-ink mode changed: `dark` = black background with white text */
	onEink?: (enabled: boolean, dark: boolean) => void
	/** Visual zoom of comic pages (gestures.ts); reset on every page turn. */
	zoom?: { isZoomed: () => boolean, reset: () => void }
	/** A comic is open (true) or closed (false): the page enables its gesture layer. */
	onComicMode?: (enabled: boolean) => void
	/** Read aloud (tts.ts); absent = not supported. */
	tts?: TtsApi
}

/** Scroll position of a chapter in scrolled text mode. */
export interface ChapterEdge {
	atStart: boolean
	atEnd: boolean
}

export interface ReaderHostApi {
	receive: (message: unknown) => void
	/** Keyboard navigation (also used for the reader's own key events). */
	handleKey: (key: string) => void
	/** Swipe gesture of fixed-layout pages: `dx < 0` = finger moved left. */
	swipe: (dx: number) => void
	/** Tap of the comic gesture layer (reader-core reports text taps itself). */
	tap: (zone: 'left' | 'center' | 'right') => void
	/**
	 * Vertical swipe: `dy < 0` = finger moved up. Ignored while a page is zoomed.
	 * Scrolled text: `edge` says where the chapter was when the finger went down. A swipe up at the end
	 * of the chapter opens the next chapter, a swipe down at the start opens the previous chapter.
	 */
	swipeVertical: (dy: number, edge?: ChapterEdge | null) => void
}

/**
 * @param s
 */
function toTheme(s: ReaderSettings): ReaderThemeName {
	// E-ink: pure black on white (or white on black for the dark themes), no sepia/auto
	return s.einkMode ? (s.theme === 'dark' || s.theme === 'black' ? 'dark' : 'light') : s.theme
}

/**
 * @param s
 */
function toTypography(s: ReaderSettings): ReaderTypography {
	// e-ink mode forces black and white: no text colour of the user
	return {
		fontSize: s.fontSize,
		fontFamily: s.fontFamily,
		lineHeight: s.lineHeight,
		textColor: s.einkMode ? '' : s.textColor,
		justify: s.justify,
		hyphenate: s.hyphenate,
		paragraphSpacing: s.paragraphSpacing,
		textIndent: s.textIndent,
		wordSpacing: s.wordSpacing,
		letterSpacing: s.letterSpacing,
		overrideColors: s.overrideColors,
		darkImages: s.darkImages,
	}
}

/**
 * @param s
 */
function toLayout(s: ReaderSettings): ReaderLayout {
	return {
		flow: s.flow,
		maxColumns: s.maxColumns,
		margin: s.margin,
		gap: s.sideMargin,
		comicSpread: s.comicSpread,
		comicRtl: s.comicRtl,
		comicZoom: s.comicZoom,
		comicLongstrip: s.comicLongstrip,
		comicBrightness: s.comicBrightness,
		comicContrast: s.comicContrast,
		comicGrayscale: s.comicGrayscale,
	}
}

/**
 * @param items
 */
function mapToc(items: { label: string, href: string, subitems?: unknown[] }[]): TocItemMsg[] {
	return items.map((i) => ({
		label: i.label,
		href: i.href,
		subitems: i.subitems?.length ? mapToc(i.subitems as typeof items) : [],
	}))
}

const COLORS = ['yellow', 'green', 'blue', 'pink', 'purple']

/**
 * @param value
 */
function isColor(value: unknown): value is ReaderAnnotation['color'] {
	return typeof value === 'string' && COLORS.includes(value)
}

/**
 * @param deps
 */
export function createHost(deps: HostDeps): ReaderHostApi {
	let reader: ReaderHandle | null = null
	let settings: ReaderSettings = { ...DEFAULT_SETTINGS }
	let token = 0
	let opening = false
	let pendingRelocate: ReaderToHostMsg | null = null
	let unsubs: (() => void)[] = []
	/** Latest highlights from Kotlin; survive re-opens (the page is per book) */
	let annotations: ReaderAnnotation[] = []

	/**
	 *
	 */
	function teardown(): void {
		stopTts()
		token++
		opening = false
		pendingRelocate = null
		unsubs.forEach((u) => u())
		unsubs = []
		try {
			reader?.destroy()
		} catch {
			// ignore
		}
		reader = null
		deps.onComicMode?.(false)
		deps.zoom?.reset()
	}

	/** Increased by every read-aloud request and stop: answers of older requests are dropped. */
	let ttsSeq = 0

	/**
	 * @param action
	 */
	function tts(action: 'start' | 'next' | 'prev' | 'resume' | 'stop'): void {
		const api = deps.tts
		if (action === 'stop') {
			stopTts()
			return
		}
		const info = reader?.getInfo()
		// comics and fixed layouts have no text flow to read
		if (!api || !reader || opening || info?.isComic || info?.fixedLayout) {
			deps.send({ type: 'ttsEnd' })
			return
		}
		const seq = ++ttsSeq
		const call: () => Promise<TtsBlock | null> = action === 'start' ? api.start : action === 'next' ? api.next : action === 'prev' ? api.prev : api.resume
		call.call(api).then((block) => {
			if (seq !== ttsSeq) {
				return
			}
			deps.send(block ? { type: 'ttsBlock', lang: block.lang, segments: block.segments } : { type: 'ttsEnd' })
		}).catch(() => {
			if (seq === ttsSeq) {
				deps.send({ type: 'ttsEnd' })
			}
		})
	}

	/**
	 *
	 */
	function stopTts(): void {
		ttsSeq++
		deps.tts?.stop()
	}

	/**
	 * Page turns and jumps always show the new page at fit zoom.
	 */
	function next(): void {
		deps.zoom?.reset()
		void reader?.next()
	}

	/**
	 *
	 */
	function prev(): void {
		deps.zoom?.reset()
		void reader?.prev()
	}

	/**
	 *
	 */
	function isZoomed(): boolean {
		return deps.zoom?.isZoomed() ?? false
	}

	/**
	 *
	 */
	function isRtl(): boolean {
		return reader?.getInfo()?.rtl ?? false
	}

	/**
	 *
	 */
	function isScrolledText(): boolean {
		return settings.flow === 'scrolled' && !reader?.getInfo()?.isComic
	}

	/**
	 *
	 */
	function goLeft(): void {
		if (isRtl()) {
			next()
		} else {
			prev()
		}
	}

	/**
	 *
	 */
	function goRight(): void {
		if (isRtl()) {
			prev()
		} else {
			next()
		}
	}

	/**
	 * @param zone
	 */
	function onTap(zone: 'left' | 'center' | 'right'): void {
		// a zoomed page never turns by tap: every tap only toggles the bars
		// scrolled text has no page to turn: every tap toggles the bars (the finger scrolls, a swipe
		// past the edge of the chapter changes the chapter)
		if (zone === 'center' || isScrolledText() || isZoomed()) {
			deps.send({ type: 'tap', zone: 'center' })
		} else if (zone === 'left') {
			goLeft()
		} else {
			goRight()
		}
	}

	/**
	 * @param key
	 */
	function handleKey(key: string): void {
		switch (key) {
		case 'ArrowLeft':
			goLeft()
			break
		case 'ArrowRight':
			goRight()
			break
		case 'PageDown':
		case ' ':
			next()
			break
		case 'ArrowDown':
			if (!isScrolledText()) {
				next()
			}
			break
		case 'PageUp':
			prev()
			break
		case 'ArrowUp':
			if (!isScrolledText()) {
				prev()
			}
			break
		default:
			break
		}
	}

	/**
	 * @param dx
	 */
	function swipe(dx: number): void {
		const info = reader?.getInfo()
		// text sections: the paginator handles swipes natively
		// a zoomed page pans instead of turning
		if (!info || !(info.isComic || info.fixedLayout) || isZoomed()) {
			return
		}
		if (dx < 0) {
			goRight()
		} else if (dx > 0) {
			goLeft()
		}
	}

	/**
	 * @param dy
	 * @param edge
	 */
	function swipeVertical(dy: number, edge?: ChapterEdge | null): void {
		// a zoomed page pans
		if (!reader?.getInfo() || isZoomed() || dy === 0) {
			return
		}
		if (isScrolledText()) {
			// vertical drags scroll the chapter; only a drag past its end or start changes the chapter
			if (dy < 0 && edge?.atEnd) {
				next()
			} else if (dy > 0 && edge?.atStart) {
				prev()
			}
			return
		}
		deps.send({ type: 'swipe', direction: dy < 0 ? 'up' : 'down' })
	}

	/**
	 * @param patch
	 * @param initial true while building the reader (nothing to apply yet)
	 */
	function applySettings(patch: Partial<ReaderSettings>, initial = false): void {
		settings = { ...settings, ...patch }
		deps.onEink?.(settings.einkMode, toTheme(settings) === 'dark')
		if (initial || !reader) {
			return
		}
		// layout changes (fit-page/fit-width, spreads) move the page under the zoom
		deps.zoom?.reset()
		// the long strip can change while the comic is open: it scrolls natively, the gesture layer would swallow the scrolling
		if (!opening && reader.getInfo()?.isComic && 'comicLongstrip' in patch) {
			deps.onComicMode?.(!settings.comicLongstrip)
		}
		reader.setTheme(toTheme(settings))
		reader.setTypography(toTypography(settings))
		reader.setLayout(toLayout(settings)).catch((e) => deps.send({ type: 'error', ...toBridgeError(e) }))
	}

	/**
	 * Draws the highlights into the open book (no-op while opening, for comics and fixed layouts).
	 */
	function applyAnnotations(): void {
		if (!reader || opening) {
			return
		}
		try {
			reader.setAnnotations(annotations)
		} catch (e) {
			deps.send({ type: 'error', ...toBridgeError(e) })
		}
	}

	/**
	 * Only well-formed entries reach reader-core (the list comes from the database, but stay strict).
	 *
	 * @param list
	 */
	function sanitizeAnnotations(list: unknown): ReaderAnnotation[] {
		if (!Array.isArray(list)) {
			return []
		}
		return list.filter((a): a is ReaderAnnotation => typeof a?.id === 'string' && typeof a?.cfi === 'string' && a.cfi.startsWith('epubcfi('))
			.map((a) => ({ id: a.id, cfi: a.cfi, color: isColor(a.color) ? a.color : null, hasNote: a.hasNote === true }))
	}

	/**
	 * @param msg
	 */
	async function open(msg: Extract<HostToReaderMsg, { type: 'open' }>): Promise<void> {
		teardown()
		const mine = token
		opening = true
		applySettings({ ...DEFAULT_SETTINGS, ...msg.settings }, true)
		try {
			const source = await buildSource(msg.source, { fetchFn: deps.fetchFn, pageWidth: deps.pageWidth })
			if (mine !== token) {
				return
			}
			const r = deps.createReader({
				theme: toTheme(settings),
				typography: toTypography(settings),
				layout: toLayout(settings),
				loadLibarchive: deps.loadLibarchive,
			})
			reader = r
			unsubs.push(
				r.on('relocate', ({ locator, percentage, atEnd, label, page }) => {
					const m: ReaderToHostMsg = { type: 'relocate', locator, percentage, atEnd, label, page }
					if (opening) {
						pendingRelocate = m
					} else {
						deps.send(m)
					}
				}),
				r.on('tap', ({ zone }) => onTap(zone)),
				r.on('key', ({ key }) => handleKey(key)),
				// foliate's own window.open is always cancelled by reader-core: the URL goes to Kotlin
				r.on('external-link', ({ url }) => deps.send({ type: 'externalLink', url })),
				// text selection and taps on highlights (reflowable books): Kotlin shows the menu / popup
				r.on('selection', ({ text, cfi, locator, rect }) => deps.send({ type: 'selection', text, cfi, locator, rect })),
				r.on('selection-clear', () => deps.send({ type: 'selectionClear' })),
				r.on('annotation-click', ({ id, rect }) => deps.send({ type: 'annotationClick', id, rect })),
				// errors while opening are reported once, through the rejected open()
				r.on('error', (err) => {
					if (!opening) {
						deps.send({ type: 'error', ...toBridgeError(err) })
					}
				}),
			)
			await r.open(source, msg.book.format as never, (msg.initialLocator ?? null) as ReaderLocator | null)
			if (mine !== token) {
				return
			}
			const info = r.getInfo()
			deps.send({
				type: 'opened',
				info: {
					title: info?.title || msg.book.title || undefined,
					authors: info?.authors ?? [],
					language: info?.language,
					isComic: info?.isComic ?? false,
					fixedLayout: info?.fixedLayout ?? false,
					rtl: info?.rtl ?? false,
					pageCount: info?.pageCount ?? 0,
					longstrip: info?.longstrip ?? false,
					supportsAnnotations: r.supportsAnnotations(),
				},
			})
			deps.send({ type: 'toc', items: mapToc(r.getToc()) })
			// long strips scroll natively inside reader-core: no gesture layer (it would swallow the scrolling)
			deps.onComicMode?.((info?.isComic ?? false) && !(info?.longstrip ?? false))
			opening = false
			applyAnnotations()
			if (pendingRelocate) {
				deps.send(pendingRelocate)
				pendingRelocate = null
			}
		} catch (e) {
			if (mine !== token) {
				return
			}
			opening = false
			deps.send({ type: 'error', ...toBridgeError(e) })
		}
	}

	/**
	 * @param raw
	 */
	function receive(raw: unknown): void {
		let msg: HostToReaderMsg
		try {
			msg = (typeof raw === 'string' ? JSON.parse(raw) : raw) as HostToReaderMsg
		} catch (e) {
			deps.send({ type: 'error', ...toBridgeError(e) })
			return
		}
		try {
			switch (msg?.type) {
			case 'open':
				void open(msg)
				break
			case 'goTo': {
				const target = msg.locator ?? msg.href
				if (target && reader) {
					deps.zoom?.reset()
					reader.goTo(target).catch((e) => deps.send({ type: 'error', ...toBridgeError(e) }))
				}
				break
			}
			case 'next':
				next()
				break
			case 'prev':
				prev()
				break
			case 'setSettings':
				applySettings(msg.settings ?? {})
				break
			case 'setAnnotations':
				annotations = sanitizeAnnotations(msg.annotations)
				applyAnnotations()
				break
			case 'clearSelection':
				reader?.clearSelection()
				break
			case 'tts':
				tts(msg.action)
				break
			case 'ttsMark':
				if (typeof msg.mark === 'string') {
					deps.tts?.mark(msg.mark)
				}
				break
			case 'destroy':
				annotations = []
				teardown()
				break
			default:
				break
			}
		} catch (e) {
			deps.send({ type: 'error', ...toBridgeError(e) })
		}
	}

	return { receive, handleKey, swipe, tap: onTap, swipeVertical }
}
