/**
 * SPDX-FileCopyrightText: 2026 Felix Kurth
 * SPDX-License-Identifier: LicenseRef-Proprietary
 */
import type { ReaderHandle, ReaderOptions } from '../../third_party/nextcloud_ebook_reader/packages/reader-core/src/types.ts'
import type { ReaderToHostMsg } from './protocol.ts'
import type { TtsApi } from './tts.ts'

import { describe, expect, it, vi } from 'vitest'
import { createHost } from './host.ts'

type Listener = (p: never) => void

/**
 * @param opts
 * @param opts.info
 * @param opts.failOpen
 */
function fakeReader(opts: { info?: object, failOpen?: Error } = {}) {
	const listeners = new Map<string, Listener[]>()
	const calls: string[] = []
	const handle = {
		open: vi.fn(async () => {
			if (opts.failOpen) {
				throw opts.failOpen
			}
			emit('relocate', { locator: { href: 'c1.xhtml', locations: { progression: 0.1 } }, percentage: 0.01 })
		}),
		goTo: vi.fn(async () => true),
		next: vi.fn(async () => { calls.push('next') }),
		prev: vi.fn(async () => { calls.push('prev') }),
		setTheme: vi.fn(),
		setTypography: vi.fn(),
		setLayout: vi.fn(async () => {}),
		getToc: vi.fn(() => [{ label: 'One', href: 'c1.xhtml', subitems: [{ label: 'Sub', href: 'c1.xhtml#a' }] }]),
		getInfo: vi.fn(() => ({ title: 'T', authors: ['A'], language: 'en', isComic: false, fixedLayout: false, rtl: false, pageCount: 3, ...opts.info })),
		on: vi.fn((name: string, cb: Listener) => {
			listeners.set(name, [...(listeners.get(name) ?? []), cb])
			return () => {}
		}),
		destroy: vi.fn(),
		setAnnotations: vi.fn(),
		supportsAnnotations: vi.fn(() => !(opts.info as { isComic?: boolean } | undefined)?.isComic),
		clearSelection: vi.fn(),
	}
	/**
	 * @param name
	 * @param payload
	 */
	function emit(name: string, payload: unknown): void {
		listeners.get(name)?.forEach((cb) => cb(payload as never))
	}
	return { handle: handle as unknown as ReaderHandle & typeof handle, emit, calls }
}

/**
 * @param fr
 */
function setup(fr = fakeReader(), tts?: TtsApi) {
	const sent: ReaderToHostMsg[] = []
	const created: ReaderOptions[] = []
	const eink: [boolean, boolean][] = []
	const comicMode: boolean[] = []
	const zoom = { zoomed: false, resets: 0 }
	const fetchFn = vi.fn(async () => new Response('PK', { status: 200 })) as unknown as typeof fetch
	const host = createHost({
		createReader: (o) => { created.push(o); return fr.handle },
		send: (m) => sent.push(m),
		fetchFn,
		pageWidth: () => 600,
		onEink: (e, d) => eink.push([e, d]),
		zoom: {
			isZoomed: () => zoom.zoomed,
			reset: () => {
				zoom.resets++
				zoom.zoomed = false
			},
		},
		onComicMode: (e) => comicMode.push(e),
		tts,
	})
	return { host, sent, created, eink, fr, zoom, comicMode }
}

const OPEN = {
	type: 'open',
	book: { accountId: 'a', fileId: 7, format: 'epub', title: 'Fallback' },
	source: { type: 'file', url: 'https://appassets.androidplatform.net/api/book', fileName: 'x.epub' },
	initialLocator: { href: 'c1.xhtml', locations: { progression: 0.5 } },
	settings: { theme: 'sepia', fontSize: 120 },
}

const flush = (): Promise<void> => new Promise((r) => setTimeout(r, 0))

