/* Audio.ts

	Purpose:

	Description:

	History:
		Thu Mar 26 11:59:09     2009, Created by tomyeh

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
var _STOP = 0,
	_PLAY = 1,
	_PAUSE = 2,
	_ENDED = 3;

function _invoke(wgt: zul.med.Audio, fn: 'pause' | 'play' | 'stop'): void {
	// Note: setSrc will rerender, so we need to delay the invocation of play
	if (wgt._isUnbinded)
		_invoke2(wgt, fn);
	else
		setTimeout(function () {
			_invoke2(wgt, fn);
		}, 200);
}
function _invoke2(wgt: zul.med.Audio, fn: 'pause' | 'play' | 'stop'): void {
	var n = wgt.$n();
	if (n) {
		try {
			if (fn === 'stop') {
				n.pause();
				n.currentTime = 0;
				wgt._fireOnStateChange(_STOP);
			} else
				void n[fn]();
		} catch (e) {
			// Do not show alert if the browser did not support the source format.
			/* if (!wgt._isUnbinded)
				jq.alert(msgzul.NO_AUDIO_SUPPORT + '\n' + e.message); */
			zk.debugLog((e as Error).message || e as string);
		}
	}
}

/**
 * An audio clip.
 *
 * An extension to XUL.
 * Only works for browsers supporting HTML5 audio tag (since ZK 7.0.0).
 *
 * The corresponding Java class is `org.zkoss.zul.Audio`. It fires `onStateChange`
 * to the server when the playing state changes: `0` stopped, `1` playing, `2` paused
 * and `3` ended.
 */
@zk.WrapClass('zul.med.Audio')
export class Audio extends zul.Widget<HTMLAudioElement> {
	/** @internal */
	_src?: string[];
	/** @internal */
	_autoplay?: boolean;
	/** @internal */
	_preload?: string;
	/** @internal */
	_controls?: boolean;
	/** @internal */
	_loop?: boolean;
	/** @internal */
	_muted?: boolean;
	/** @internal */
	_isUnbinded?: boolean;

	/**
	 * Returns the src.
	 * @returns the URLs of the audio sources; `undefined` if not set. Each one becomes a
	 * `source` element, with the MIME type guessed from the extension (`mp3`, `ogg`,
	 * otherwise `wav`).
	 * @defaultValue `undefined` (the server's empty array)
	 * @see {@link setSrc}
	 */
	getSrc(): string[] | undefined {
		return this._src;
	}

	/**
	 * Sets the src, and re-renders the audio if it is changed.
	 * @param src - the URLs of the audio sources
	 * @param opts - `force` to re-render even if the value is unchanged.
	 * @see {@link getSrc}
	 */
	setSrc(src: string[], opts?: Record<string, boolean>): this {
		const o = this._src;
		this._src = src;

		if (o !== src || opts?.force) {
			this.rerender();
		}

		return this;
	}

	/**
	 * Returns the src; it is the `src` property under another name, for stateless to
	 * treat the content as `src`.
	 * @returns the URLs of the audio sources; `undefined` if not set.
	 * @see {@link getSrc}
	 */
	getContent(): string[] | undefined {
		return this.getSrc();
	}

	/**
	 * Sets the src; it is {@link setSrc} under another name, for stateless to treat the
	 * content as `src`.
	 * @param content - the URLs of the audio sources
	 * @param opts - `force` to re-render even if the value is unchanged.
	 * @see {@link getContent}
	 */
	setContent(content: string[], opts?: Record<string, boolean>): this {
		return this.setSrc(content, opts);
	}

	/**
	 * Returns whether to auto start playing the audio.
	 * @returns `true` if the audio starts playing automatically.
	 * @defaultValue `false`
	 * @see {@link setAutoplay}
	 */
	isAutoplay(): boolean {
		return !!this._autoplay;
	}

	/**
	 * Sets whether to auto start playing the audio.
	 * @param autoplay - whether to play automatically
	 * @param opts - `force` to update even if the value is unchanged.
	 * @see {@link isAutoplay}
	 */
	setAutoplay(autoplay: boolean, opts?: Record<string, boolean>): this {
		const o = this._autoplay;
		this._autoplay = autoplay;

		if (o !== autoplay || opts?.force) {
			var n = this.$n();
			if (n) n.autoplay = autoplay;
		}

		return this;
	}

	/**
	 * Returns whether and how the audio should be loaded.
	 * @returns `none`, `metadata` or `auto`; `undefined` if not set, in which case the
	 * browser decides.
	 * @defaultValue `undefined` (the server's `null`)
	 * @see {@link setPreload}
	 * @since 7.0.0
	 */
	getPreload(): string | undefined {
		return this._preload;
	}

	/**
	 * Sets whether and how the audio should be loaded, as the `preload` attribute of the
	 * HTML `audio` element.
	 * @param preload - `none` to not load, `metadata` to load the metadata only or `auto`
	 * to load the whole audio; an empty string leaves it to the browser. The server
	 * normalizes any other value to `auto`.
	 * @param opts - `force` to update even if the value is unchanged.
	 * @see {@link getPreload}
	 * @since 7.0.0
	 */
	setPreload(preload: 'none' | 'metadata' | 'auto' | '', opts?: Record<string, boolean>): this {
		const o = this._preload;
		this._preload = preload;

		if (o !== preload || opts?.force) {
			var n = this.$n();
			if (n && preload !== undefined) n.preload = preload;
		}

		return this;
	}

