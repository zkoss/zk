/* Carousel.ts

        Purpose:
                
        Description:
                
        History:
                Mon May 11 15:04:03 CST 2026, Created by peakerlee

Copyright (C) 2026 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/

// Controls the carousel never claims (swipe, dragstart, arrow/Space keys), kept in one list so the three guards cannot drift.
/** @internal */
const _CTRLS = 'input, textarea, select, button, a, [contenteditable]';

/** @internal */
function _disableCarouselDragStart(evt: JQuery.TriggeredEvent): void {
	// Native image drag fires pointercancel mid-swipe; jq() as a Text node can be the target; no return false (it would stopPropagation).
	if (!jq(evt.target as HTMLElement).closest(_CTRLS).length)
		evt.preventDefault();
}

/**
 * A carousel (slideshow).
 * @defaultValue {@link getZclass}: "z-carousel".
 */
@zk.WrapClass('zul.wgt.Carousel')
export class Carousel extends zul.Widget {
	/** @internal */ _activeIndex = 0;
	/** @internal */ _autoplay = false;
	/** @internal */ _interval = 5000;
	/** @internal */ _showArrows = true;
	/** @internal */ _showIndicators = true;
	/** @internal */ _loop = true;
	/** @internal */ _pause = true;
	/** @internal */ _keyboard = true;
	/** @internal */ _orient = 'horizontal';
	/** @internal */ _effect = 'slide';
	/** @internal */ _timerId?: number;
	/** @internal */ _hovered = false;
	/** @internal */ _headClone?: HTMLElement;
	/** @internal */ _tailClone?: HTMLElement;
	/** @internal */ _wrapping?: 'forward' | 'backward';
	/** @internal */ _wrapTimerId?: number;
	/** @internal */ _onTransitionEndBound?: (evt: TransitionEvent) => void;
	/** @internal */ _dragging = false;
	/** @internal */ _dragStartX = 0;
	/** @internal */ _dragStartY = 0;
	/** @internal */ _dragStartTime = 0;
	/** @internal */ _dragBasePx = 0;
	/** @internal */ _dragPausedAutoplay = false;
	/** @internal */ _userPaused = false;
	/** @internal */ _dragListenersOn = false;

	/**
	 * Returns the zero-based index of the currently active slide.
	 * @returns the index of the active slide
	 * @defaultValue `0`.
	 */
	getActiveIndex(): number { return this._activeIndex; }
	/**
	 * Sets the index of the currently active slide. An out-of-range value is clamped
	 * into `[0, slideCount-1]` (an error is logged) rather than rejected; the server
	 * throws instead.
	 * @param activeIndex - the zero-based index of the slide to activate.
	 * @param opts - set `force` to `true` to apply it even if the value is unchanged
	 * @returns this widget
	 * @see getActiveIndex
	 */
	setActiveIndex(activeIndex: number, opts?: Record<string, boolean>): this {
		var count = this.nChildren;
		if (activeIndex < 0) {
			zk.error('Carousel: activeIndex cannot be negative — '
					+ activeIndex + ' clamped to 0');
			activeIndex = 0;
		} else if (count > 0 && activeIndex >= count) {
			zk.error('Carousel: activeIndex ' + activeIndex
					+ ' out of range — clamped to ' + (count - 1));
			activeIndex = count - 1;
		}
		const o = this._activeIndex;
		this._activeIndex = activeIndex;
		if (o !== activeIndex || opts?.force) this._applyActive();
		return this;
	}

	/**
	 * Returns whether the carousel advances through its slides automatically.
	 * @returns whether autoplay is on
	 * @defaultValue `false`.
	 */
	isAutoplay(): boolean { return this._autoplay; }
	/**
	 * Sets whether the carousel advances through its slides automatically, using the interval (see {@link setInterval}).
	 * @param autoplay - true to start advancing slides automatically, false to leave navigation manual.
	 * @param opts - set `force` to `true` to apply it even if the value is unchanged
	 * @returns this widget
	 * @see isAutoplay
	 */
	setAutoplay(autoplay: boolean, opts?: Record<string, boolean>): this {
		const o = this._autoplay;
		this._autoplay = autoplay;
		if (o !== autoplay || opts?.force) {
			// A server autoplay change overrides a Space-pause: a stale _userPaused would make _startTimer return early and never resume.
			this._userPaused = false;
			this._stopTimer();
			if (autoplay && this.desktop) this._startTimer();
		}
		return this;
	}