describe('open', () => {
	it('opens, then sends opened, toc and the buffered relocate in order', async () => {
		const { host, sent, created, fr } = setup()
		host.receive(OPEN)
		await flush()
		expect(created[0].theme).toBe('sepia')
		expect(created[0].typography?.fontSize).toBe(120)
		expect(fr.handle.open).toHaveBeenCalledWith(expect.any(File), 'epub', OPEN.initialLocator)
		expect(sent.map((m) => m.type)).toEqual(['opened', 'toc', 'relocate'])
		expect(sent[0]).toMatchObject({ info: { title: 'T', authors: ['A'], pageCount: 3, rtl: false } })
		expect(sent[1]).toMatchObject({ items: [{ label: 'One', subitems: [{ label: 'Sub', subitems: [] }] }] })
	})

	it('accepts a JSON string message', async () => {
		const { host, sent } = setup()
		host.receive(JSON.stringify(OPEN))
		await flush()
		expect(sent[0].type).toBe('opened')
	})

	it('reports open failures once with a mapped code', async () => {
		const err = Object.assign(new Error('nope'), { name: 'ReaderError', code: 'unsupported' })
		const { host, sent } = setup(fakeReader({ failOpen: err }))
		host.receive(OPEN)
		await flush()
		expect(sent).toEqual([{ type: 'error', code: 'unsupported-format', message: 'nope' }])
	})

	it('reports network errors of the source fetch', async () => {
		const { host, sent } = setup()
		const f = vi.fn(async () => new Response(null, { status: 504, headers: { 'X-Reader-Error': 'network' } }))
		const h = createHost({ createReader: () => { throw new Error('unreachable') }, send: (m) => sent.push(m), fetchFn: f as unknown as typeof fetch, pageWidth: () => 1 })
		h.receive(OPEN)
		await flush()
		expect(sent).toEqual([{ type: 'error', code: 'network', message: 'HTTP 504' }])
		void host
	})

	it('forwards external links and relocates after opening', async () => {
		const { host, sent, fr } = setup()
		host.receive(OPEN)
		await flush()
		sent.length = 0
		fr.emit('external-link', { url: 'https://example.org' })
		fr.emit('relocate', { locator: { href: 'c2.xhtml' }, percentage: 0.5, atEnd: false, label: 'Two', page: { current: 2, total: 4 } })
		expect(sent).toEqual([
			{ type: 'externalLink', url: 'https://example.org' },
			{ type: 'relocate', locator: { href: 'c2.xhtml' }, percentage: 0.5, atEnd: false, label: 'Two', page: { current: 2, total: 4 } },
		])
	})
})

describe('navigation and settings', () => {
	it('handles goTo, next, prev', async () => {
		const { host, fr } = setup()
		host.receive(OPEN)
		await flush()
		host.receive({ type: 'goTo', href: 'c3.xhtml' })
		host.receive({ type: 'goTo', locator: { href: 'c2.xhtml' } })
		host.receive({ type: 'next' })
		host.receive({ type: 'prev' })
		expect(fr.handle.goTo).toHaveBeenNthCalledWith(1, 'c3.xhtml')
		expect(fr.handle.goTo).toHaveBeenNthCalledWith(2, { href: 'c2.xhtml' })
		expect(fr.calls).toEqual(['next', 'prev'])
	})

	it('applies live settings and e-ink mode', async () => {
		const { host, fr, eink } = setup()
		host.receive(OPEN)
		await flush()
		host.receive({ type: 'setSettings', settings: { theme: 'sepia', einkMode: true, flow: 'scrolled', fontSize: 140 } })
		expect(fr.handle.setTheme).toHaveBeenLastCalledWith('light')
		expect(fr.handle.setTypography).toHaveBeenLastCalledWith(expect.objectContaining({ fontSize: 140 }))
		expect(fr.handle.setLayout).toHaveBeenLastCalledWith(expect.objectContaining({ flow: 'scrolled' }))
		expect(eink.at(-1)).toEqual([true, false])
		host.receive({ type: 'setSettings', settings: { theme: 'dark' } })
		expect(fr.handle.setTheme).toHaveBeenLastCalledWith('dark')
		expect(eink.at(-1)).toEqual([true, true])
	})

	it('passes text colour, font and side margin to the reader', async () => {
		const { host, fr } = setup()
		host.receive(OPEN)
		await flush()
		host.receive({ type: 'setSettings', settings: { theme: 'black', textColor: '#ffb74d', fontFamily: 'serif', lineHeight: 1.9, sideMargin: 12 } })
		expect(fr.handle.setTheme).toHaveBeenLastCalledWith('black')
		expect(fr.handle.setTypography).toHaveBeenLastCalledWith(expect.objectContaining({ textColor: '#ffb74d', fontFamily: 'serif', lineHeight: 1.9 }))
		expect(fr.handle.setLayout).toHaveBeenLastCalledWith(expect.objectContaining({ gap: 12 }))
	})

	it('passes the text layout options to the reader', async () => {
		const { host, fr } = setup()
		host.receive(OPEN)
		await flush()
		// the defaults change nothing in the book
		host.receive({ type: 'setSettings', settings: { fontSize: 110 } })
		expect(fr.handle.setTypography).toHaveBeenLastCalledWith(expect.objectContaining({
			justify: false, hyphenate: false, paragraphSpacing: -1, textIndent: -1, wordSpacing: 0, letterSpacing: 0, overrideColors: false, darkImages: 'none',
		}))
		host.receive({ type: 'setSettings', settings: { justify: true, hyphenate: true, paragraphSpacing: 0.6, textIndent: 1.5, wordSpacing: 2, letterSpacing: 0.5, overrideColors: true, darkImages: 'invert' } })
		expect(fr.handle.setTypography).toHaveBeenLastCalledWith(expect.objectContaining({
			justify: true, hyphenate: true, paragraphSpacing: 0.6, textIndent: 1.5, wordSpacing: 2, letterSpacing: 0.5, overrideColors: true, darkImages: 'invert',
		}))
	})

	it('e-ink mode shows the black theme as dark and drops the text colour', async () => {
		const { host, fr, eink } = setup()
		host.receive(OPEN)
		await flush()
		host.receive({ type: 'setSettings', settings: { theme: 'black', textColor: '#ffb74d', einkMode: true } })
		expect(fr.handle.setTheme).toHaveBeenLastCalledWith('dark')
		expect(fr.handle.setTypography).toHaveBeenLastCalledWith(expect.objectContaining({ textColor: '' }))
		expect(eink.at(-1)).toEqual([true, true])
	})

	it('destroy tears the reader down', async () => {
		const { host, fr } = setup()
		host.receive(OPEN)
		await flush()
		host.receive({ type: 'destroy' })
		expect(fr.handle.destroy).toHaveBeenCalled()
		host.receive({ type: 'next' })
		expect(fr.calls).toEqual([])
	})
})

