/* keys.ts

		Purpose:

		Description:

		History:
				Tue Sep 01 11:59:55 CST 2020, Created by leon

Copyright (C) 2020 Potix Corporation. All Rights Reserved.
*/

export namespace keys_global {
	/**
	 * A collection of constants for `KeyboardEvent.key` values, e.g.,
	 * `event.key == zKeys.ENTER`. A name is the standard key name in upper
	 * case (the keypad digits and operators share their value with
	 * the main keyboard's, because `key` does not tell them apart).
	 * @see {@link https://developer.mozilla.org/en-US/docs/Web/API/KeyboardEvent/key/Key_Values | Key Values}
	 * @since 9.5.0
	 */
	export enum zKeys {
		// Special values
		/** The `KeyboardEvent.key` value `'Unidentified'`. */
		UNIDENTIFIED = 'Unidentified',

		// Modifier keys
		/** The `KeyboardEvent.key` value `'Alt'`. */
		ALT = 'Alt',
		/** The `KeyboardEvent.key` value `'AltGraph'`. */
		ALTGRAPH = 'AltGraph',
		/** The `KeyboardEvent.key` value `'CapsLock'`. */
		CAPSLOCK = 'CapsLock',
		/** The `KeyboardEvent.key` value `'Control'`. */
		CONTROL = 'Control',
		/** The `KeyboardEvent.key` value `'Fn'`. */
		FN = 'Fn',
		/** The `KeyboardEvent.key` value `'FnLock'`. */
		FNLOCK = 'FnLock',
		/** The `KeyboardEvent.key` value `'Hyper'`. */
		HYPER = 'Hyper',
		/** The `KeyboardEvent.key` value `'Meta'`. */
		META = 'Meta',
		/** The `KeyboardEvent.key` value `'NumLock'`. */
		NUMLOCK = 'NumLock',
		/** The `KeyboardEvent.key` value `'ScrollLock'`. */
		SCROLLLOCK = 'ScrollLock',
		/** The `KeyboardEvent.key` value `'Shift'`. */
		SHIFT = 'Shift',
		/** The `KeyboardEvent.key` value `'Super'`. */
		SUPER = 'Super',
		/** The `KeyboardEvent.key` value `'Symbol'`. */
		SYMBOL = 'Symbol',
		/** The `KeyboardEvent.key` value `'SymbolLock'`. */
		SYMBOLLOCK = 'SymbolLock',

		// Whitespace keys
		/** The `KeyboardEvent.key` value `'Enter'`. */
		ENTER = 'Enter',
		/** The `KeyboardEvent.key` value `'Tab'`. */
		TAB = 'Tab',
		/** The space key, whose `KeyboardEvent.key` value is `' '`. */
		SPACE = ' ',

		// Navigation keys
		/** The `KeyboardEvent.key` value `'ArrowDown'`. */
		ARROWDOWN = 'ArrowDown',
		/** The `KeyboardEvent.key` value `'ArrowLeft'`. */
		ARROWLEFT = 'ArrowLeft',
		/** The `KeyboardEvent.key` value `'ArrowRight'`. */
		ARROWRIGHT = 'ArrowRight',
		/** The `KeyboardEvent.key` value `'ArrowUp'`. */
		ARROWUP = 'ArrowUp',
		/** The `KeyboardEvent.key` value `'End'`. */
		END = 'End',
		/** The `KeyboardEvent.key` value `'Home'`. */
		HOME = 'Home',
		/** The `KeyboardEvent.key` value `'PageDown'`. */
		PAGEDOWN = 'PageDown',
		/** The `KeyboardEvent.key` value `'PageUp'`. */
		PAGEUP = 'PageUp',