	/**
	 * Returns the autoplay interval in milliseconds.
	 * @returns the interval, in milliseconds
	 * @defaultValue `5000`.
	 */
	getInterval(): number { return this._interval; }
	/**
	 * Sets the autoplay interval in milliseconds. Values below 500 are clamped to 500
	 * (an error is logged), since a tighter
	 * window cannot reliably finish the animation or announce the slide change.
	 * @param interval - the autoplay interval in milliseconds.
	 * @param opts - set `force` to `true` to apply it even if the value is unchanged
	 * @returns this widget
	 * @see getInterval
	 */
	setInterval(interval: number, opts?: Record<string, boolean>): this {
		if (interval < 500) {
			zk.error('Carousel: interval must be >= 500ms — '
					+ interval + ' clamped to 500');
			interval = 500;
		}
		const o = this._interval;
		this._interval = interval;
		if (o !== interval || opts?.force) {
			if (this._autoplay) {
				this._stopTimer();
				this._startTimer();
			}
		}
		return this;
	}

	/**
	 * Returns whether the previous/next navigation arrows are shown.
	 * @returns whether the arrows are shown
	 * @defaultValue `true`.
	 */
	isShowArrows(): boolean { return this._showArrows; }
	/**
	 * Sets whether the previous/next navigation arrows are shown.
	 * @param showArrows - true to display the navigation arrows, false to hide them.
	 * @param opts - set `force` to `true` to apply it even if the value is unchanged
	 * @returns this widget
	 * @see isShowArrows
	 */
	setShowArrows(showArrows: boolean, opts?: Record<string, boolean>): this {
		const o = this._showArrows;
		this._showArrows = showArrows;
		if (o !== showArrows || opts?.force) this.rerender();
		return this;
	}

	/**
	 * Returns whether the slide indicators (the position dots) are shown.
	 * @returns whether the indicators are shown
	 * @defaultValue `true`.
	 */
	isShowIndicators(): boolean { return this._showIndicators; }
	/**
	 * Sets whether the slide indicators (the position dots) are shown.
	 * @param showIndicators - true to display the indicators, false to hide them.
	 * @param opts - set `force` to `true` to apply it even if the value is unchanged
	 * @returns this widget
	 * @see isShowIndicators
	 */
	setShowIndicators(showIndicators: boolean, opts?: Record<string, boolean>): this {
		const o = this._showIndicators;
		this._showIndicators = showIndicators;
		if (o !== showIndicators || opts?.force) this.rerender();
		return this;
	}

	/**
	 * Returns whether the carousel wraps around from the last slide back to the first (and vice versa).
	 * @returns whether the carousel wraps around
	 * @defaultValue `true`.
	 */
	isLoop(): boolean { return this._loop; }
	/**
	 * Sets whether the carousel wraps around from the last slide back to the first (and vice versa).
	 * @param loop - true to wrap around continuously, false to stop at the ends.
	 * @param opts - set `force` to `true` to apply it even if the value is unchanged
	 * @returns this widget
	 * @see isLoop
	 */
	setLoop(loop: boolean, opts?: Record<string, boolean>): this {
		const o = this._loop;
		this._loop = loop;
		if ((o !== loop || opts?.force) && this.desktop) {
			// A wrap in flight keeps _wrapping set, so _applyActive would skip positioning and strand the track on a removed clone.
			this._cancelWrap();
			if (loop) this._installClones();
			else this._removeClones();
			this._applyActive();
		}
		return this;
	}

	/**
	 * Returns whether autoplay pauses while the cursor hovers over the carousel.
	 * @returns whether autoplay pauses on hover
	 * @defaultValue `true`.
	 */
	isPause(): boolean { return this._pause; }
	/**
	 * Sets whether autoplay pauses while the cursor hovers over the carousel.
	 * @param pause - true to pause autoplay on hover, false to keep advancing.
	 * @param opts - set `force` to `true` to apply it even if the value is unchanged
	 * @returns this widget
	 * @see isPause
	 */
	setPause(pause: boolean, opts?: Record<string, boolean>): this {
		const o = this._pause;
		if (o !== pause || opts?.force) {
			this._pause = pause;
			// Re-sync while hovered: _onHoverLeave resumes only when _pause, so a hover-pause would outlive setPause(false).
			if (this._autoplay && this.desktop && this._hovered) {
				this._stopTimer();
				this._startTimer();
			}
		}
		return this;
	}