describe('taps and keys', () => {
	it('turns pages on side taps and reports the center', async () => {
		const { host, sent, fr } = setup()
		host.receive(OPEN)
		await flush()
		sent.length = 0
		fr.emit('tap', { zone: 'right' })
		fr.emit('tap', { zone: 'left' })
		fr.emit('tap', { zone: 'center' })
		expect(fr.calls).toEqual(['next', 'prev'])
		expect(sent).toEqual([{ type: 'tap', zone: 'center' }])
	})

	it('mirrors left/right for rtl books and swipes only for fixed layout', async () => {
		const { host, fr } = setup(fakeReader({ info: { isComic: true, rtl: true } }))
		host.receive(OPEN)
		await flush()
		fr.emit('tap', { zone: 'right' })
		host.handleKey('ArrowLeft')
		host.swipe(-100)
		expect(fr.calls).toEqual(['prev', 'next', 'prev'])
		const text = setup()
		text.host.receive(OPEN)
		await flush()
		text.host.swipe(-100)
		expect(text.fr.calls).toEqual([])
	})

	it('every tap opens the menu in scrolled text mode', async () => {
		const { host, sent, fr } = setup()
		host.receive({ ...OPEN, settings: { flow: 'scrolled' } })
		await flush()
		sent.length = 0
		fr.emit('tap', { zone: 'right' })
		fr.emit('tap', { zone: 'left' })
		fr.emit('tap', { zone: 'center' })
		expect(fr.calls).toEqual([])
		expect(sent).toEqual([{ type: 'tap', zone: 'center' }, { type: 'tap', zone: 'center' }, { type: 'tap', zone: 'center' }])
		// keys (also the volume keys) still scroll by one screen
		host.handleKey('ArrowRight')
		host.receive({ type: 'next' })
		expect(fr.calls).toEqual(['next', 'next'])
	})

	it('changes the chapter in scrolled text mode only by a swipe past the edge', async () => {
		const { host, sent, fr } = setup()
		host.receive({ ...OPEN, settings: { flow: 'scrolled' } })
		await flush()
		sent.length = 0
		// in the middle of the chapter: the drag only scrolls
		host.swipeVertical(-120, { atStart: false, atEnd: false })
		host.swipeVertical(120, { atStart: false, atEnd: false })
		// wrong direction at an edge: nothing
		host.swipeVertical(120, { atStart: false, atEnd: true })
		host.swipeVertical(-120, { atStart: true, atEnd: false })
		expect(fr.calls).toEqual([])
		// finger up at the end: next chapter; finger down at the start: previous chapter
		host.swipeVertical(-120, { atStart: false, atEnd: true })
		host.swipeVertical(120, { atStart: true, atEnd: false })
		expect(fr.calls).toEqual(['next', 'prev'])
		// a chapter shorter than the screen is at both edges
		host.swipeVertical(-120, { atStart: true, atEnd: true })
		host.swipeVertical(120, { atStart: true, atEnd: true })
		expect(fr.calls).toEqual(['next', 'prev', 'next', 'prev'])
		// never the menu or close gesture
		expect(sent).toEqual([])
	})

	it('ignores the chapter edge for paged text', async () => {
		const { host, sent, fr } = setup()
		host.receive(OPEN)
		await flush()
		sent.length = 0
		host.swipeVertical(-120, { atStart: true, atEnd: true })
		expect(fr.calls).toEqual([])
		expect(sent).toEqual([{ type: 'swipe', direction: 'up' }])
	})

	it('reports vertical swipes except in scrolled text mode and while zoomed', async () => {
		const { host, sent, zoom } = setup()
		host.swipeVertical(-120)
		expect(sent).toEqual([])
		host.receive(OPEN)
		await flush()
		sent.length = 0
		host.swipeVertical(-120)
		host.swipeVertical(150)
		expect(sent).toEqual([{ type: 'swipe', direction: 'up' }, { type: 'swipe', direction: 'down' }])
		sent.length = 0
		zoom.zoomed = true
		host.swipeVertical(-120)
		expect(sent).toEqual([])
		const scrolled = setup()
		scrolled.host.receive({ ...OPEN, settings: { flow: 'scrolled' } })
		await flush()
		scrolled.sent.length = 0
		scrolled.host.swipeVertical(-120)
		expect(scrolled.sent).toEqual([])
	})

	it('maps keys', async () => {
		const { host, fr } = setup()
		host.receive(OPEN)
		await flush()
		for (const k of ['ArrowRight', 'PageUp', ' ', 'ArrowUp', 'x']) {
			host.handleKey(k)
		}
		expect(fr.calls).toEqual(['next', 'prev', 'next', 'prev'])
	})
})

