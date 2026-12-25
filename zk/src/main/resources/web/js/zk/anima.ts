/* anima.ts

	Purpose:

	Description:

	History:
		Fri Jun 26 15:19:37     2009, Created by jumperchen

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * A slide animation that was requested while another one was still running
 * on the same element; it is replayed after the running one completes.
 * @internal
 */
export interface Anima {
	anima: string;
	el: HTMLElement;
	wgt: zk.Widget;
	opts?: zk.SlideOptions;
}

var _aftAnims: CallableFunction[] = [], //used zk.afterAnimate
	_jqstop = jq.fx.stop;

jq.fx.stop = function () {
	_jqstop();
	for (var fn: undefined | CallableFunction; fn = _aftAnims.shift();)
		fn();
};

function _addAnique(id: string, data: Anima): void {
	var ary = zk._anique[id];
	if (!ary)
		ary = zk._anique[id] = [];
	ary.push(data);
}
function _doAnique(id: string): void {
	var ary = zk._anique[id];
	if (ary) {
		var al = ary.length, data: Anima | undefined;
		while (data = ary.shift()) {
			if (jq(data.el).is(':animated')) {
				ary.unshift(data);
				break;
			}
			(zk(data.el)[data.anima] as CallableFunction)(data.wgt, data.opts);
			al--;
		}

		if (!al)
			delete zk._anique[id];
	}
}

function _saveProp(self: zk.JQZK, set: string[]): zk.JQZK {
	const ele = self.jq;
	for (var i = set.length; i--;)
		if (set[i] != null) ele.data('zk.cache.' + set[i], ele[0].style[set[i]] as string);
	return self;
}
function _restoreProp(self: zk.JQZK, set: string[]): zk.JQZK {
	var ele = self.jq;
	for (var i = set.length; i--;)
		if (set[i] != null) ele.css(set[i], ele.data('zk.cache.' + set[i]) as string);
	return self;
}
function _checkAnimated(self: zk.JQZK, wgt: zk.Widget, opts: zk.SlideOptions | undefined, anima: string): boolean {
	if (self.jq.is(':animated')) {
		_addAnique(wgt.uuid, {el: self.jq[0], wgt: wgt, opts: opts, anima: anima});
		return true;
	}
	return false;
}
function _checkPosition(self: zk.JQZK, css: Record<string, string>): zk.JQZK {
	var pos = self.jq.css('position');
	if (!pos || pos == 'static')
		css.position = 'relative';
	return self;
}

/**
 * Tells whether some animation is taking place, i.e., whether the jQuery
 * effects queue has a pending timer.
 *
 * If you'd like to have a function to be called only when no animation
 * is taking place (such as waiting for sliding down to be completed),
 * use {@link zk.afterAnimate}.
 * @returns whether there is some animation taking place.
 * @see {@link zk.afterAnimate}
 */
export function animating(): boolean {
	return !!jq.timers.length;
}
zk.animating = animating;
/**
 * Executes a function only when no animation is taking place.
 * If there is some animation, the specified function will be queued
 * and invoked after the animation is done (`delay` is ignored then).
 *
 * If no animation is taking place and `delay` is omitted, the function is
 * executed with `setTimeout(fn, 0)`.
 * @param fn - the function to execute
 * @param delay - how many milliseconds to wait before executing the function if
 * no animation is taking place. If omitted, 0 is assumed.
 * If negative, the function is executed immediately.
 * @returns `true` if the function has been called before this method returns
 * (`delay` is negative and no animation is taking place); otherwise, `undefined`.
 * @see {@link zk.animating}
 * @since 5.0.6
 */
// eslint-disable-next-line @typescript-eslint/no-invalid-void-type
export function afterAnimate(fn: () => void, delay?: number): boolean | void {
	if (zk.animating())
		_aftAnims.push(fn);
	else if (delay !== undefined && delay < 0) {
		fn();
		return true;
	} else
		setTimeout(fn, delay);
}
zk.afterAnimate = afterAnimate;

