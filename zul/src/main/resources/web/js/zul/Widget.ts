/* Widget.ts

	Purpose:

	Description:

	History:
		Fri Nov  7 17:14:59     2008, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/** The ZUL widgets and utilities
 */

export interface PopupParams {
	id?: string;
	position?: string;
	delay?: number;
	ref?: zul.wgt.Ref;
	x?: number;
	y?: number;
	type?: string;
}

//Tooltip
var _tt_inf: {
	tip: zul.wgt.Popup;
	ref: zul.Widget;
	params: PopupParams;
	timer: number;
} | undefined,
	_tt_tmClosing: number | undefined,
	_tt_tip: zul.wgt.Popup | undefined,
	_tt_ref: zul.Widget | undefined;
function _tt_beforeBegin(ref: zul.Widget): boolean {
	if (_tt_tip && !_tt_tip.isOpen()) { //closed by other (such as clicking on menuitem)
		_tt_clearOpening_();
		_tt_clearClosing_();
		_tt_tip = _tt_ref = undefined;
	}

	var overTip = _tt_tip && zUtl.isAncestor(_tt_tip, ref);
	if (overTip) _tt_clearClosing_();
	return !overTip;
}
function _tt_begin(tip: zul.wgt.Popup, ref: zul.Widget, params: PopupParams, event: zk.Event): void {
	if (_tt_tip != tip || _tt_ref != ref) {
		_tt_close_();
		_tt_inf = {
			tip: tip, ref: ref, params: params,
			timer: setTimeout(function () {_tt_open_(event);}, params.delay !== undefined ? params.delay : zk.tipDelay)
		};
	} else
		_tt_clearClosing_();
}
function _tt_end(ref: zul.Widget): void {
	if (_tt_ref == ref || (_tt_tip as unknown as zul.Widget) == ref) {
		_tt_clearClosing_();
		_tt_tmClosing = setTimeout(_tt_close_, 100);
		//don't cloes immediate since user might move from ref to toolip
	} else
		_tt_clearOpening_();
}
function _tt_clearOpening_(): void {
	var inf = _tt_inf;
	if (inf) {
		_tt_inf = undefined;
		clearTimeout(inf.timer);
	}
}
function _tt_clearClosing_(): void {
	var tmClosing = _tt_tmClosing;
	if (tmClosing) {
		_tt_tmClosing = undefined;
		clearTimeout(tmClosing);
	}
}
function _tt_open_(event: zk.Event): undefined {
	var inf = _tt_inf;
	if (inf) {
		_tt_tip = inf.tip,
			_tt_ref = inf.ref;
		_tt_inf = undefined;

		var n = _tt_ref.$n();
		// B65-ZK-1934: If reference's dom is null or not visible, then just return.
		if (!n || !zk(n).isRealVisible())
			return _tt_tip = _tt_ref = undefined;

		// `params.x/y` should be `number` throughout except being initialized by Java.
		// Hence, we define `params.x/y` as number and force-cast to string here.
		var params = inf.params,
			x = params.x as unknown as string,
			y = params.y as unknown as string;
		if (x)
			params.x = _parseParamFunc(event, x);
		if (y)
			params.y = _parseParamFunc(event, y);

		var xy: zk.Offset = params.x !== undefined ? [params.x, params.y!] : zk.currentPointer;
		_tt_tip.open(params.ref || _tt_ref, xy, zul.Widget._getPopupPosition(params), {focusFirst: true, sendOnOpen: true});
	}
}
function _tt_close_(): void {
	_tt_clearOpening_();
	_tt_clearClosing_();

	var tip = _tt_tip;
	if (tip?.desktop) {
		// Bug ZK-1222, ZK-1594
		// If the tooltip (popup) and mouse pointer overlapped, a TooltipOut event
		// will be triggered again that closes the tooltip immediately, then another
		// TooltipOver event will open the tooltip again...
		// If mouse pointer still overlapped on tooltip, do not close.
		// IE10: Bug ZK-1519, Chrome: Bug ZK-3583
		var $tip = jq(tip.$n()),
			$tipOff = $tip.offset()!,
			pointer = zk.currentPointer;
		if ((pointer[0] >= $tipOff.left && pointer[0] <= ($tipOff.left + $tip.width()!))
			&& (pointer[1] >= $tipOff.top && pointer[1] <= ($tipOff.top + $tip.height()!)))
			return;
		_tt_tip = _tt_ref = undefined;
		tip.close({sendOnOpen: true});
	}
}
function _setCtrlKeysErr(msg: string): void {
	zk.error('setCtrlKeys: ' + msg);
}
function _parseParamFunc(event: zk.Event | undefined, funcBody: string): number {
	if (funcBody.includes('(') && funcBody.includes(')')) {
		// eslint-disable-next-line @typescript-eslint/no-implied-eval -- a popup position's x or y may be a JavaScript expression
		var func = new Function('event', 'return ' + funcBody + ';');
		return func(event) as number;
	} else {
		return zk.parseInt(funcBody);
	}
}
export type ParsedCtlKeys = Record<number, boolean>[];