describe('comic zoom', () => {
	const COMIC = { ...OPEN, book: { ...OPEN.book, format: 'cbz' } }

	it('enables the gesture layer for comics only and disables it on destroy', async () => {
		const comic = setup(fakeReader({ info: { isComic: true, fixedLayout: true } }))
		comic.host.receive(COMIC)
		await flush()
		expect(comic.comicMode.at(-1)).toBe(true)
		comic.host.receive({ type: 'destroy' })
		expect(comic.comicMode.at(-1)).toBe(false)
		const text = setup()
		text.host.receive(OPEN)
		await flush()
		expect(text.comicMode.at(-1)).toBe(false)
	})

	it('while zoomed, taps only toggle the bars and swipes do not turn', async () => {
		const { host, sent, fr, zoom } = setup(fakeReader({ info: { isComic: true, fixedLayout: true } }))
		host.receive(COMIC)
		await flush()
		sent.length = 0
		zoom.zoomed = true
		host.tap('left')
		host.tap('right')
		host.swipe(-100)
		expect(fr.calls).toEqual([])
		expect(sent).toEqual([{ type: 'tap', zone: 'center' }, { type: 'tap', zone: 'center' }])
		expect(zoom.zoomed).toBe(true)
	})

	it('every page turn or jump resets the zoom first', async () => {
		const { host, fr, zoom } = setup(fakeReader({ info: { isComic: true, fixedLayout: true } }))
		host.receive(COMIC)
		await flush()
		for (const turn of [
			() => host.receive({ type: 'next' }),
			() => host.receive({ type: 'prev' }),
			() => host.handleKey('ArrowRight'),
			() => host.handleKey('PageUp'),
			() => host.receive({ type: 'goTo', href: 'p3' }),
			() => host.receive({ type: 'setSettings', settings: { comicZoom: 'fit-width' } }),
		]) {
			zoom.zoomed = true
			turn()
			expect(zoom.zoomed).toBe(false)
		}
		expect(fr.calls).toEqual(['next', 'prev', 'next', 'prev'])
		expect(fr.handle.setLayout).toHaveBeenLastCalledWith(expect.objectContaining({ comicZoom: 'fit-width' }))
	})

	it('passes the comic image filter to the layout', async () => {
		const { host, fr } = setup(fakeReader({ info: { isComic: true, fixedLayout: true } }))
		host.receive(COMIC)
		await flush()
		host.receive({ type: 'setSettings', settings: { comicBrightness: 130, comicContrast: 80, comicGrayscale: true } })
		expect(fr.handle.setLayout).toHaveBeenLastCalledWith(expect.objectContaining({ comicBrightness: 130, comicContrast: 80, comicGrayscale: true }))
	})

	it('a tap zone turns the page at fit zoom', async () => {
		const { host, fr } = setup(fakeReader({ info: { isComic: true, fixedLayout: true } }))
		host.receive(COMIC)
		await flush()
		host.tap('right')
		host.tap('left')
		expect(fr.calls).toEqual(['next', 'prev'])
	})
})

