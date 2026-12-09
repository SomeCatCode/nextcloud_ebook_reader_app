/**
 * SPDX-FileCopyrightText: 2026 Felix Kurth
 * SPDX-License-Identifier: LicenseRef-Proprietary
 *
 * Bridge protocol v1 (mirror of app/src/main/java/.../reader/ReaderBridge.kt, docs/CONTRACTS.md section 6).
 */
import type { ReaderAnnotation, ReaderLocator } from '../../third_party/nextcloud_ebook_reader/packages/reader-core/src/types.ts'

export const PROTOCOL_VERSION = 1

export interface ReaderSettings {
	/** `black` = dark theme with a black background */
	theme: 'auto' | 'light' | 'dark' | 'sepia' | 'black'
	fontSize: number
	/** CSS font family (`serif`, `sans-serif`); empty = the font of the book */
	fontFamily: string
	lineHeight: number
	/** Space above and below the text in px */
	margin: number
	/** Space at the left and right of the text in percent of the width (text books) */
	sideMargin: number
	/** Text colour as `#rrggbb`; empty = the colour of the theme */
	textColor: string
	/** Justified paragraphs; false = the alignment of the book */
	justify: boolean
	/** Automatic hyphenation; false = the hyphenation of the book */
	hyphenate: boolean
	/** Space between paragraphs in em; negative = the space of the book */
	paragraphSpacing: number
	/** Indent of the first line of a paragraph in em; negative = the indent of the book */
	textIndent: number
	/** Additional space between words in px; 0 = normal */
	wordSpacing: number
	/** Additional space between characters in px; 0 = normal */
	letterSpacing: number
	/** The colours of the theme also replace the colours of the book on the light theme */
	overrideColors: boolean
	/** Images of text books on the dark themes */
	darkImages: 'none' | 'dim' | 'invert'
	flow: 'paginated' | 'scrolled'
	maxColumns: number
	comicSpread: 'single' | 'double'
	comicRtl: boolean
	comicZoom: 'fit-page' | 'fit-width'
	/** Comics: long strip (webtoon), seamless vertical scroll; set per book by Kotlin (book flag), never stored as default */
	comicLongstrip: boolean
	/** Comics: brightness of the page images in percent (50-200) */
	comicBrightness: number
	/** Comics: contrast of the page images in percent (50-200) */
	comicContrast: number
	/** Comics: page images in grayscale */
	comicGrayscale: boolean
	einkMode: boolean
}

export const DEFAULT_SETTINGS: ReaderSettings = {
	theme: 'auto',
	fontSize: 100,
	fontFamily: '',
	lineHeight: 1.6,
	margin: 48,
	sideMargin: 7,
	textColor: '',
	justify: false,
	hyphenate: false,
	paragraphSpacing: -1,
	textIndent: -1,
	wordSpacing: 0,
	letterSpacing: 0,
	overrideColors: false,
	darkImages: 'none',
	flow: 'paginated',
	maxColumns: 2,
	comicSpread: 'single',
	comicRtl: false,
	comicZoom: 'fit-page',
	comicLongstrip: false,
	comicBrightness: 100,
	comicContrast: 100,
	comicGrayscale: false,
	einkMode: false,
}

export type BookSourceMsg =
	| { type: 'file', url?: string, fileName: string }
	| { type: 'remote-zip', name: string, entriesUrl?: string, itemUrl?: string }
	| { type: 'remote-comic', name: string, pagesUrl?: string, pageUrl?: string }

export interface BookRefMsg {
	accountId: string
	fileId: number
	format: string
	title?: string
}

export type HostToReaderMsg =
	| { type: 'open', book: BookRefMsg, source: BookSourceMsg, initialLocator?: ReaderLocator | null, settings?: Partial<ReaderSettings> }
	| { type: 'goTo', locator?: ReaderLocator | null, href?: string | null }
	| { type: 'next' }
	| { type: 'prev' }
	| { type: 'setSettings', settings: Partial<ReaderSettings> }
	/** Highlights to draw (reflowable books); kept across re-opens until `destroy` */
	| { type: 'setAnnotations', annotations: ReaderAnnotation[] }
	| { type: 'clearSelection' }
	/** Read aloud: `start` from the visible page, `next`/`prev` paragraph, `resume` the current one, `stop` */
	| { type: 'tts', action: 'start' | 'next' | 'prev' | 'resume' | 'stop' }
	/** Android started speaking the segment with this mark: highlight the sentence and turn to it */
	| { type: 'ttsMark', mark: string }
	| { type: 'destroy' }

export type ErrorCode = 'open-failed' | 'unsupported-format' | 'network' | 'unauthorized' | 'reader'

export interface TocItemMsg {
	label: string
	href: string
	subitems: TocItemMsg[]
}

/** Rectangle in CSS px relative to the reader page */
export interface RectMsg {
	left: number
	top: number
	right: number
	bottom: number
}

export type ReaderToHostMsg =
	| { type: 'ready', protocol: number }
	| { type: 'opened', info: { title?: string, authors: string[], language?: string, isComic: boolean, fixedLayout: boolean, rtl: boolean, pageCount: number, longstrip: boolean, supportsAnnotations: boolean } }
	| { type: 'relocate', locator: ReaderLocator, percentage: number, atEnd?: boolean, label?: string, page?: { current: number, total: number } }
	| { type: 'toc', items: TocItemMsg[] }
	| { type: 'externalLink', url: string }
	| { type: 'tap', zone: 'left' | 'center' | 'right' }
	/** Vertical swipe of the page (paginated text and fit pages only): up = menu, down = close */
	| { type: 'swipe', direction: 'up' | 'down' }
	| { type: 'selection', text: string, cfi: string, locator: ReaderLocator, rect: RectMsg }
	| { type: 'selectionClear' }
	| { type: 'annotationClick', id: string, rect: RectMsg }
	/** Next paragraph to read aloud (answer to `tts`): sentences with their mark, language of the text if known */
	| { type: 'ttsBlock', lang?: string, segments: { mark: string | null, text: string }[] }
	/** Nothing more to read (end of the book, or no text) */
	| { type: 'ttsEnd' }
	| { type: 'error', code: ErrorCode, message: string }