/** @internal */
export var _anique: Record<string, Anima[]> = {};
zk._anique = _anique;

export namespace anima_global {
	/**
	 * The slide animations of the object returned by `zk(...)`; for example,
	 * `zk(n).slideDown(wgt, opts)`.
	 */
	export class zjq extends zk.JQZK {
		/**
		 * Gets the animation speed assigned through the client attribute
		 * `data-animationspeed` of the main node of the widget that owns the first
		 * matched element, or of the closest ancestor that has the attribute.
		 *
		 * The attribute value is either an integer (milliseconds) or `"slow"`/`"fast"`
		 * (the jQuery names). A value that is neither is ignored.
		 * @param defaultValue - the value to use if no (valid) attribute is found.
		 * If omitted, jQuery's default speed (400 ms) is used. `0` is kept as is.
		 * @returns the animation speed in milliseconds. `slow` and `fast` are converted
		 * to milliseconds only if they come from the attribute; a speed name passed as
		 * `defaultValue` is returned as is.
		 * @since 7.0.3
		 */
		getAnimationSpeed(defaultValue?: 'slow' | 'fast' | number): 'slow' | 'fast' | number {
			var animationSpeed = jq(this.$().$n()).closest('[data-animationspeed]').data('animationspeed') as string | number,
				jqSpeed = jq.fx.speeds;

			if (typeof animationSpeed === 'string') {
				if (jqSpeed[animationSpeed])
					return jqSpeed[animationSpeed];
				else
					animationSpeed = parseInt(animationSpeed);
			}

			return typeof animationSpeed === 'number' && !isNaN(animationSpeed) ? animationSpeed : (defaultValue === 0 ? 0 : defaultValue || jqSpeed._default);
		}
		/**
		 * Slides down (shows) the matched DOM element(s): the element grows from
		 * zero size, starting at the anchor edge, until it reaches its full size.
		 *
		 * If the element is being animated, the request is queued (by the widget's
		 * UUID) and replayed after that animation completes. After the animation,
		 * the `onRestore` and the shown watches of `wgt` are fired.
		 *
		 * The duration given in `opts` is only the fallback of
		 * {@link getAnimationSpeed}; a `data-animationspeed` attribute wins.
		 * @param wgt - the widget that owns the DOM element
		 * @param opts - the options (see {@link zk.SlideOptions}); `anchor`
		 * defaults to `t` and `duration` to 250 milliseconds. Note that
		 * `afterAnima` of this object is replaced by a wrapper that calls it.
		 * @returns this object
		 */
		slideDown(wgt: zk.Widget, opts?: zk.SlideOptions): this {
			if (_checkAnimated(this, wgt, opts, 'slideDown'))
				return this;

			var anchor = opts ? opts.anchor || 't' : 't',
				prop = ['top', 'left', 'height', 'width', 'overflow', 'position', 'border', 'margin', 'padding'],
				anima: Record<string, string> = {},
				css: Record<string, string> = {overflow: 'hidden'},
				dims = this.dimension();

			opts = opts || {};
			_checkPosition(_saveProp(this, prop), css);

			switch (anchor) {
			case 't':
				css.height = '0';
				anima.height = jq.px0(dims.height);
				break;
			case 'b':
				css.height = '0';
				css.top = jq.px(dims.top + dims.height);
				anima.height = jq.px0(dims.height);
				anima.top = jq.px(dims.top);
				break;
			case 'l':
				css.width = '0';
				anima.width = jq.px0(dims.width);
				break;
			case 'r':
				css.width = '0';
				css.left = jq.px(dims.left + dims.width);
				anima.width = jq.px0(dims.width);
				anima.left = jq.px(dims.left);
				break;
			}

			this._createWrapper(this.defaultAnimaOpts(wgt, opts, prop, true).jq)
				// eslint-disable-next-line @typescript-eslint/consistent-type-assertions
				.css(css).show().animate(anima, {
				queue: false, easing: opts.easing, duration: this.getAnimationSpeed(opts.duration === 0 ? 0 : opts.duration || 250),
				always: opts.afterAnima
			} as JQuery.EffectsOptions<HTMLElement>);
			return this;
		}
		/**
		 * Slides up (hides) the matched DOM element(s): the element shrinks towards
		 * the anchor edge until it is hidden.
		 *
		 * If the element is being animated, the request is queued (by the widget's
		 * UUID) and replayed after that animation completes. The `onHide` watch of
		 * `wgt` is fired when the animation starts, and the element is hidden
		 * (`display: none`) when it ends.
		 *
		 * The duration given in `opts` is only the fallback of
		 * {@link getAnimationSpeed}; a `data-animationspeed` attribute wins.
		 * @param wgt - the widget that owns the DOM element
		 * @param opts - the options (see {@link zk.SlideOptions}); `anchor`
		 * defaults to `t` and `duration` to 250 milliseconds. Note that
		 * `afterAnima` of this object is replaced by a wrapper that calls it.
		 * @returns this object
		 */
		slideUp(wgt: zk.Widget, opts?: zk.SlideOptions): this {
			if (_checkAnimated(this, wgt, opts, 'slideUp'))
				return this;

			var anchor = opts ? opts.anchor || 't' : 't',
				prop = ['top', 'left', 'height', 'width', 'overflow', 'position', 'border', 'margin', 'padding'],
				anima: Record<string, string> = {},
				css: Record<string, string> = {overflow: 'hidden'},
				dims = this.dimension();

			opts = opts || {};
			_checkPosition(_saveProp(this, prop), css);

			switch (anchor) {
			case 't':
				anima.height = 'hide';
				break;
			case 'b':
				css.height = jq.px0(dims.height);
				anima.height = 'hide';
				anima.top = jq.px(dims.top + dims.height);
				break;
			case 'l':
				anima.width = 'hide';
				break;
			case 'r':
				css.width = jq.px0(dims.width);
				anima.width = 'hide';
				anima.left = jq.px(dims.left + dims.width);
				break;
			}

			this._createWrapper(this.defaultAnimaOpts(wgt, opts, prop).jq)
				// eslint-disable-next-line @typescript-eslint/consistent-type-assertions
				.css(css).animate(anima, {
				queue: false, easing: opts.easing, duration: this.getAnimationSpeed(opts.duration === 0 ? 0 : opts.duration || 250),
				always: opts.afterAnima
			} as JQuery.EffectsOptions<HTMLElement>);
			return this;
		}
		/**
		 * Slides out (hides) the matched DOM element(s): the element moves by its
		 * own size towards the anchor side, keeping its size, and is hidden at the end.
		 *
		 * If the element is being animated, the request is queued (by the widget's
		 * UUID) and replayed after that animation completes. The `onHide` watch of
		 * `wgt` is fired when the animation starts, and the element is hidden
		 * (`display: none`) when it ends.
		 *
		 * The duration given in `opts` is only the fallback of
		 * {@link getAnimationSpeed}; a `data-animationspeed` attribute wins.
		 * @param wgt - the widget that owns the DOM element
		 * @param opts - the options (see {@link zk.SlideOptions}); `anchor`
		 * defaults to `t` and `duration` to 350 milliseconds. Note that
		 * `afterAnima` of this object is replaced by a wrapper that calls it.
		 * @returns this object
		 */
		slideOut(wgt: zk.Widget, opts?: zk.SlideOptions): this {
			if (_checkAnimated(this, wgt, opts, 'slideOut'))
				return this;

			var anchor = opts ? opts.anchor || 't' : 't',
				prop = ['top', 'left', 'position', 'border', 'margin', 'padding'],
				anima: Record<string, string> = {},
				css: Record<string, string> = {},
				dims = this.dimension();

			opts = opts || {};
			_checkPosition(_saveProp(this, prop), css);

			switch (anchor) {
			case 't':
				anima.top = jq.px(dims.top - dims.height);
				break;
			case 'b':
				anima.top = jq.px(dims.top + dims.height);
				break;
			case 'l':
				anima.left = jq.px(dims.left - dims.width);
				break;
			case 'r':
				anima.left = jq.px(dims.left + dims.width);
				break;
			}

			this._createWrapper(this.defaultAnimaOpts(wgt, opts, prop).jq)
				// eslint-disable-next-line @typescript-eslint/consistent-type-assertions
				.css(css).animate(anima, {
				queue: false, easing: opts.easing, duration: this.getAnimationSpeed(opts.duration === 0 ? 0 : opts.duration || 350),
				always: opts.afterAnima
			} as JQuery.EffectsOptions<HTMLElement>);
			return this;
		}
		/**
		 * Slides in (shows) the matched DOM element(s): the element starts one size
		 * away on the anchor side and moves into its place, keeping its size.
		 *
		 * If the element is being animated, the request is queued (by the widget's
		 * UUID) and replayed after that animation completes. After the animation,
		 * the `onRestore` and the shown watches of `wgt` are fired.
		 *
		 * The duration given in `opts` is only the fallback of
		 * {@link getAnimationSpeed}; a `data-animationspeed` attribute wins.
		 * @param wgt - the widget that owns the DOM element
		 * @param opts - the options (see {@link zk.SlideOptions}); `anchor`
		 * defaults to `t` and `duration` to 350 milliseconds. Note that
		 * `afterAnima` of this object is replaced by a wrapper that calls it.
		 * @returns this object
		 */
		slideIn(wgt: zk.Widget, opts?: zk.SlideOptions): this {
			if (_checkAnimated(this, wgt, opts, 'slideIn'))
				return this;

			var anchor = opts ? opts.anchor || 't' : 't',
				prop = ['top', 'left', 'position', 'border', 'margin', 'padding'],
				anima: Record<string, string> = {},
				css: Record<string, string> = {},
				dims = this.dimension();

			opts = opts || {};
			_checkPosition(_saveProp(this, prop), css);

			switch (anchor) {
			case 't':
				css.top = jq.px(dims.top - dims.height);
				anima.top = jq.px(dims.top);
				break;
			case 'b':
				css.top = jq.px(dims.top + dims.height);
				anima.top = jq.px(dims.top);
				break;
			case 'l':
				css.left = jq.px(dims.left - dims.width);
				anima.left = jq.px(dims.left);
				break;
			case 'r':
				css.left = jq.px(dims.left + dims.width);
				anima.left = jq.px(dims.left);
				break;
			}

			this._createWrapper(this.defaultAnimaOpts(wgt, opts, prop, true).jq)
				// eslint-disable-next-line @typescript-eslint/consistent-type-assertions
				.css(css).show().animate(anima, {
				queue: false, easing: opts.easing, duration: this.getAnimationSpeed(opts.duration === 0 ? 0 : opts.duration || 350),
				always: opts.afterAnima
			} as JQuery.EffectsOptions<HTMLElement>);
			return this;
		}
		/** @internal */
		_updateProp(prop: string[]): void { //used by Bandpopup.js
			_saveProp(this, prop);
		}
		/**
		 * Initializes the animation with the default effect: it schedules
		 * the start-up work (firing `onHide` unless `visible`, then calling
		 * `opts.beforeAnima`), and replaces `opts.afterAnima` with a wrapper that
		 * runs when the animation ends. The wrapper removes the animation wrapper,
		 * restores `prop` as saved by the slide methods, fires `onRestore` and the
		 * shown watches (if `visible`) or hides the element (otherwise), calls the
		 * original `afterAnima`, calls {@link zk.Widget.afterAnima_} and replays
		 * the queued slide requests of `wgt`.
		 *
		 * Example:
		 * ```ts
		 * zk(n).defaultAnimaOpts(wgt, opts, prop, true).jq.css(css).show().animate(...);
		 * ```
		 * @param wgt - the widget that owns the DOM element
		 * @param opts - the options, which is modified (see above)
		 * @param prop - an array of style properties to restore after the animation,
		 * such as `['top', 'left', 'position']`.
		 * @param visible - whether the result of the animation will make
		 * the DOM element visible
		 * @returns this object
		 * @since 5.0.6
		 */
		defaultAnimaOpts(wgt: zk.Widget, opts: zk.SlideOptions, prop: string[], visible?: boolean): this {
			var self = this;
			jq.timers.push(function () {
				if (!visible)
					zWatch.fireDown('onHide', wgt);
				if (opts.beforeAnima)
					opts.beforeAnima.call(wgt, self);
			} as JQuery.TickFunction<HTMLElement>);

			var aftfn = opts.afterAnima;
			opts.afterAnima = function () {
				self._removeWrapper(self.jq);
				if (prop) _restoreProp(self, prop);
				if (visible) {
					/*
					* fixed a bug of the finished animation for IE
					* refix for ZK-568: Open combobox then select last item. reopen combobox then you should see selected item without scroll
					*/
					// ZK_3789: refine ZK-3695, fire down onRestore after the wrapper was removed
					zWatch.fireDown('onRestore', wgt);
					zUtl.fireShown(wgt);
				} else {
					self.jq.hide();
				}
				if (aftfn) aftfn.call(wgt, self.jq[0]);
				wgt.afterAnima_(!!visible);
				setTimeout(function () {
					_doAnique(wgt.uuid);
				});
			};
			return this;
		}
		// Wraps the content of a element with an inner wrapper that copies position properties to avoid jumpy animation.
		// The methods are borrowed from jQuery UI 1.12.1 ui/effect.js, Copyright jQuery Foundation and other contributors, MIT license.
		/** @internal */
		_createWrapper(element: JQuery): JQuery {
			// ZK-5354: Update animation implementation to avoid iframe reloading
			if (element.find('iframe').length) {
				return element;
			}

		// If the element is already wrapped, return it
			var wrapped = element.children('.ui-effects-wrapper');
			if (wrapped.length) {
				return element;
			}

			var innerHeight = element.height(),
				innerWidth = element.width(),
				outerHeight = element.outerHeight(true),
				outerWidth = element.outerWidth(true);
			// No padding, border, or margin, no need to wrap.
			if (innerHeight == outerHeight && innerWidth == outerWidth) {
				return element;
			}

			// Wrap the element
			var props = zk.copy({
					boxSizing: 'border-box',
					height: '100%',
					width: '100%'
				}, element.css([
					'marginLeft', 'marginRight', 'marginTop', 'marginBottom',
					'paddingLeft', 'paddingRight', 'paddingTop', 'paddingBottom',
					'borderLeftWidth', 'borderRightWidth', 'borderTopWidth', 'borderBottomWidth',
					'borderLeftColor', 'borderRightColor', 'borderTopColor', 'borderBottomColor',
					'borderLeftStyle', 'borderRightStyle', 'borderTopStyle', 'borderBottomStyle'
				])) as Record<string, string>,
				wrapper = jq('<div></div>')
					.addClass('ui-effects-wrapper')
					.css(props),
				active = document.activeElement ?? document.body;

			element.wrapInner(wrapper);

			if (active && (element[0] === active || jq.contains(element[0], active))) {
				jq(active).trigger('focus');
			}

			return element.css({
				border: 'none',
				margin: 0,
				padding: 0
			});
		}
		/** @internal */
		_removeWrapper(element: JQuery): JQuery {
			var active = document.activeElement,
				wrapped = element.children('.ui-effects-wrapper');
			if (wrapped.length) {
				var children = wrapped.contents();
				if (children.length)
					children.unwrap();
				else
					wrapped.remove();
				if (active && (element[0] === active || jq.contains(element[0], active))) {
					jq(active).trigger('focus');
				}
			}
			return element;
		}
	}
}
zk.copy(window, anima_global);