		// Editing keys
		/** The `KeyboardEvent.key` value `'Backspace'`. */
		BACKSPACE = 'Backspace',
		/** The `KeyboardEvent.key` value `'Clear'`. */
		CLEAR = 'Clear',
		/** The `KeyboardEvent.key` value `'Copy'`. */
		COPY = 'Copy',
		/** The `KeyboardEvent.key` value `'CrSel'`. */
		CRSEL = 'CrSel',
		/** The `KeyboardEvent.key` value `'Cut'`. */
		CUT = 'Cut',
		/** The `KeyboardEvent.key` value `'Delete'`. */
		DELETE = 'Delete',
		/** The `KeyboardEvent.key` value `'EraseEof'`. */
		ERASEEOF = 'EraseEof',
		/** The `KeyboardEvent.key` value `'ExSel'`. */
		EXSEL = 'ExSel',
		/** The `KeyboardEvent.key` value `'Insert'`. */
		INSERT = 'Insert',
		/** The `KeyboardEvent.key` value `'Paste'`. */
		PASTE = 'Paste',
		/** The `KeyboardEvent.key` value `'Redo'`. */
		REDO = 'Redo',
		/** The `KeyboardEvent.key` value `'Undo'`. */
		UNDO = 'Undo',

		// UI keys
		/** The `KeyboardEvent.key` value `'Accept'`. */
		ACCEPT = 'Accept',
		/** The `KeyboardEvent.key` value `'Again'`. */
		AGAIN = 'Again',
		/** The `KeyboardEvent.key` value `'Attn'`. */
		ATTN = 'Attn',
		/** The `KeyboardEvent.key` value `'Cancel'`. */
		CANCEL = 'Cancel',
		/** The `KeyboardEvent.key` value `'ContextMenu'`. */
		CONTEXTMENU = 'ContextMenu',
		/** The `KeyboardEvent.key` value `'Escape'`. */
		ESCAPE = 'Escape',
		/** The `KeyboardEvent.key` value `'Execute'`. */
		EXECUTE = 'Execute',
		/** The `KeyboardEvent.key` value `'Find'`. */
		FIND = 'Find',
		/** The `KeyboardEvent.key` value `'Finish'`. */
		FINISH = 'Finish',
		/** The `KeyboardEvent.key` value `'Help'`. */
		HELP = 'Help',
		/** The `KeyboardEvent.key` value `'Pause'`. */
		PAUSE = 'Pause',
		/** The `KeyboardEvent.key` value `'Play'`. */
		PLAY = 'Play',
		/** The `KeyboardEvent.key` value `'Props'`. */
		PROPS = 'Props',
		/** The `KeyboardEvent.key` value `'Select'`. */
		SELECT = 'Select',
		/** The `KeyboardEvent.key` value `'ZoomIn'`. */
		ZOOMIN = 'ZoomIn',
		/** The `KeyboardEvent.key` value `'ZoomOut'`. */
		ZOOMOUT = 'ZoomOut',

		// Device keys
		/** The `KeyboardEvent.key` value `'BrightnessDown'`. */
		BRIGHTNESSDOWN = 'BrightnessDown',
		/** The `KeyboardEvent.key` value `'BrightnessUp'`. */
		BRIGHTNESSUP = 'BrightnessUp',
		/** The `KeyboardEvent.key` value `'Eject'`. */
		EJECT = 'Eject',
		/** The `KeyboardEvent.key` value `'LogOff'`. */
		LOGOFF = 'LogOff',
		/** The `KeyboardEvent.key` value `'Power'`. */
		POWER = 'Power',
		/** The `KeyboardEvent.key` value `'PowerOff'`. */
		POWEROFF = 'PowerOff',
		/** The `KeyboardEvent.key` value `'PrintScreen'`. */
		PRINTSCREEN = 'PrintScreen',
		/** The `KeyboardEvent.key` value `'Hibernate'`. */
		HIBERNATE = 'Hibernate',
		/** The `KeyboardEvent.key` value `'Standby'`. */
		STANDBY = 'Standby',
		/** The `KeyboardEvent.key` value `'WakeUp'`. */
		WAKEUP = 'WakeUp',