	/**
	 * Returns whether the carousel reacts to arrow keys when focused.
	 * @returns whether keyboard navigation is enabled
	 * @defaultValue `true`.
	 */
	isKeyboard(): boolean { return this._keyboard; }
	/**
	 * Sets whether the carousel reacts to arrow keys when focused.
	 * @param keyboard - true to enable arrow-key navigation, false to disable it.
	 * @param opts - set `force` to `true` to apply it even if the value is unchanged
	 * @returns this widget
	 * @see isKeyboard
	 */
	setKeyboard(keyboard: boolean, opts?: Record<string, boolean>): this {
		const o = this._keyboard;
		if (o !== keyboard || opts?.force) this._keyboard = keyboard;
		return this;
	}

	/**
	 * Returns the orientation along which the slides advance.
	 * @returns the orientation, either `"horizontal"` or `"vertical"`
	 * @defaultValue `"horizontal"`.
	 */
	getOrient(): string { return this._orient; }
	/**
	 * Sets the orientation along which the slides advance.
	 * @param orient - either "horizontal" or "vertical".
	 * @param opts - set `force` to `true` to apply it even if the value is unchanged
	 * @returns this widget
	 * @see getOrient
	 */
	setOrient(orient: string, opts?: Record<string, boolean>): this {
		if (orient == null) orient = 'horizontal';
		const o = this._orient;
		this._orient = orient;
		if (o !== orient || opts?.force) {
			this._abortDrag();
			this._cancelWrap();
			this.updateDomClass_();
			if (this.desktop) this._applyTrackPosition();
		}
		return this;
	}

	/**
	 * Returns the transition effect used when moving between slides.
	 * @returns the effect, one of `"slide"`, `"fade"` and `"none"`
	 * @defaultValue `"slide"`.
	 */
	getEffect(): string { return this._effect; }
	/**
	 * Sets the transition effect used when moving between slides.
	 * @param effect - one of "slide", "fade" or "none".
	 * @param opts - set `force` to `true` to apply it even if the value is unchanged
	 * @returns this widget
	 * @see getEffect
	 */
	setEffect(effect: string, opts?: Record<string, boolean>): this {
		// Mirror Java's null→default coercion (Carousel.setEffect): a null push
		// would otherwise emit the dead class z-carousel-effect-null (no LESS rule).
		if (effect == null) effect = 'slide';
		const o = this._effect;
		this._effect = effect;
		if (o !== effect || opts?.force) {
			this.updateDomClass_();
			if (this.desktop && this._loop) {
				this._cancelWrap();
				this._removeClones();
				if (effect === 'slide') this._installClones();
				this._applyActive();
			}
			if (this.desktop) this._syncDragListeners();
		}
		return this;
	}

	/** @internal */
	_syncDragListeners(): void {
		var track = this.$n('track');
		if (!track) return;
		// proxy() returns the same bound function, so the removes match; jq on() does not de-duplicate, hence _dragListenersOn.
		var want = this._effect === 'slide';
		if (want && !this._dragListenersOn) {
			this._dragListenersOn = true;
			track.addEventListener('pointerdown', this.proxy(this._onPointerDown));
			track.addEventListener('pointermove', this.proxy(this._onPointerMove));
			track.addEventListener('pointerup', this.proxy(this._onPointerUp));
			track.addEventListener('pointercancel', this.proxy(this._onPointerCancel));
			jq(track).on('dragstart', _disableCarouselDragStart);
		} else if (!want && this._dragListenersOn) {
			this._dragListenersOn = false;
			this._removeDragListeners(track);
			// With _onPointerUp gone nothing restores the transition or drag-paused autoplay, and setEffect re-anchors only when _loop.
			this._abortDrag();
			this._applyTrackPosition();
		}
	}

	/** @internal */
	_onVisibilityChange(): void {
		if (document.hidden) this._stopTimer();
		else if (this._autoplay && !(this._pause && this._hovered)) this._startTimer();
	}