/** The base class for ZUL widget.
 * <p>The corresponding Java class is org.zkoss.zul.impl.XulElement.
 * <p>If a widget has a client attribute 'scrollable', it will listen `onScroll` event.
 */
@zk.WrapClass('zul.Widget')
export class Widget<TElement extends HTMLElement = HTMLElement> extends zk.Widget<TElement> {
	/** @internal */
	_context?: string;
	/** @internal */
	_popup?: string;
	/** @internal */
	_doScrollableSyncScroll?: (() => void);
	/** @internal */
	_tooltip?: string;
	/** @internal */
	_ctrlKeys?: string;
	/** @internal */
	_parsedCtlKeys?: ParsedCtlKeys;

	// eslint-disable-next-line @typescript-eslint/no-useless-constructor
	constructor(props?: Record<string, unknown> | typeof zkac) {
		super(props);
	}

	/**
	 * Binds the widget; in addition to the default, it listens to the `scroll` event
	 * of the cave node if the DOM element carries the `data-scrollable` attribute.
	 * @see {@link zk.Widget.bind_}
	 */
	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
		// B70-ZK-2069: some widget need fire onScroll event, which has
		// characteristic of container
		if (jq(this.uuid, zk).data('scrollable')) { // Avoid caching $n() too early
			this._doScrollableSyncScroll = zUtl.throttle(function (this: zk.Object) {
				if (jq(this).data('scrollable')) {
					zWatch.fireDown('onScroll', this);
					zWatch.fire('_onSyncScroll', this); // ZK-4408: for Popup only
				}
			}, 1000 / 60); // 60fps
			this.domListen_(this.getCaveNode()!, 'onScroll', '_doScrollableSyncScroll');
		}
	}

	/**
	 * Unbinds the widget; it also stops listening to the `scroll` event started by
	 * {@link bind_}.
	 * @see {@link zk.Widget.unbind_}
	 */
	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		if (this._doScrollableSyncScroll) {
			this.domUnlisten_(this.getCaveNode()!, 'onScroll', '_doScrollableSyncScroll');
		}
		super.unbind_(skipper, after, keepRod);
	}

	/**
	 * Returns the ID of the popup ({@link zul.wgt.Popup}) that should appear
	 * when the user right-clicks on the element (aka., context menu).
	 * @returns the popup ID, or the `uuid(comp_uuid)` form, possibly followed by the
	 * position, as set by {@link setContext}; `undefined` if none.
	 * @defaultValue `undefined` (no context menu; the server's `null`)
	 */
	getContext(): string | undefined {
		return this._context;
	}

	/**
	 * Sets the ID of the popup ({@link zul.wgt.Popup}) that should appear
	 * when the user right-clicks on the element (aka., context menu).
	 * @param context - the ID of the popup widget, optionally followed by the
	 * position, such as `id, position=before_start`.
	 * @see {@link getContext}
	 */
	setContext(context: string): this
	/**
	 * Sets the popup ({@link zul.wgt.Popup}) that should appear
	 * when the user right-clicks on the element (aka., context menu).
	 *
	 * The popup widget is stored as `uuid(comp_uuid)`. Use the string overload to
	 * pass a position or coordinates.
	 *
	 * An `onOpen` event is sent to the context menu if it is going to
	 * appear. Therefore, developers can manipulate it dynamically
	 * (perhaps based on `OpenEvent.getReference`) by listening to the `onOpen`
	 * event.
	 *
	 * The popup is searched by ID: it first searches the ID space of this widget,
	 * and then the other ID spaces in the same browser window (which might have one or
	 * multiple desktops). If there are two widgets with the same ID in different ID
	 * spaces, specify the UUID with `uuid(comp_uuid)`.
	 *
	 * The string overload accepts the following formats, where the position is the
	 * one of {@link zul.wgt.Popup.open} (`at_pointer` if neither a position nor
	 * coordinates are given):
	 * - `id, position`
	 * - `id, position=before_start`
	 * - `id, x=15, y=20`
	 * - `uuid(comp_uuid), position`
	 * - `uuid(comp_uuid), x=15, y=20`
	 *
	 * `x` and `y` can also be an expression in parentheses that is evaluated, with
	 * the widget event (`zk.Event`) as `event` in scope, when the menu opens.
	 * `type=toggle` closes the menu if
	 * it is already open.
	 * @example
	 * Set the context menu by ID, UUID, widget, position or coordinates:
	 * ```ts
	 * wgt.setContext('an_id');
	 * wgt.setContext('uuid(an_uuid)');
	 * wgt.setContext(a_popup);
	 * wgt.setContext('an_id, start_before');
	 * wgt.setContext('an_id, x=(zk.currentPointer[0] + 10), y=20');
	 * ```
	 * @param context - the popup widget.
	 * @see {@link getContext}
	 */
	setContext(context: zul.wgt.Popup): this
	setContext(context: zul.wgt.Popup | string): this {
		if (context instanceof zk.Widget)
			context = 'uuid(' + context.uuid + ')';
		this._context = context;
		return this;
	}

	/**
	 * Returns the ID of the popup ({@link zul.wgt.Popup}) that should appear
	 * when the user clicks on the element.
	 * @returns the popup ID, or the `uuid(comp_uuid)` form, possibly followed by the
	 * position, as set by {@link setPopup}; `undefined` if none.
	 * @defaultValue `undefined` (no popup; the server's `null`)
	 */
	getPopup(): string | undefined {
		return this._popup;
	}

	/**
	 * Sets the ID of the popup ({@link zul.wgt.Popup}) that should appear
	 * when the user clicks on the element.
	 * @param popup - the ID of the popup widget, optionally followed by the
	 * position, such as `id, position=before_start`.
	 * @see {@link getPopup}
	 */
	setPopup(popup: string): this
	/**
	 * Sets the popup ({@link zul.wgt.Popup}) that should appear
	 * when the user clicks on the element.
	 *
	 * The popup widget is stored as `uuid(comp_uuid)`. Use the string overload to
	 * pass a position or coordinates.
	 *
	 * An `onOpen` event is sent to the popup if it is going to
	 * appear. Therefore, developers can manipulate it dynamically
	 * (perhaps based on `OpenEvent.getReference`) by listening to the `onOpen`
	 * event.
	 *
	 * The popup is searched by ID: it first searches the ID space of this widget,
	 * and then the other ID spaces in the same browser window (which might have one or
	 * multiple desktops). If there are two widgets with the same ID in different ID
	 * spaces, specify the UUID with `uuid(comp_uuid)`.
	 *
	 * The string overload accepts the following formats, where the position is the
	 * one of {@link zul.wgt.Popup.open} (`at_pointer` if neither a position nor
	 * coordinates are given):
	 * - `id, position`
	 * - `id, position=before_start`
	 * - `id, x=15, y=20`
	 * - `uuid(comp_uuid), position`
	 * - `uuid(comp_uuid), x=15, y=20`
	 *
	 * `x` and `y` can also be an expression in parentheses that is evaluated, with
	 * the widget event (`zk.Event`) as `event` in scope, when the popup opens.
	 * `type=toggle` closes the popup
	 * if it is already open.
	 * @example
	 * Set the popup by ID, UUID, widget, position or coordinates:
	 * ```ts
	 * wgt.setPopup('an_id');
	 * wgt.setPopup('uuid(an_uuid)');
	 * wgt.setPopup(a_popup);
	 * wgt.setPopup('an_id, start_before');
	 * wgt.setPopup('an_id, x=(zk.currentPointer[0] + 10), y=20');
	 * ```
	 * @param popup - the popup widget.
	 * @see {@link getPopup}
	 */
	setPopup(popup: zul.wgt.Popup): this
	// eslint-disable-next-line zk/tsdocValidation
	/** This overload is for internal use @internal */
	setPopup(popup: zul.wgt.Popup | string): this
	setPopup(popup: zul.wgt.Popup | string): this {
		if (popup instanceof zk.Widget)
			popup = 'uuid(' + popup.uuid + ')';
		this._popup = popup;
		return this;
	}

	/**
	 * Returns the ID of the popup ({@link zul.wgt.Popup}) that should be used
	 * as a tooltip window when the mouse hovers over the element for a moment.
	 * The tooltip will automatically disappear when the mouse is moved away.
	 * @returns the popup ID, or the `uuid(comp_uuid)` form, possibly followed by the
	 * position, as set by {@link setTooltip}; `undefined` if none.
	 * @defaultValue `undefined` (no tooltip; the server's `null`)
	 */
	getTooltip(): string | undefined {
		return this._tooltip;
	}

	/**
	 * Sets the ID of the popup ({@link zul.wgt.Popup}) that should be used
	 * as a tooltip window when the mouse hovers over the element for a moment.
	 * @param tooltip - the ID of the popup widget, optionally followed by the
	 * position and delay, such as `id, position=before_start, delay=500`.
	 * @see {@link getTooltip}
	 */
	setTooltip(tooltip: string): this
	/**
	 * Sets the popup ({@link zul.wgt.Popup}) that should be used
	 * as a tooltip window when the mouse hovers over the element for a moment.
	 *
	 * The popup widget is stored as `uuid(comp_uuid)`. Use the string overload to
	 * pass a position, a delay or coordinates.
	 *
	 * An `onOpen` event is sent to the tooltip if it is going to
	 * appear. Therefore, developers can manipulate it dynamically
	 * (perhaps based on `OpenEvent.getReference`) by listening to the `onOpen`
	 * event.
	 *
	 * The popup is searched by ID: it first searches the ID space of this widget,
	 * and then the other ID spaces in the same browser window (which might have one or
	 * multiple desktops). If there are two widgets with the same ID in different ID
	 * spaces, specify the UUID with `uuid(comp_uuid)`.
	 *
	 * The string overload accepts the following formats, where the position is the
	 * one of {@link zul.wgt.Popup.open} (`at_pointer` if neither a position nor
	 * coordinates are given) and the delay, in milliseconds, defaults to
	 * {@link zk.tipDelay}:
	 * - `id, position`
	 * - `id, position=before_start, delay=500`
	 * - `id, x=15, y=20`
	 * - `uuid(comp_uuid), position`
	 * - `uuid(comp_uuid), x=15, y=20`
	 *
	 * `x` and `y` can also be an expression in parentheses that is evaluated, with
	 * the widget event (`zk.Event`) as `event` in scope, when the tooltip opens.
	 * @example
	 * Set the tooltip by ID, UUID, widget, position or coordinates:
	 * ```ts
	 * wgt.setTooltip('an_id');
	 * wgt.setTooltip('uuid(an_uuid)');
	 * wgt.setTooltip(a_popup);
	 * wgt.setTooltip('an_id, start_before');
	 * wgt.setTooltip('an_id, x=(zk.currentPointer[0] + 10), y=20');
	 * ```
	 * @param tooltip - the popup widget.
	 * @see {@link getTooltip}
	 */
	setTooltip(tooltip: zul.wgt.Popup): this
	setTooltip(tooltip: zul.wgt.Popup | string): this {
		if (tooltip instanceof zk.Widget)
			tooltip = 'uuid(' + tooltip.uuid + ')';
		this._tooltip = tooltip;
		return this;
	}

	/**
	 * Returns what keystrokes to intercept.
	 * @returns the keystroke string set by {@link setCtrlKeys}; `undefined` if none.
	 * @defaultValue `undefined` (the server's `null`)
	 */
	getCtrlKeys(): string | undefined {
		return this._ctrlKeys;
	}

	/**
	 * Sets what keystrokes to intercept.
	 *
	 * The string could be a combination of the following:
	 * - `^k`: a control key, i.e., Ctrl+k, where k could be a~z, 0~9, #n
	 * - `@k`: an alt key, i.e., Alt+k, where k could be a~z, 0~9, #n
	 * - `$n`: a shift key, i.e., Shift+n, where n could be #n.
	 *   Note: $a ~ $z are not supported.
	 * - `%k`: a meta (Mac command) key, i.e., Cmd+k, where k could be a~z, 0~9, #n
	 * - `#home`, `#end`, `#ins`, `#del`, `#bak` (Backspace), `#tab`, `#space`
	 * - `#left`, `#right`, `#up`, `#down`: the arrow keys
	 * - `#pgup`, `#pgdn`: PageUp and PageDown
	 * - `#f1` ~ `#f12`: the function keys
	 *
	 * An empty string clears the setting. A malformed string is reported by
	 * `zk.error` and leaves the previous setting unchanged.
	 *
	 * For example,
	 * - `^a^d@c#f10#left#right`: intercepts Ctrl+A, Ctrl+D, Alt+C, F10, Left and
	 *   Right.
	 * - `^#left`: Ctrl+Left.
	 * - `^#f1`: Ctrl+F1.
	 * - `@#f3`: Alt+F3.
	 * @param ctrlKeys - the keystrokes to intercept.
	 * @see {@link getCtrlKeys}
	 */
	setCtrlKeys(ctrlKeys: string): this {
		if (this._ctrlKeys == ctrlKeys) return this;
		if (!ctrlKeys) {
			this._ctrlKeys = this._parsedCtlKeys = undefined;
			return this;
		}
		//ext(#), ctrl(001), alt(010), ctrl + alt(011), shift(100), ctrl + shift(101), alt + shift(110), ctrl + alt + shift(111)
		var parsed: ParsedCtlKeys = [{}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}],
			which = 0;
		for (var j = 0, len = ctrlKeys.length; j < len; ++j) {
			var cc = ctrlKeys.charAt(j);
			switch (cc) {
				case '^': //ctrl
				case '@': //alt
				case '$': //shift
				case '%': //meta
					var flag = cc == '^' ? 1 : cc == '@' ? 2 : cc == '$' ? 4 : 8;
					if ((which & flag) != 0) {
						_setCtrlKeysErr('Unexpected key combination: ' + ctrlKeys);
						return this;
					} else
						which |= flag;
					break;
				case '#': {
					var k = j + 1;
					for (; k < len; ++k) {
						var c2 = ctrlKeys.charAt(k);
						if ((c2 > 'Z' || c2 < 'A') && (c2 > 'z' || c2 < 'a')
							&& (c2 > '9' || c2 < '0'))
							break;
					}
					if (k == j + 1) {
						_setCtrlKeysErr('Unexpected character # in ' + ctrlKeys);
						return this;
					}

					let cc: number;
					var s = ctrlKeys.substring(j + 1, k).toLowerCase();
					if ('pgup' == s) cc = 33;
					else if ('pgdn' == s) cc = 34;
					else if ('end' == s) cc = 35;
					else if ('home' == s) cc = 36;
					else if ('left' == s) cc = 37;
					else if ('up' == s) cc = 38;
					else if ('right' == s) cc = 39;
					else if ('down' == s) cc = 40;
					else if ('ins' == s) cc = 45;
					else if ('del' == s) cc = 46;
					else if ('bak' == s) cc = 8;
					else if ('tab' == s) cc = 9;
					else if ('space' == s) cc = 32;
					else if (s.length > 1 && s.startsWith('f')) {
						var v = zk.parseInt(s.substring(1));
						if (v == 0 || v > 12) {
							_setCtrlKeysErr('Unsupported function key: #f' + v);
							return this;
						}
						cc = 112 + v - 1;
					} else {
						_setCtrlKeysErr('Unknown #' + s + ' in ' + ctrlKeys);
						return this;
					}

					parsed[which][cc] = true;
					which = 0;
					j = k - 1;
					break;
				}
				default:
					if (!which || ((cc > 'Z' || cc < 'A')
						&& (cc > 'z' || cc < 'a') && (cc > '9' || cc < '0'))) {
						_setCtrlKeysErr('Unexpected character ' + cc + ' in ' + ctrlKeys);
						return this;
					}
					if (which == 4) {
						_setCtrlKeysErr('$a - $z not supported (found in ' + ctrlKeys + '). Allowed: $#f1, $#home and so on.');
						return this;
					}

					if (cc <= 'z' && cc >= 'a')
						cc = cc.toUpperCase();
					parsed[which][cc.charCodeAt(0)] = true;
					which = 0;
					break;
			}
		}

		this._parsedCtlKeys = parsed;
		this._ctrlKeys = ctrlKeys;
		return this;
	}

	/**
	 * Parses a `context`, `popup` or `tooltip` string, such as
	 * `id, position=before_start, delay=500`, into {@link PopupParams}.
	 * @param txt - the string to parse.
	 * @param event - the event used to evaluate an `x` or `y` expression in parentheses;
	 * for `context` and `popup` only, a tooltip evaluates them when it opens.
	 * @returns the parsed parameters.
	 * @internal
	 */
	_parsePopParams(txt: string, event?: zk.Event): PopupParams {
		var params: {
			id?: string;
			position?: string;
			delay?: number | string;
			ref?: zul.wgt.Ref | undefined;
			x?: number | string;
			y?: number | string;
			type?: string;
		} = {},
			index = txt.indexOf(','),
			start = txt.indexOf('='),
			t = txt;
		if (start != -1)
			t = txt.substring(0, txt.substring(0, start).lastIndexOf(','));

		if (index != -1) {
			params.id = t.substring(0, index).trim();
			var t2 = t.substring(index + 1, t.length);
			if (t2)
				params.position = t2.trim();

			zk.copy(params, zUtl.parseMap(txt.substring(t.length, txt.length)));
		} else
			params.id = txt.trim();

		if (this._popup || this._context) { //should prepare tooltip in _tt_open_
			var x = params.x as string, y = params.y as string;
			if (x)
				params.x = _parseParamFunc(event, x);
			if (y)
				params.y = _parseParamFunc(event, y);
		}
		if (params.delay)
			params.delay = zk.parseInt(params.delay);
		if (params.ref)
			params.ref = this._smartFellow(params.ref as string);
		return params as PopupParams;
	}

	/**
	 * Opens the {@link getPopup | popup} if there is one; then handles the click as
	 * {@link zk.Widget.doClick_} does.
	 *
	 * The popup is opened (asynchronously) at the pointer or at the specified
	 * position, unless the click is ignored ({@link shallIgnoreClick_}) or has been
	 * consumed by another popup. The DOM event is stopped when a popup is opened.
	 * @param evt - the widget event.
	 * @param popupOnly - `true` to only handle the popup and skip the default
	 * handling of {@link zk.Widget.doClick_} (that is, not to fire `onClick`).
	 */
	override doClick_(evt: zk.Event, popupOnly?: boolean): void {
		if (!this.shallIgnoreClick_(evt) && !evt.contextSelected) {
			var params = this._popup ? this._parsePopParams(this._popup, evt) : {},
				popup = this._smartFellow(params.id) as zul.wgt.Popup | undefined;
			if (popup) {
				evt.contextSelected = true;

				// to avoid a focus in IE, we have to pop up it later. for example, zksandbox/#t5
				var self = this,
					xy: zk.Offset = params.x !== undefined ? [params.x, params.y!]
						: [evt.pageX, evt.pageY];
				// F70-ZK-2007: When type=toggle, close the popup
				if (params.type && params.type == 'toggle' && popup.isOpen()) {
					popup.close({sendOnOpen: true});
				} else {
					setTimeout(function () { // F70-ZK-2007: Add the type and button number information
						if (self.desktop)
							popup!.open(params.ref || self, xy, zul.Widget._getPopupPosition(params), {focusFirst: true, sendOnOpen: true, type: params.type, which: 1});
					}, 0);
				}
				evt.stop({dom: true});
			}
		}
		if (popupOnly !== true)
			super.doClick_(evt); // super method doesn't accept a second parameter
	}

	/**
	 * Opens the {@link getContext | context menu} if there is one; then handles the
	 * right-click as {@link zk.Widget.doRightClick_} does.
	 *
	 * The context menu is opened (asynchronously) at the pointer or at the specified
	 * position, unless the click is ignored ({@link shallIgnoreClick_}) or has been
	 * consumed by another context menu. The DOM event is stopped when a menu is
	 * opened.
	 * @param evt - the widget event.
	 */
	override doRightClick_(evt: zk.Event): void {
		if (!this.shallIgnoreClick_(evt) && !evt.contextSelected) {
			var params = this._context ? this._parsePopParams(this._context, evt) : {},
				ctx = this._smartFellow(params.id) as zul.wgt.Popup | undefined;
			if (ctx) {
				evt.contextSelected = true;

				// to avoid a focus in IE, we have to pop up it later. for example, zksandbox/#t5
				var self = this,
					xy: zk.Offset = params.x !== undefined ? [params.x, params.y!]
						: [evt.pageX, evt.pageY];
				// F70-ZK-2007: When type=toggle, close the popup
				if (params.type && params.type == 'toggle' && ctx.isOpen()) {
					ctx.close({sendOnOpen: true});
				} else {
					setTimeout(function () { // F70-ZK-2007: Add the type and button number information
						if (self.desktop)
							ctx!.open(params.ref || self, xy, zul.Widget._getPopupPosition(params), {focusFirst: true, sendOnOpen: true, type: params.type, which: 3}); //Bug #2870620
					}, 0);
				}
				evt.stop({dom: true});
			}
		}
		super.doRightClick_(evt);
	}

	/**
	 * Schedules the {@link getTooltip | tooltip} to open if there is one and no
	 * descendant has already done so; then calls {@link zk.Widget.doTooltipOver_}.
	 * @param evt - the widget event.
	 */
	override doTooltipOver_(evt: zk.Event): void {
		if (!evt.tooltipped && _tt_beforeBegin(this)) {
			var params = this._tooltip ? this._parsePopParams(this._tooltip) : {},
				tip = this._smartFellow(params.id) as zul.wgt.Popup | undefined;
			if (tip) {
				evt.tooltipped = true;
				//still call parent's doTooltipOver_ for better extensibility (though not necessary)
				_tt_begin(tip, this, params, evt);
			}
		}
		super.doTooltipOver_(evt);
	}

	/**
	 * Schedules the tooltip to close (or cancels its pending opening); then calls
	 * {@link zk.Widget.doTooltipOut_}.
	 * @param evt - the widget event.
	 */
	override doTooltipOut_(evt: zk.Event): void {
		_tt_end(this);
		super.doTooltipOut_(evt);
	}

	/**
	 * Looks up a widget by ID, or by `uuid(comp_uuid)`.
	 * @internal
	 */
	_smartFellow(id?: string): zk.Widget | undefined {
		return id ? id.startsWith('uuid(') && id.endsWith(')') ?
			zk.Widget.$(id.substring(5, id.length - 1)) :
			this.$f(id, true) : undefined;
	}

	//B70-ZK-2435: catch key down event right now rather than propagate it
	/**
	 * Handles the key down; if {@link getCtrlKeys}, `onOK` or `onCancel` is listened,
	 * {@link afterKeyDown_} is called first and the parent is called only if
	 * `afterKeyDown_` returns `false`. Otherwise, it is the same as
	 * {@link zk.Widget.doKeyDown_}.
	 * @param evt - the widget event.
	 */
	override doKeyDown_(evt: zk.Event): void {
		if (this.getCtrlKeys() || this.isListen('onOK') || this.isListen('onCancel')) {
			//B70-ZK-2532: if afterKeyDown_ doesn't handle evt, then propagate to super
			if (!this.afterKeyDown_(evt))
				super.doKeyDown_(evt);
		} else
			super.doKeyDown_(evt);
	}

	/**
	 * Handles the control keys, `onOK` and `onCancel` included, after
	 * {@link doKeyDown_} when the event propagation is not stopped; also called with
	 * `simulated` set when no widget has the focus.
	 *
	 * `Enter` is `onOK`, `Esc` is `onCancel` and the other keys are `onCtrlKey`
	 * (those of {@link setCtrlKeys}). `Enter` is left alone when the target is a
	 * `textarea`, a `button` (unless its ID ends with `-a`) or an
	 * `input[type=button]`. It looks up from the target for the first widget
	 * listening to the event (for `onCtrlKey`, also with a matching key); if none, it
	 * returns `false`. Otherwise it stops the event, and then, in a later task, calls
	 * {@link beforeCtrlKeys_} from the target up to that widget (the firing is
	 * skipped as soon as one returns a truthy value) and fires the event on that
	 * widget with `reference` set to the target.
	 *
	 * Subclasses override it to handle keys themselves, and call `super` for the rest.
	 * @param evt - the widget event.
	 * @param simulated - if the event was not sent to the widget originally (rather,
	 * it is caused by pressing when none of widget but document gains the focus).
	 * It is not used by this implementation.
	 * @returns `true` if the event has been processed (and stopped).
	 * @see {@link setCtrlKeys}
	 * @protected
	 */
	afterKeyDown_(evt: zk.Event, simulated?: boolean): boolean {
		var keyCode = evt.keyCode, evtnm = 'onCtrlKey', okcancel, commandKey = zk.mac && evt.metaKey;
		switch (keyCode) {
			case 13: { //ENTER
				const target = evt.domTarget, tn = jq.nodeName(target);
				if (tn == 'textarea' || (tn == 'button'
					// if button's ID end with '-a' still fire onOK(Like Listbox and Menupopup)
					&& (!target.id || !target.id.endsWith('-a')))
					|| (tn == 'input' && (target as HTMLInputElement).type.toLowerCase() == 'button'))
					return false; //don't change button's behavior (Bug 1556836)
				okcancel = evtnm = 'onOK';
				break;
			}
			case 27: //ESC
				okcancel = evtnm = 'onCancel';
				break;
			case 16: //Shift
			case 17: //Ctrl
			case 18: //Alt
				return false;
			case 45: //Ins
			case 46: //Del
			case 8: //Backspace
			case 9: //Tab
			case 32: //Space
				break;
			default:
				if ((keyCode >= 33 && keyCode <= 40) //PgUp, PgDn, End, Home, L, U, R, D
					|| (keyCode >= 112 && keyCode <= 123) //F1: 112, F12: 123
					|| evt.ctrlKey || evt.altKey || commandKey)
					break;
				return false;
		}

		var target = evt.target,
			wgt: zk.Widget & {_parsedCtlKeys?: ParsedCtlKeys} | undefined = target;
		for (;; wgt = wgt.parent) {
			if (!wgt) return false;
			if (!wgt.isListen(evtnm, {any: true})) continue;

			if (okcancel)
				break;

			var parsed = wgt._parsedCtlKeys, which = 0;
			if (parsed) {
				if (evt.ctrlKey)
					which |= 1;
				if (evt.altKey)
					which |= 2;
				if (evt.shiftKey)
					which |= 4;
				if (commandKey)
					which |= 8;
				if (parsed[which][keyCode])
					break;
			}
		}

		//Bug 3304408: SELECT fixes the selected index later than mousedown
		//so we have to defer the firing of ctrl keys
		setTimeout(function () {
			interface WidgetBeforeCtrlKeys extends zk.Widget {
				/** @internal */
				beforeCtrlKeys_?(evt: zk.Event): unknown;
			}
			for (var w: WidgetBeforeCtrlKeys = target; ; w = w.parent!) {
				if (w.beforeCtrlKeys_?.(evt))
					return;
				if (w == wgt) break;
			}
			wgt.fire(evtnm, zk.copy({reference: target}, evt.data));
		}, 0);

		evt.stop();
		if (jq.nodeName(evt.domTarget, 'select'))
			evt.stop({dom: true, revoke: true}); //Bug 1756559: don't stop DOM since it affects IE and Opera's SELECT's closing dropdown

		return true;
	}

	/**
	 * Called, from the target widget up to the one that fires the event, before a
	 * control key (`onCtrlKey`, `onOK` or `onCancel`; see {@link afterKeyDown_}) is
	 * fired.
	 *
	 * This implementation does nothing. It is usually overridden by a stateful widget,
	 * such as an input box, to update its state to the server, such as firing the
	 * `onChange` event. {@link afterKeyDown_} skips the firing of the control key when
	 * a call returns a truthy value, although this declaration returns nothing.
	 * @param _evt - the widget event.
	 * @protected
	 */
	beforeCtrlKeys_(_evt: zk.Event): void {
		// empty on purpose
	}

	/**
	 * Returns the tooltip that is currently open.
	 * @returns the tooltip that is opened, or `undefined` if no tooltip is opened.
	 * @since 5.0.5
	 */
	static getOpenTooltip(): zul.wgt.Popup | undefined {
		return _tt_tip?.isOpen() ? _tt_tip : undefined;
	}

	/**
	 * Returns the position to open a popup at: the specified one, `undefined` if
	 * coordinates are specified, or `at_pointer`.
	 * @internal
	 */
	static _getPopupPosition(params: PopupParams): string | undefined {
		if (params.position)
			return params.position;
		if ('x' in params || 'y' in params) // ZK-1655
			return undefined;
		return 'at_pointer';
	}
}