		// Common IME keys
		/** The `KeyboardEvent.key` value `'AllCandidates'`. */
		ALLCANDIDATES = 'AllCandidates',
		/** The `KeyboardEvent.key` value `'Alphanumeric'`. */
		ALPHANUMERIC = 'Alphanumeric',
		/** The `KeyboardEvent.key` value `'CodeInput'`. */
		CODEINPUT = 'CodeInput',
		/** The `KeyboardEvent.key` value `'Compose'`. */
		COMPOSE = 'Compose',
		/** The `KeyboardEvent.key` value `'Convert'`. */
		CONVERT = 'Convert',
		/** The `KeyboardEvent.key` value `'Dead'`. */
		DEAD = 'Dead',
		/** The `KeyboardEvent.key` value `'FinalMode'`. */
		FINALMODE = 'FinalMode',
		/** The `KeyboardEvent.key` value `'GroupFirst'`. */
		GROUPFIRST = 'GroupFirst',
		/** The `KeyboardEvent.key` value `'GroupLast'`. */
		GROUPLAST = 'GroupLast',
		/** The `KeyboardEvent.key` value `'GroupNext'`. */
		GROUPNEXT = 'GroupNext',
		/** The `KeyboardEvent.key` value `'GroupPrevious'`. */
		GROUPPREVIOUS = 'GroupPrevious',
		/** The `KeyboardEvent.key` value `'ModeChange'`. */
		MODECHANGE = 'ModeChange',
		/** The `KeyboardEvent.key` value `'NextCandidate'`. */
		NEXTCANDIDATE = 'NextCandidate',
		/** The `KeyboardEvent.key` value `'NonConvert'`. */
		NONCONVERT = 'NonConvert',
		/** The `KeyboardEvent.key` value `'PreviousCandidate'`. */
		PREVIOUSCANDIDATE = 'PreviousCandidate',
		/** The `KeyboardEvent.key` value `'Process'`. */
		PROCESS = 'Process',
		/** The `KeyboardEvent.key` value `'SingleCandidate'`. */
		SINGLECANDIDATE = 'SingleCandidate',

		// Korean keyboards only
		/** The `KeyboardEvent.key` value `'HangulMode'`. */
		HANGULMODE = 'HangulMode',
		/** The `KeyboardEvent.key` value `'HanjaMode'`. */
		HANJAMODE = 'HanjaMode',
		/** The `KeyboardEvent.key` value `'JunjaMode'`. */
		JUNJAMODE = 'JunjaMode',

		// Japanese keyboards only
		/** The `KeyboardEvent.key` value `'Eisu'`. */
		EISU = 'Eisu',
		/** The `KeyboardEvent.key` value `'Hankaku'`. */
		HANKAKU = 'Hankaku',
		/** The `KeyboardEvent.key` value `'Hiragana'`. */
		HIRAGANA = 'Hiragana',
		/** The `KeyboardEvent.key` value `'HiraganaKatakana'`. */
		HIRAGANAKATAKANA = 'HiraganaKatakana',
		/** The `KeyboardEvent.key` value `'KanaMode'`. */
		KANAMODE = 'KanaMode',
		/** The `KeyboardEvent.key` value `'KanjiMode'`. */
		KANJIMODE = 'KanjiMode',
		/** The `KeyboardEvent.key` value `'Katakana'`. */
		KATAKANA = 'Katakana',
		/** The `KeyboardEvent.key` value `'Romaji'`. */
		ROMAJI = 'Romaji',
		/** The `KeyboardEvent.key` value `'Zenkaku'`. */
		ZENKAKU = 'Zenkaku',
		/**
		 * The Zenkaku/Hankaku (full-width/half-width) toggle key. Its value differs from the
		 * standard `KeyboardEvent.key` value `'ZenkakuHankaku'`, so it never matches.
		 */
		ZENKAKUHANAKU = 'ZenkakuHanaku',

		// Skip: Dead keycodes for Linux