	/** @internal */
	_abortDrag(): void {
		if (!this._dragging) return;
		this._dragging = false;
		var track = this.$n('track');
		if (track) track.style.transition = '';
		if (this._dragPausedAutoplay) {
			this._dragPausedAutoplay = false;
			if (this._autoplay && !(this._pause && this._hovered))
				this._startTimer();
		}
	}

	/** @internal */
	_removeDragListeners(track: HTMLElement): void {
		track.removeEventListener('pointerdown', this.proxy(this._onPointerDown));
		track.removeEventListener('pointermove', this.proxy(this._onPointerMove));
		track.removeEventListener('pointerup', this.proxy(this._onPointerUp));
		track.removeEventListener('pointercancel', this.proxy(this._onPointerCancel));
		jq(track).off('dragstart', _disableCarouselDragStart);
	}

	/**
	 * Returns the widget's CSS class.
	 * @returns the style class prefix
	 * @defaultValue `z-carousel`.
	 */
	override getZclass(): string {
		return this._zclass == null ? 'z-carousel' : this._zclass;
	}

	/**
	 * Adds the orientation and effect style classes.
	 * @protected
	 */
	override domClass_(no?: zk.DomClassOptions): string {
		var /*safe*/ sc = super.domClass_(no);
		if (!no || !no.zclass) {
			sc += ' ' + this.$s(this._orient);
			sc += ' ' + this.$s('effect-' + this._effect);
		}
		return sc;
	}

	/**
	 * Appends `tabindex="0"`, so that the carousel takes keyboard focus.
	 * @protected
	 */
	override domAttrs_(no?: zk.DomAttrsOptions): string {
		return super.domAttrs_(no) + ' tabindex="0"';
	}