describe('annotations', () => {
	const HL = { id: '6f9619ff-8b86-4011-b42d-00c04fc964ff', cfi: 'epubcfi(/6/4!/4/2,/1:0,/1:9)', color: 'green', hasNote: true }

	it('reports whether the book supports annotations', async () => {
		const text = setup()
		text.host.receive(OPEN)
		await flush()
		expect(text.sent[0]).toMatchObject({ type: 'opened', info: { supportsAnnotations: true } })
		const comic = setup(fakeReader({ info: { isComic: true, fixedLayout: true } }))
		comic.host.receive({ ...OPEN, book: { ...OPEN.book, format: 'cbz' } })
		await flush()
		expect(comic.sent[0]).toMatchObject({ type: 'opened', info: { supportsAnnotations: false } })
	})

	it('keeps highlights sent before the book is open and draws them once it is', async () => {
		const { host, fr } = setup()
		host.receive({ type: 'setAnnotations', annotations: [HL] })
		host.receive(OPEN)
		expect(fr.handle.setAnnotations).not.toHaveBeenCalled()
		await flush()
		expect(fr.handle.setAnnotations).toHaveBeenLastCalledWith([HL])
	})

	it('updates highlights live and drops malformed entries', async () => {
		const { host, fr } = setup()
		host.receive(OPEN)
		await flush()
		host.receive({
			type: 'setAnnotations',
			annotations: [
				{ ...HL, color: 'red' },
				{ id: 'x', cfi: 'javascript:alert(1)' },
				{ id: 1, cfi: 'epubcfi(/6/2!/4)' },
				{ id: 'b', cfi: 'epubcfi(/6/2!/4)', hasNote: 'yes' },
			],
		})
		expect(fr.handle.setAnnotations).toHaveBeenLastCalledWith([
			{ ...HL, color: null },
			{ id: 'b', cfi: 'epubcfi(/6/2!/4)', color: null, hasNote: false },
		])
		host.receive({ type: 'setAnnotations', annotations: [] })
		expect(fr.handle.setAnnotations).toHaveBeenLastCalledWith([])
	})

	it('forwards selections and taps on highlights, clears the selection on request', async () => {
		const { host, sent, fr } = setup()
		host.receive(OPEN)
		await flush()
		sent.length = 0
		const rect = { left: 1, top: 2, right: 3, bottom: 4 }
		const locator = { href: 'c1.xhtml', locations: { cfi: HL.cfi, totalProgression: 0.2 } }
		fr.emit('selection', { text: 'Hello', cfi: HL.cfi, locator, rect })
		fr.emit('selection-clear', {})
		fr.emit('annotation-click', { id: HL.id, rect })
		expect(sent).toEqual([
			{ type: 'selection', text: 'Hello', cfi: HL.cfi, locator, rect },
			{ type: 'selectionClear' },
			{ type: 'annotationClick', id: HL.id, rect },
		])
		host.receive({ type: 'clearSelection' })
		expect(fr.handle.clearSelection).toHaveBeenCalled()
	})

	it('destroy forgets the highlights', async () => {
		const { host, fr } = setup()
		host.receive({ type: 'setAnnotations', annotations: [HL] })
		host.receive({ type: 'destroy' })
		host.receive(OPEN)
		await flush()
		expect(fr.handle.setAnnotations).toHaveBeenLastCalledWith([])
	})
})