		// Function keys
		/** The `KeyboardEvent.key` value `'F1'`. */
		F1 = 'F1',
		/** The `KeyboardEvent.key` value `'F2'`. */
		F2 = 'F2',
		/** The `KeyboardEvent.key` value `'F3'`. */
		F3 = 'F3',
		/** The `KeyboardEvent.key` value `'F4'`. */
		F4 = 'F4',
		/** The `KeyboardEvent.key` value `'F5'`. */
		F5 = 'F5',
		/** The `KeyboardEvent.key` value `'F6'`. */
		F6 = 'F6',
		/** The `KeyboardEvent.key` value `'F7'`. */
		F7 = 'F7',
		/** The `KeyboardEvent.key` value `'F8'`. */
		F8 = 'F8',
		/** The `KeyboardEvent.key` value `'F9'`. */
		F9 = 'F9',
		/** The `KeyboardEvent.key` value `'F10'`. */
		F10 = 'F10',
		/** The `KeyboardEvent.key` value `'F11'`. */
		F11 = 'F11',
		/** The `KeyboardEvent.key` value `'F12'`. */
		F12 = 'F12',
		/** The `KeyboardEvent.key` value `'F13'`. */
		F13 = 'F13',
		/** The `KeyboardEvent.key` value `'F14'`. */
		F14 = 'F14',
		/** The `KeyboardEvent.key` value `'F15'`. */
		F15 = 'F15',
		/** The `KeyboardEvent.key` value `'F16'`. */
		F16 = 'F16',
		/** The `KeyboardEvent.key` value `'F17'`. */
		F17 = 'F17',
		/** The `KeyboardEvent.key` value `'F18'`. */
		F18 = 'F18',
		/** The `KeyboardEvent.key` value `'F19'`. */
		F19 = 'F19',
		/** The `KeyboardEvent.key` value `'F20'`. */
		F20 = 'F20',
		/** The `KeyboardEvent.key` value `'Soft1'`. */
		SOFT1 = 'Soft1',
		/** The `KeyboardEvent.key` value `'Soft2'`. */
		SOFT2 = 'Soft2',
		/** The `KeyboardEvent.key` value `'Soft3'`. */
		SOFT3 = 'Soft3',
		/** The `KeyboardEvent.key` value `'Soft4'`. */
		SOFT4 = 'Soft4',

		// Phone keys
		/** The `KeyboardEvent.key` value `'AppSwitch'`. */
		APPSWITCH = 'AppSwitch',
		/** The `KeyboardEvent.key` value `'Call'`. */
		CALL = 'Call',
		/** The `KeyboardEvent.key` value `'Camera'`. */
		CAMERA = 'Camera',
		/** The `KeyboardEvent.key` value `'CameraFocus'`. */
		CAMERAFOCUS = 'CameraFocus',
		/** The `KeyboardEvent.key` value `'EndCall'`. */
		ENDCALL = 'EndCall',
		/** The `KeyboardEvent.key` value `'GoBack'`. */
		GOBACK = 'GoBack',
		/** The `KeyboardEvent.key` value `'GoHome'`. */
		GOHOME = 'GoHome',
		/** The `KeyboardEvent.key` value `'HeadsetHook'`. */
		HEADSETHOOK = 'HeadsetHook',
		/** The `KeyboardEvent.key` value `'LastNumberRedial'`. */
		LASTNUMBERREDIAL = 'LastNumberRedial',
		/** The `KeyboardEvent.key` value `'Notification'`. */
		NOTIFICATION = 'Notification',
		/** The `KeyboardEvent.key` value `'MannerMode'`. */
		MANNERMODE = 'MannerMode',
		/** The `KeyboardEvent.key` value `'VoiceDial'`. */
		VOICEDIAL = 'VoiceDial',

		// Multimedia keys
		/** The `KeyboardEvent.key` value `'ChannelDown'`. */
		CHANNELDOWN = 'ChannelDown',
		/** The `KeyboardEvent.key` value `'ChannelUp'`. */
		CHANNELUP = 'ChannelUp',
		/** The `KeyboardEvent.key` value `'MediaFastForward'`. */
		MEDIAFASTFORWARD = 'MediaFastForward',
		/** The `KeyboardEvent.key` value `'MediaPause'`. */
		MEDIAPAUSE = 'MediaPause',
		/** The `KeyboardEvent.key` value `'MediaPlay'`. */
		MEDIAPLAY = 'MediaPlay',
		/** The `KeyboardEvent.key` value `'MediaPlayPause'`. */
		MEDIAPLAYPAUSE = 'MediaPlayPause',
		/** The `KeyboardEvent.key` value `'MediaRecord'`. */
		MEDIARECORD = 'MediaRecord',
		/** The `KeyboardEvent.key` value `'MediaRewind'`. */
		MEDIAREWIND = 'MediaRewind',
		/** The `KeyboardEvent.key` value `'MediaStop'`. */
		MEDIASTOP = 'MediaStop',
		/** The `KeyboardEvent.key` value `'MediaTrackNext'`. */
		MEDIATRACKNEXT = 'MediaTrackNext',
		/** The `KeyboardEvent.key` value `'MediaTrackPrevious'`. */
		MEDIATRACKPREVIOUS = 'MediaTrackPrevious',