	/**
	 * Returns whether to display the audio controls.
	 * @returns `true` if the controls are displayed.
	 * @defaultValue `false`
	 * @see {@link setControls}
	 * @since 7.0.0
	 */
	isControls(): boolean {
		return !!this._controls;
	}

	/**
	 * Sets whether to display the audio controls.
	 * @param controls - whether to display the controls
	 * @param opts - `force` to update even if the value is unchanged.
	 * @see {@link isControls}
	 * @since 7.0.0
	 */
	setControls(controls: boolean, opts?: Record<string, boolean>): this {
		const o = this._controls;
		this._controls = controls;

		if (o !== controls || opts?.force) {
			var n = this.$n();
			if (n) n.controls = controls;
		}

		return this;
	}

	/**
	 * Returns whether to play the audio repeatedly.
	 * @returns `true` if the audio loops.
	 * @defaultValue `false`
	 * @see {@link setLoop}
	 */
	isLoop(): boolean {
		return !!this._loop;
	}

	/**
	 * Sets whether to play the audio repeatedly.
	 * @param loop - whether to loop
	 * @param opts - `force` to update even if the value is unchanged.
	 * @see {@link isLoop}
	 */
	setLoop(loop: boolean, opts?: Record<string, boolean>): this {
		const o = this._loop;
		this._loop = loop;

		if (o !== loop || opts?.force) {
			var n = this.$n();
			if (n) n.loop = loop;
		}

		return this;
	}

	/**
	 * Returns whether to mute the audio.
	 * @returns `true` if the audio is muted.
	 * @defaultValue `false`
	 * @see {@link setMuted}
	 * @since 7.0.0
	 */
	isMuted(): boolean {
		return !!this._muted;
	}

	/**
	 * Sets whether to mute the audio.
	 * @param muted - whether to mute
	 * @param opts - `force` to update even if the value is unchanged.
	 * @see {@link isMuted}
	 * @since 7.0.0
	 */
	setMuted(muted: boolean, opts?: Record<string, boolean>): this {
		const o = this._muted;
		this._muted = muted;

		if (o !== muted || opts?.force) {
			var n = this.$n();
			if (n) n.muted = muted;
		}

		return this;
	}

	/**
	 * Plays the audio at the client, after a short delay unless the widget has been
	 * unbound.
	 */
	play(): void {
		_invoke(this, 'play');
	}

	/**
	 * Stops the audio at the client: pauses it and rewinds to the start, and fires
	 * `onStateChange` with the stopped state.
	 */
	stop(): void {
		_invoke(this, 'stop');
	}

	/**
	 * Pauses the audio at the client.
	 */
	pause(): void {
		_invoke(this, 'pause');
	}

	/**
	 * Binds the widget; it also listens to the play, pause and ended events of the audio
	 * element to fire `onStateChange`.
	 * @see {@link zk.Widget.bind_}
	 */
	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
		this._isUnbinded = false;
		const n = this.$n_();
		n.addEventListener('play', this.proxy(this._audioOnPlay));
		n.addEventListener('pause', this.proxy(this._audioOnPause));
		n.addEventListener('ended', this.proxy(this._audioOnEnded));
	}

	/**
	 * Unbinds the widget; it also stops the audio and removes the listeners.
	 * @see {@link zk.Widget.unbind_}
	 */
	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		this._isUnbinded = true;
		this.stop();
		const n = this.$n_();
		n.removeEventListener('ended', this.proxy(this._audioOnEnded));
		n.removeEventListener('pause', this.proxy(this._audioOnPause));
		n.removeEventListener('play', this.proxy(this._audioOnPlay));
		super.unbind_(skipper, after, keepRod);
	}

	/**
	 * Returns the DOM attributes; it also adds `autoplay`, `preload`, `controls`, `loop`
	 * and `muted` according to the properties.
	 * @param no - the attributes to exclude
	 * @returns the DOM attributes
	 */
	override domAttrs_(no?: zk.DomAttrsOptions): string {
		var /*safe*/ attr = super.domAttrs_(no);
		if (this._autoplay)
			attr += ' autoplay';
		if (this._preload !== undefined)
			attr += ' preload="' + zUtl.encodeXML(this._preload) + '"';
		if (this._controls)
			attr += ' controls';
		if (this._loop)
			attr += ' loop';
		if (this._muted)
			attr += ' muted';
		return attr;
	}

	/**
	 * Returns the HTML of the `source` elements of {@link getSrc}; called by the mold.
	 * @internal
	 */
	domContent_(): string {
		var src = this._src!,
			length = src.length,
			result = '';
		for (var i = 0; i < length; i++) {
			/*safe*/ result += '<source src="' + zUtl.encodeXMLAttribute(src[i]) + '" type="' + /*safe*/ this._MIMEtype(src[i]) + '">';
		}
		return result;
	}

	/** @internal */
	_audioOnPlay(): void {
		this._fireOnStateChange(_PLAY);
	}

	/** @internal */
	_audioOnPause(): void {
		if (this.$n_().currentTime) {
			this._fireOnStateChange(_PAUSE);
		}
	}

	/** @internal */
	_audioOnEnded(): void {
		this._fireOnStateChange(_ENDED);
	}

	/** @internal */
	_fireOnStateChange(state: number): void {
		this.fire('onStateChange', {state: state});
	}

	/** @internal */
	_MIMEtype(name: string): string {
		var start = name.lastIndexOf('.'),
			type = 'wav';
		if (start !== -1) {
			var ext = name.substring(start + 1).toLowerCase();
			if (ext === 'mp3') {
				type = 'mpeg';
			} else if (ext === 'ogg') {
				type = 'ogg';
			}
		}
		return 'audio/' + type;
	}
}