describe('long strip', () => {
	it('passes the long strip layout to reader-core, reports it and leaves the gesture layer off', async () => {
		const comic = setup(fakeReader({ info: { isComic: true, fixedLayout: true, longstrip: true } }))
		comic.host.receive({ ...OPEN, book: { ...OPEN.book, format: 'cbz' }, settings: { comicLongstrip: true } })
		await flush()
		expect(comic.created[0].layout?.comicLongstrip).toBe(true)
		expect(comic.sent[0]).toMatchObject({ type: 'opened', info: { isComic: true, longstrip: true } })
		expect(comic.comicMode).toEqual([false, false])
	})

	it('switches the gesture layer when the long strip changes in the open comic', async () => {
		const comic = setup(fakeReader({ info: { isComic: true, fixedLayout: true } }))
		comic.host.receive({ ...OPEN, book: { ...OPEN.book, format: 'cbz' } })
		await flush()
		expect(comic.comicMode.at(-1)).toBe(true)
		comic.host.receive({ type: 'setSettings', settings: { comicLongstrip: true } })
		expect(comic.comicMode.at(-1)).toBe(false)
		comic.host.receive({ type: 'setSettings', settings: { comicLongstrip: false } })
		expect(comic.comicMode.at(-1)).toBe(true)
		// a text book never gets the gesture layer
		const text = setup()
		text.host.receive(OPEN)
		await flush()
		const before = text.comicMode.length
		text.host.receive({ type: 'setSettings', settings: { comicLongstrip: true } })
		expect(text.comicMode.length).toBe(before)
	})

	it('paged comics keep the gesture layer', async () => {
		const comic = setup(fakeReader({ info: { isComic: true, fixedLayout: true } }))
		comic.host.receive({ ...OPEN, book: { ...OPEN.book, format: 'cbz' } })
		await flush()
		expect(comic.created[0].layout?.comicLongstrip).toBe(false)
		expect(comic.sent[0]).toMatchObject({ info: { longstrip: false } })
		expect(comic.comicMode.at(-1)).toBe(true)
	})
})

describe('read aloud', () => {
	/**
	 * Fake TTS: blocks "1", "2", then the end of the book.
	 */
	function fakeTts() {
		const blocks = [{ lang: 'de', segments: [{ mark: '0', text: 'Eins.' }] }, { segments: [{ mark: '0', text: 'Zwei.' }] }]
		let i = -1
		const marks: string[] = []
		let stops = 0
		const api: TtsApi = {
			start: async () => blocks[i = 0] ?? null,
			next: async () => blocks[++i] ?? null,
			prev: async () => blocks[i = Math.max(0, i - 1)] ?? null,
			resume: async () => blocks[Math.max(i, 0)] ?? null,
			mark: (m) => { marks.push(m) },
			stop: () => { stops++ },
		}
		return { api, marks, stops: () => stops }
	}

	it('answers with blocks until the end of the book and forwards marks', async () => {
		const tts = fakeTts()
		const { host, sent } = setup(fakeReader(), tts.api)
		host.receive(OPEN)
		await flush()
		sent.length = 0
		host.receive({ type: 'tts', action: 'start' })
		await flush()
		host.receive({ type: 'ttsMark', mark: '0' })
		host.receive({ type: 'tts', action: 'next' })
		await flush()
		host.receive({ type: 'tts', action: 'next' })
		await flush()
		expect(sent).toEqual([
			{ type: 'ttsBlock', lang: 'de', segments: [{ mark: '0', text: 'Eins.' }] },
			{ type: 'ttsBlock', lang: undefined, segments: [{ mark: '0', text: 'Zwei.' }] },
			{ type: 'ttsEnd' },
		])
		expect(tts.marks).toEqual(['0'])
	})

	it('drops the answer of a request that was stopped meanwhile, and comics have nothing to read', async () => {
		const tts = fakeTts()
		const { host, sent } = setup(fakeReader(), tts.api)
		host.receive(OPEN)
		await flush()
		sent.length = 0
		const stopsAfterOpen = tts.stops() // opening a book also clears an old highlight
		host.receive({ type: 'tts', action: 'start' })
		host.receive({ type: 'tts', action: 'stop' })
		await flush()
		expect(sent).toEqual([])
		expect(tts.stops()).toBe(stopsAfterOpen + 1)

		const comic = setup(fakeReader({ info: { isComic: true, fixedLayout: true } }), fakeTts().api)
		comic.host.receive({ ...OPEN, book: { ...OPEN.book, format: 'cbz' } })
		await flush()
		comic.sent.length = 0
		comic.host.receive({ type: 'tts', action: 'start' })
		await flush()
		expect(comic.sent).toEqual([{ type: 'ttsEnd' }])
	})
})