		// Audio control keys
		/** The `KeyboardEvent.key` value `'AudioBalanceLeft'`. */
		AUDIOBALANCELEFT = 'AudioBalanceLeft',
		/** The `KeyboardEvent.key` value `'AudioBalanceRight'`. */
		AUDIOBALANCERIGHT = 'AudioBalanceRight',
		/** The `KeyboardEvent.key` value `'AudioBassDown'`. */
		AUDIOBASSDOWN = 'AudioBassDown',
		/** The `KeyboardEvent.key` value `'AudioBassBoostDown'`. */
		AUDIOBASSBOOSTDOWN = 'AudioBassBoostDown',
		/** The `KeyboardEvent.key` value `'AudioBassBoostToggle'`. */
		AUDIOBASSBOOSTTOGGLE = 'AudioBassBoostToggle',
		/** The `KeyboardEvent.key` value `'AudioBassBoostUp'`. */
		AUDIOBASSBOOSTUP = 'AudioBassBoostUp',
		/** The `KeyboardEvent.key` value `'AudioBassUp'`. */
		AUDIOBASSUP = 'AudioBassUp',
		/** The `KeyboardEvent.key` value `'AudioFaderFront'`. */
		AUDIOFADERFRONT = 'AudioFaderFront',
		/** The `KeyboardEvent.key` value `'AudioFaderRear'`. */
		AUDIOFADERREAR = 'AudioFaderRear',
		/** The `KeyboardEvent.key` value `'AudioSurroundModeNext'`. */
		AUDIOSURROUNDMODENEXT = 'AudioSurroundModeNext',
		/** The `KeyboardEvent.key` value `'AudioTrebleDown'`. */
		AUDIOTREBLEDOWN = 'AudioTrebleDown',
		/** The `KeyboardEvent.key` value `'AudioTrebleUp'`. */
		AUDIOTREBLEUP = 'AudioTrebleUp',
		/** The `KeyboardEvent.key` value `'AudioVolumeDown'`. */
		AUDIOVOLUMEDOWN = 'AudioVolumeDown',
		/** The `KeyboardEvent.key` value `'AudioVolumeMute'`. */
		AUDIOVOLUMEMUTE = 'AudioVolumeMute',
		/** The `KeyboardEvent.key` value `'AudioVolumeUp'`. */
		AUDIOVOLUMEUP = 'AudioVolumeUp',
		/** The `KeyboardEvent.key` value `'MicrophoneToggle'`. */
		MICROPHONETOGGLE = 'MicrophoneToggle',
		/** The `KeyboardEvent.key` value `'MicrophoneVolumeDown'`. */
		MICROPHONEVOLUMEDOWN = 'MicrophoneVolumeDown',
		/** The `KeyboardEvent.key` value `'MicrophoneVolumeMute'`. */
		MICROPHONEVOLUMEMUTE = 'MicrophoneVolumeMute',
		/** The `KeyboardEvent.key` value `'MicrophoneVolumeUp'`. */
		MICROPHONEVOLUMEUP = 'MicrophoneVolumeUp',