	/**
	 * Installs the wrap-around clones, shows the active slide, starts autoplay if
	 * {@link isAutoplay} and listens to the arrows, indicators, hover, keys and drag.
	 * @protected
	 */
	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
		this._installClones();
		this._applyActive();
		if (this._autoplay) this._startTimer();
		var prev = this.$n('prev'), next = this.$n('next');
		if (prev) this.domListen_(prev, 'onClick', '_onPrev');
		if (next) this.domListen_(next, 'onClick', '_onNext');
		var ind = this.$n('indicators');
		if (ind) this.domListen_(ind, 'onClick', '_onIndicator');
		var root = this.$n();
		if (root) {
			this.domListen_(root, 'onMouseEnter', '_onHoverEnter');
			this.domListen_(root, 'onMouseLeave', '_onHoverLeave');
			this.domListen_(root, 'onKeyDown', '_onKeyDown');
		}
		this._syncDragListeners();
		// Hidden tabs throttle timers but still advance them, so autoplay stops while hidden and resumes on return.
		document.addEventListener('visibilitychange', this.proxy(this._onVisibilityChange));
	}

	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		this._stopTimer();
		this._cancelWrap();
		this._removeClones();
		var prev = this.$n('prev'), next = this.$n('next');
		if (prev) this.domUnlisten_(prev, 'onClick', '_onPrev');
		if (next) this.domUnlisten_(next, 'onClick', '_onNext');
		var ind = this.$n('indicators');
		if (ind) this.domUnlisten_(ind, 'onClick', '_onIndicator');
		var root = this.$n();
		if (root) {
			this.domUnlisten_(root, 'onMouseEnter', '_onHoverEnter');
			this.domUnlisten_(root, 'onMouseLeave', '_onHoverLeave');
			this.domUnlisten_(root, 'onKeyDown', '_onKeyDown');
		}
		var track = this.$n('track');
		if (track) this._removeDragListeners(track);
		this._dragListenersOn = false;
		this._dragging = false;
		// The old DOM's mouseleave never comes after a rerender, so a stale _hovered would keep autoplay paused for good.
		this._hovered = false;
		document.removeEventListener('visibilitychange', this.proxy(this._onVisibilityChange));
		super.unbind_(skipper, after, keepRod);
	}

	override onChildAdded_(child: zk.Widget): void {
		super.onChildAdded_(child);
		this._refreshClones();
	}

	override onChildRemoved_(child: zk.Widget): void {
		super.onChildRemoved_(child);
		var total = this._count();
		if (total === 0) this._activeIndex = 0;
		else if (this._activeIndex >= total) this._activeIndex = total - 1;
		this._refreshClones();
		if (this.desktop) this._applyActive();
	}

	/**
	 * Re-installs head/tail clones after a runtime child-set change.
	 * Without this, a carousel that starts with one item then grows to two
	 * via `appendChild` after bind never gets clones (`_installClones`
	 * early-exits on `count < 2` during bind), so wrap-mode silently falls
	 * back to the non-clone snap.
	 *
	 * Skipped while unbound — `bind_` will install clones from scratch.
	 *
	 * @internal
	 */
	_refreshClones(): void {
		if (!this.desktop) return;
		this._removeClones();
		this._installClones();
		this._applyTrackPosition();
	}

	/** @internal */
	_onHoverEnter(): void {
		this._hovered = true;
		if (this._pause && this._autoplay) this._stopTimer();
	}
	/** @internal */
	_onHoverLeave(): void {
		this._hovered = false;
		if (this._pause && this._autoplay && !this._timerId) this._startTimer();
	}
	/** @internal */
	_onKeyDown(evt: zk.Event): void {
		if (!this._keyboard) return;
		var domEvt = evt.domEvent as KeyboardEvent | undefined,
			t = domEvt?.target as HTMLElement | undefined;
		if (t && t.closest(_CTRLS))
			return;
		var key = domEvt?.key;
		if (key === 'ArrowRight' || (this._orient === 'vertical' && key === 'ArrowDown')) {
			this._gotoNext(true);
			evt.stop();
		} else if (key === 'ArrowLeft' || (this._orient === 'vertical' && key === 'ArrowUp')) {
			this._gotoPrev(true);
			evt.stop();
		} else if (key === ' ' && this._autoplay) {
			// WCAG 2.2.2 Pause, Stop, Hide: Space toggles autoplay through _userPaused, so restart paths honour it without touching the server-set _autoplay.
			if (this._userPaused) {
				this._userPaused = false;
				if (!(this._pause && this._hovered)) this._startTimer();
			} else {
				this._userPaused = true;
				this._stopTimer();
			}
			evt.stop();
		}
	}

	/** @internal */
	_onPrev(evt: zk.Event): void {
		evt.stop();
		this._gotoPrev(true);
	}
	/** @internal */
	_onNext(evt: zk.Event): void {
		evt.stop();
		this._gotoNext(true);
	}
	/** @internal */
	_onIndicator(evt: zk.Event): void {
		var t = evt.domTarget as HTMLElement | undefined;
		if (!t) return;
		var idxAttr = t.getAttribute('data-index');
		if (idxAttr != null) {
			var idx = parseInt(idxAttr, 10);
			if (Number.isNaN(idx)) return;
			evt.stop();
			this._gotoIndex(idx, true);
		}
	}

	/** @internal */
	_gotoPrev(byUser?: boolean): void {
		if (this._wrapping) return;
		var total = this._count();
		if (total === 0) return;
		var i = this._activeIndex - 1;
		if (i < 0) {
			if (!this._loop) return;
			if (this._tailClone) {
				this._wrapBackward(byUser);
				return;
			}
			i = total - 1;
		}
		this._gotoIndex(i, byUser);
	}
	/** @internal */
	_gotoNext(byUser?: boolean): void {
		if (this._wrapping) return;
		var total = this._count();
		if (total === 0) return;
		var i = this._activeIndex + 1;
		if (i >= total) {
			if (!this._loop) return;
			if (this._headClone) {
				this._wrapForward(byUser);
				return;
			}
			i = 0;
		}
		this._gotoIndex(i, byUser);
	}

	/**
	 * @internal
	 * @param byUser - true when the navigation was user-initiated (arrow key,
	 * indicator click, swipe). Threaded to {@link _updateStatus} so a manual
	 * move is announced to screen readers even while autoplay is running,
	 * whereas autoplay's own ticks stay silent to avoid live-region spam.
	 */
	_gotoIndex(i: number, byUser?: boolean): void {
		if (this._wrapping) return;
		var total = this._count();
		if (i < 0 || i >= total) return;
		if (i === this._activeIndex) return;
		var from = this._activeIndex;
		// toServer only for a user move; autoplay ticks fall back to listener gating, so autoplay sends no AU per tick.
		this.fire('onChanging', {fromIndex: from, toIndex: i}, {toServer: byUser});
		this._activeIndex = i;
		this._applyActive(byUser);
		this.fire('onSelect', {index: i}, {toServer: byUser});
	}

	/** @internal */
	_count(): number {
		return this.nChildren;
	}

	/** @internal */
	_applyActive(byUser?: boolean): void {
		if (!this.desktop) return;
		var n = this.$n();
		if (!n) return;
		var total = this._count();
		if (total > 0 && this._activeIndex >= total) this._activeIndex = total - 1;
		else if (this._activeIndex < 0) this._activeIndex = 0;
		this._applyActiveClass();
		// WCAG 4.1.3 Status Messages: a user's slide change is announced in the polite live region; autoplay ticks (byUser falsy) stay silent.
		this._updateStatus(byUser);
		if (!this._wrapping) this._applyTrackPosition();
	}

	/**
	 * @internal
	 * Hook for the live-region "Slide N of M" announcement. CE keeps it as a
	 * no-op; the za11y add-on (EE) augments it to turn the -status node into a
	 * live region and write the localized status text on activeIndex change.
	 */
	_updateStatus(byUser?: boolean): void {
		void byUser;
	}

	/** @internal */
	_applyActiveClass(): void {
		var i = 0,
			idx = this._activeIndex,
			total = this._count();
		for (var w = this.firstChild; w; w = w.nextSibling) {
			var node = w.$n();
			if (node) {
				var activeClsHtml = w.getZclass() + '-active';
				if (i === idx)
					node.classList.add(/*safe*/activeClsHtml);
				else
					node.classList.remove(/*safe*/activeClsHtml);
			}
			i++;
		}
		var ind = this.$n('indicators');
		if (ind) {
			var dots = ind.children;
			for (var j = 0; j < dots.length; j++) {
				var isActive = j === idx;
				if (isActive) dots[j].classList.add(this.$s('indicator-active'));
				else dots[j].classList.remove(this.$s('indicator-active'));
			}
		}
		var prev = this.$n('prev'),
			next = this.$n('next');
		if (!this._loop) {
			if (prev) {
				if (idx <= 0) prev.setAttribute('disabled', 'disabled');
				else prev.removeAttribute('disabled');
			}
			if (next) {
				if (idx >= total - 1) next.setAttribute('disabled', 'disabled');
				else next.removeAttribute('disabled');
			}
		} else {
			if (prev) prev.removeAttribute('disabled');
			if (next) next.removeAttribute('disabled');
		}
	}

	/** @internal */
	_applyTrackPosition(): void {
		// fade only: carousel.css forces its track to transform: none; effect 'none' still moves by the transform, just without transition.
		if (this._effect === 'fade') return;
		var track = this.$n('track');
		if (!track) return;
		var total = this._count();
		if (total < 1) return;
		var idx = this._activeIndex;
		if (idx >= total) idx = total - 1;
		else if (idx < 0) idx = 0;
		var offset = this._tailClone ? 1 : 0,
			pos = -(idx + offset) * 100;
		if (this._orient === 'vertical')
			track.style.transform = 'translateY(' + pos + '%)';
		else
			track.style.transform = 'translateX(' + pos + '%)';
	}

	/** @internal */
	_startTimer(): void {
		if (this._timerId) return;
		// A drag leaving the root fires mouseleave, whose resume would fight it; drag-end clears _dragging before resuming.
		if (this._dragging) return;
		if (this._userPaused) return;
		if (this._pause && this._hovered) return;
		// WCAG 2.3.3 Animation from Interactions: under prefers-reduced-motion autoplay stops advancing; arrows, indicators and keys still work.
		if (typeof window.matchMedia === 'function'
				&& window.matchMedia('(prefers-reduced-motion: reduce)').matches)
			return;
		var self = this;
		this._timerId = window.setInterval(function () {
			self._gotoNext();
		}, this._interval);
	}
	/** @internal */
	_stopTimer(): void {
		if (this._timerId) {
			window.clearInterval(this._timerId);
			this._timerId = undefined;
		}
	}

	/** @internal */
	_installClones(): void {
		if (this._headClone || this._tailClone) return;
		if (this._effect !== 'slide') return;
		if (!this._loop) return;
		if (this._count() < 2) return;
		var track = this.$n('track');
		if (!track) return;
		var firstW = this.firstChild, lastW = this.lastChild;
		if (!firstW || !lastW) return;
		var first = firstW.$n(), last = lastW.$n();
		if (!first || !last) return;
		this._headClone = this._buildClone(first);
		this._tailClone = this._buildClone(last);
		// Strip with the source item's own zclass so the clone stays out of item selectors under a custom zclass too.
		this._headClone.classList.remove(firstW.getZclass(), firstW.getZclass() + '-active');
		this._tailClone.classList.remove(lastW.getZclass(), lastW.getZclass() + '-active');
		track.appendChild(this._headClone);
		track.insertBefore(this._tailClone, track.firstChild);
	}

	/** @internal */
	_removeClones(): void {
		if (this._headClone && this._headClone.parentNode)
			this._headClone.parentNode.removeChild(this._headClone);
		if (this._tailClone && this._tailClone.parentNode)
			this._tailClone.parentNode.removeChild(this._tailClone);
		this._headClone = this._tailClone = undefined;
	}

	/** @internal */
	_buildClone(src: HTMLElement): HTMLElement {
		var c = src.cloneNode(true) as HTMLElement;
		c.classList.add(this.getZclass() + '-clone');
		c.removeAttribute('id');
		var ided = c.querySelectorAll('[id]');
		for (var i = 0; i < ided.length; i++) ided[i].removeAttribute('id');
		c.setAttribute('inert', '');
		return c;
	}

	/** @internal */
	_wrapForward(byUser?: boolean): void {
		var track = this.$n('track');
		if (!track || !this._headClone) return;
		this._wrapping = 'forward';
		var from = this._activeIndex;
		this.fire('onChanging', {fromIndex: from, toIndex: 0}, {toServer: byUser});
		this._activeIndex = 0;
		this._applyActiveClass();
		// WCAG 4.1.3: a loop wrap changes the active slide too, so it is announced like any other move.
		this._updateStatus(byUser);
		this.fire('onSelect', {index: 0}, {toServer: byUser});
		var total = this._count(),
			pos = -(total + 1) * 100;
		this._setTrackTransform(pos);
		this._armWrapEnd(track);
	}

	/** @internal */
	_wrapBackward(byUser?: boolean): void {
		var track = this.$n('track');
		if (!track || !this._tailClone) return;
		this._wrapping = 'backward';
		var total = this._count(),
			from = this._activeIndex;
		this.fire('onChanging', {fromIndex: from, toIndex: total - 1}, {toServer: byUser});
		this._activeIndex = total - 1;
		this._applyActiveClass();
		this._updateStatus(byUser);
		this.fire('onSelect', {index: total - 1}, {toServer: byUser});
		this._setTrackTransform(0);
		this._armWrapEnd(track);
	}

	/** @internal */
	_armWrapEnd(track: HTMLElement): void {
		var self = this,
			handler = function (e?: TransitionEvent): void {
				if (e && (e.target !== track || e.propertyName !== 'transform'))
					return;
				self._finishWrap();
			};
		this._onTransitionEndBound = handler;
		track.addEventListener('transitionend', handler);
		// Safety net: transitionend never fires on a hidden tab, a cancelled transition or an unchanged transform; runs without an event.
		this._wrapTimerId = window.setTimeout(handler, 600);
	}

	/** @internal */
	_finishWrap(): void {
		if (!this._wrapping) return;
		var track = this.$n('track');
		if (track && this._onTransitionEndBound)
			track.removeEventListener('transitionend', this._onTransitionEndBound);
		this._onTransitionEndBound = undefined;
		if (this._wrapTimerId) {
			window.clearTimeout(this._wrapTimerId);
			this._wrapTimerId = undefined;
		}
		this._wrapping = undefined;
		if (!track) return;
		var prev = track.style.transition;
		track.style.transition = 'none';
		this._applyTrackPosition();
		// force a reflow so the next transform change re-engages the transition
		void track.offsetHeight;
		track.style.transition = prev;
	}

	/** @internal */
	_cancelWrap(): void {
		if (this._wrapTimerId) {
			window.clearTimeout(this._wrapTimerId);
			this._wrapTimerId = undefined;
		}
		var track = this.$n('track');
		if (track && this._onTransitionEndBound)
			track.removeEventListener('transitionend', this._onTransitionEndBound);
		this._onTransitionEndBound = undefined;
		this._wrapping = undefined;
	}

	/** @internal */
	_setTrackTransform(pct: number): void {
		var track = this.$n('track');
		if (!track) return;
		if (this._orient === 'vertical')
			track.style.transform = 'translateY(' + pct + '%)';
		else
			track.style.transform = 'translateX(' + pct + '%)';
	}

	/** @internal */
	_onPointerDown(e: PointerEvent): void {
		if (e.pointerType === 'mouse' && e.button !== 0) return;
		if (this._dragging) return;
		var t = e.target as HTMLElement | undefined;
		if (t && t.closest(_CTRLS))
			return;
		if (this._wrapping) this._finishWrap();
		var track = this.$n('track'), root = this.$n();
		if (!track || !root) return;
		this._dragging = true;
		this._dragStartX = e.clientX;
		this._dragStartY = e.clientY;
		this._dragStartTime = Date.now();
		// Record the autoplay intent (_autoplay), not a running timer, or a drag on a hover-paused carousel never resumes.
		if (this._autoplay) {
			this._stopTimer();
			this._dragPausedAutoplay = true;
		}
		var trackBox = track.getBoundingClientRect(),
			rootBox = root.getBoundingClientRect();
		this._dragBasePx = this._orient === 'vertical'
			? trackBox.top - rootBox.top
			: trackBox.left - rootBox.left;
		track.style.transition = 'none';
		try { track.setPointerCapture(e.pointerId); } catch (ex) { /* unsupported */ }
	}

	/** @internal */
	_onPointerMove(e: PointerEvent): void {
		if (!this._dragging) return;
		var dx = e.clientX - this._dragStartX,
			dy = e.clientY - this._dragStartY,
			delta = this._orient === 'vertical' ? dy : dx,
			newPx = this._dragBasePx + delta,
			track = this.$n('track');
		if (!track) return;
		if (this._orient === 'vertical')
			track.style.transform = 'translateY(' + newPx + 'px)';
		else
			track.style.transform = 'translateX(' + newPx + 'px)';
	}

	/** @internal */
	_onPointerUp(e: PointerEvent): void {
		if (!this._dragging) return;
		this._dragging = false;
		var dx = e.clientX - this._dragStartX,
			dy = e.clientY - this._dragStartY,
			delta = this._orient === 'vertical' ? dy : dx,
			elapsed = Math.max(1, Date.now() - this._dragStartTime),
			velocity = Math.abs(delta) / elapsed,
			track = this.$n('track'),
			root = this.$n();
		if (track) track.style.transition = '';
		try { if (track) track.releasePointerCapture(e.pointerId); } catch (ex) { /* unsupported */ }
		if (this._dragPausedAutoplay) {
			this._dragPausedAutoplay = false;
			if (this._autoplay && !(this._pause && this._hovered))
				this._startTimer();
		}
		if (!root) {
			this._applyTrackPosition();
			return;
		}
		var viewport = this._orient === 'vertical' ? root.clientHeight : root.clientWidth,
			threshold = Math.max(40, viewport * 0.2),
			before = this._activeIndex;
		if (delta < -threshold || (delta < -10 && velocity > 0.5)) {
			this._gotoNext(true);
		} else if (delta > threshold || (delta > 10 && velocity > 0.5)) {
			this._gotoPrev(true);
		}
		if (this._activeIndex === before && !this._wrapping)
			this._applyTrackPosition();
	}

	/** @internal */
	_onPointerCancel(e: PointerEvent): void {
		if (!this._dragging) return;
		this._dragging = false;
		var track = this.$n('track');
		if (track) {
			track.style.transition = '';
			try { track.releasePointerCapture(e.pointerId); } catch (ex) { /* unsupported */ }
		}
		this._applyTrackPosition();
		if (this._dragPausedAutoplay) {
			this._dragPausedAutoplay = false;
			if (this._autoplay && !(this._pause && this._hovered))
				this._startTimer();
		}
	}
}