		// Document keys
		/** The `KeyboardEvent.key` value `'Close'`. */
		CLOSE = 'Close',
		/** The `KeyboardEvent.key` value `'New'`. */
		NEW = 'New',
		/** The `KeyboardEvent.key` value `'Open'`. */
		OPEN = 'Open',
		/** The `KeyboardEvent.key` value `'Print'`. */
		PRINT = 'Print',
		/** The `KeyboardEvent.key` value `'Save'`. */
		SAVE = 'Save',
		/** The `KeyboardEvent.key` value `'SpellCheck'`. */
		SPELLCHECK = 'SpellCheck',
		/** The `KeyboardEvent.key` value `'MailForward'`. */
		MAILFORWARD = 'MailForward',
		/** The `KeyboardEvent.key` value `'MailReply'`. */
		MAILREPLY = 'MailReply',
		/** The `KeyboardEvent.key` value `'MailSend'`. */
		MAILSEND = 'MailSend',

		// Skip: TV control keys, Media controller keys, Speech recognition keys, Application selector keys

		// Browser control keys
		/** The `KeyboardEvent.key` value `'BrowserBack'`. */
		BROWSERBACK = 'BrowserBack',
		/** The `KeyboardEvent.key` value `'BrowserFavorites'`. */
		BROWSERFAVORITES = 'BrowserFavorites',
		/** The `KeyboardEvent.key` value `'BrowserForward'`. */
		BROWSERFORWARD = 'BrowserForward',
		/** The `KeyboardEvent.key` value `'BrowserHome'`. */
		BROWSERHOME = 'BrowserHome',
		/** The `KeyboardEvent.key` value `'BrowserRefresh'`. */
		BROWSERREFRESH = 'BrowserRefresh',
		/** The `KeyboardEvent.key` value `'BrowserSearch'`. */
		BROWSERSEARCH = 'BrowserSearch',
		/** The `KeyboardEvent.key` value `'BrowserStop'`. */
		BROWSERSTOP = 'BrowserStop',

		// Numeric keypad keys
		/** The `KeyboardEvent.key` value `'Decimal'`. */
		DECIMAL = 'Decimal',
		/** The `KeyboardEvent.key` value `'Key11'`. */
		KEY11 = 'Key11',
		/** The `KeyboardEvent.key` value `'Key12'`. */
		KEY12 = 'Key12',
		/** The numeric keypad key whose `KeyboardEvent.key` value is `'*'`. */
		MULTIPLY = '*',
		/** The numeric keypad key whose `KeyboardEvent.key` value is `'+'`. */
		ADD = '+',
	//	CLEAR = 'Clear', // already defined in Editing keys
		/** The numeric keypad key whose `KeyboardEvent.key` value is `'/'`. */
		DIVIDE = '/',
		/** The numeric keypad key whose `KeyboardEvent.key` value is `'-'`. */
		SUBTRACT = '-',
		/** The `KeyboardEvent.key` value `'Separator'`. */
		SEPARATOR = 'Separator',
		/** The numeric keypad digit key, whose `KeyboardEvent.key` value is `'0'`. */
		NUMPAD0 = '0',
		/** The numeric keypad digit key, whose `KeyboardEvent.key` value is `'1'`. */
		NUMPAD1 = '1',
		/** The numeric keypad digit key, whose `KeyboardEvent.key` value is `'2'`. */
		NUMPAD2 = '2',
		/** The numeric keypad digit key, whose `KeyboardEvent.key` value is `'3'`. */
		NUMPAD3 = '3',
		/** The numeric keypad digit key, whose `KeyboardEvent.key` value is `'4'`. */
		NUMPAD4 = '4',
		/** The numeric keypad digit key, whose `KeyboardEvent.key` value is `'5'`. */
		NUMPAD5 = '5',
		/** The numeric keypad digit key, whose `KeyboardEvent.key` value is `'6'`. */
		NUMPAD6 = '6',
		/** The numeric keypad digit key, whose `KeyboardEvent.key` value is `'7'`. */
		NUMPAD7 = '7',
		/** The numeric keypad digit key, whose `KeyboardEvent.key` value is `'8'`. */
		NUMPAD8 = '8',
		/** The numeric keypad digit key, whose `KeyboardEvent.key` value is `'9'`. */
		NUMPAD9 = '9',
	}
}
zk.copy(window, keys_global);