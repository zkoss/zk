/* evt.ts

	Purpose:
		ZK Event and ZK Watch
	Description:

	History:
		Thu Oct 23 10:53:17     2008, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
*/
/** The options of a widget event ({@link Event.opts}). */
export interface EventOptions {
	/**
	 * Whether the event is implicit to users, i.e., no progress prompt is shown while
	 * it is sent.
	 */
	implicit?: boolean;
	/**
	 * Whether the event is ignorable, i.e., any error of sending it to the server
	 * is ignored.
	 * An ignorable event is also an implicit event.
	 */
	ignorable?: boolean;
	/**
	 * Whether to send the event to the server even if the widget is not created at
	 * the server.
	 */
	toServer?: boolean;
	/**
	 * The URI to send the Ajax request to. If not specified, the desktop's update
	 * URI is used. The URI is used as is (it is not encoded).
	 */
	uri?: string;
	/**
	 * Whether {@link zWatch.fire} behaves like {@link zWatch.fireDown}. It is set by
	 * `fireDown`.
	 */
	down?: boolean;
	/**
	 * The delay (milliseconds) before {@link zWatch.fire} calls the listeners. A negative
	 * value or omission calls them synchronously (0 still defers to the next tick).
	 */
	timeout?: number;
	/**
	 * Whether the event is deferred, i.e., it is only queued and sent with the next AU
	 * request. It is set by {@link zAu.send} for a negative timeout.
	 */
	defer?: boolean;
	/** Whether the server shall not ignore the event if the session has timed out. */
	serverAlive?: boolean;
	/** Whether to send the request by Ajax even if WebSocket is ready. */
	forceAjax?: boolean;
	/**
	 * Whether to put the AU request in front of the pending
	 * requests ({@link zAu.sendAhead}).
	 */
	sendAhead?: boolean;
	/** Whether {@link zWatch.fire} calls the child listeners before the parents. */
	reverse?: boolean;
	/**
	 * A map of anything that is passed to the `onResponse` watch (see {@link zWatch}).
	 */
	rtags?: Record<string, unknown>;
	/** The start time and coordinates of a swipe. */
	start?: {
		time: number | Date;
		coords: zk.Offset;
	};
	/** The end time and coordinates of a swipe. */
	stop?: {
		time: number | Date;
		coords: zk.Offset;
	};
	/** The direction of a swipe (`left`, `right`, `up` or `down`). */
	dir?: string;
	uploadCallback?: Partial<Pick<XMLHttpRequestEventTarget, `on${keyof XMLHttpRequestEventTargetEventMap}`>>;
	ctl?: boolean; // zul.Imagemap.onclick
	file?: File; // zkbind.Binder
	duplicateIgnore?: boolean; // zkbind.Binder
	repeatIgnore?: boolean; // zkbind.Binder
}

/** The options of {@link Event.stop}. */
export interface EventStopOptions {
	/**
	 * Whether to revoke the stop, i.e., undo the last invocation of {@link Event.stop}.
	 */
	revoke?: boolean;
	/** Whether to stop (or revoke) the event propagation ({@link Event.stopped}). */
	propagation?: boolean;
	/** Whether to stop (or revoke) the native DOM event ({@link Event.domStopped}). */
	dom?: boolean;
	/**
	 * Whether to stop (or revoke) the sending of the AU
	 * request ({@link Event.auStopped}).
	 */
	au?: boolean;
}
/** The class representing a widget event (aka., a ZK event).
 * A widget event is the widget-level event that a widget can fire and the client application can listen.
 *
 * On the other hand, a DOM event ({@link jq.Event}) is the low-level event
 * related to DOM elements. It is usually listened by the implementation of a widget, rather than the client application.
 *
 * In addition, {@link zWatch} is a utility to manage the system-level events,
 * and both the client application and the widget implementation might listen.
 *
 * To fire a widget event, use {@link zk.Widget.fire}.
 * To listen a widget event, use {@link zk.Widget.listen}.
 *
 * Common key codes:
 *
 * | Key | Code | Key | Code | Key | Code |
 * | --- | --- | --- | --- | --- | --- |
 * | BACKSPACE | 8 | TAB | 9 | ENTER | 13 |
 * | SHIFT | 16 | CTRL | 17 | ALT | 18 |
 * | ESC | 27 | PGUP | 33 | PGDN | 34 |
 * | END | 35 | HOME | 36 | LEFT | 37 |
 * | UP | 38 | RIGHT | 39 | DOWN | 40 |
 * | INS | 45 | DEL | 46 | F1 | 112 |
 */
export class Event<TData = unknown> extends zk.Object {
	keys?: zul.wnd.Dimension; // zul.wnd.Window
	/**
	 * Whether an item widget has handled the selection for this event (so ancestors skip
	 * it); set by `zul.sel.ItemWidget`.
	 */
	itemSelected?: boolean; // zul.sel.ItemWidget.prototype.doSelect_
	/**
	 * Whether a tooltip has been opened for this event (so ancestors skip it); set by
	 * `zul.Widget`.
	 */
	tooltipped?: boolean; // zul.Widget.prototype.doTooltipOver_
	/**
	 * Whether a context popup has been opened for this event (so ancestors skip it);
	 * set by `zul.Widget`.
	 */
	contextSelected?: boolean; // zul.Widget.prototype.doClick_

	// dom.ts#metaData
	declare which: number; // non-standard. Tested in zkmax.Chosenbox.prototype.doKeyPress_
	declare metaKey: boolean;
	declare ctrlKey;
	declare altKey;
	declare shiftKey: boolean;

	// dom.ts#mouseData
	declare pageX: number;
	declare pageY: number;

	// dom.ts#keyData
	declare key: string;
	// ECMAScript is deprecating `keyCode`; see https://developer.mozilla.org/en-US/docs/Web/API/KeyboardEvent/keyCode
	// However, ZK uses this field.
	declare keyCode: number; // Tested in zkmax.Chosenbox.prototype.doKeyPress_, but assumed to exist everywhere else.
	declare charCode?: number; // non-standard. Tested in zkmax.Chosenbox.prototype.doKeyPress_

	/**
	 * Whether the event is stopped (see {@link stop}) after its listeners are called.
	 * It is set for the click events that are sent to the server, so that the
	 * popup (such as a context menu) of a widget with a click listener still works.
	 * @defaultValue `false`
	 */
	shallStop = false;

	/**
	 * The target widget.
	 * It is `undefined` for the few events that are created without a target
	 * (they are sent to every desktop).
	 * @see {@link currentTarget}
	 */
	target: zk.Widget;
	/** Indicates the target which is handling this event.
	 * By default, an event will be propagated to its parent, and this member tells which
	 * widget is handling it, while {@link target} is the widget that the event
	 * is targeting.
	 * @see {@link target}
	 */
	currentTarget?: zk.Widget;
	/** The event name, such as `'onChange'`. */
	name: string;
	/** The data which depends on the event.
	 * Data can be any JavaScript object. You can bring a number, a string or a JSON
	 * object to the server side with it.
	 *
	 * The JavaScript JSON object will be transferred to `org.zkoss.json.JSONObject` at
	 * server side as the following:
	 * ```ts
	 * // at client side
	 * var json = { "aa" : [{"a11":"11", "a12":12},{"a21":"21","a22":22.2}],
	 * 	"bb":[{"b11":"31","b12":"32"},{"b21":"41","b22":"42","b23":43}]
	 *   },
	 *   data = {jsonObject:json};
	 *
	 * // at server side
	 * final JSONObject jsonObject = (JSONObject)data.get("jsonObject"); // get JSONObject
	 * // will output "22.2"
	 * System.out.println(((JSONObject)((JSONArray)jsonObject.get("aa")).get(1)).get("a22"));
	 * // will output "class java.lang.Double"
	 * System.out.println(((JSONObject)((JSONArray)jsonObject.get("aa")).get(1)).get("a22").getClass());
	 * ```
	 * However, if data is a plain object (not an array), its properties are copied to the
	 * event instance, except those the event already has (such as `name` and `target`),
	 * which are only in `data`. Thus, you can access them directly with the event instance
	 * as follows.
	 * ```ts
	 * onClick: function (evt) {
	 *   if (evt.altKey) { //it is the same as evt.data.altKey
	 *   }
	 * }
	 * ```
	 */
	data?: TData;
	/**
	 * The options of this event (never `undefined`; an empty map with `rtags`
	 * if the constructor receives none).
	 * @see {@link EventOptions}
	 */
	opts: EventOptions;
	/**
	 * The DOM event that causes this widget event, or `undefined` if not available.
	 */
	domEvent?: JQuery.TriggeredEvent;
	/**
	 * The DOM element that the event is targeting. It is `undefined` if
	 * there is no {@link domEvent}.
	 */
	domTarget!: HTMLElement;

	/**
	 * Indicates whether the event propagation is stopped.
	 * If a listener stops it, the remaining listeners are not called and the
	 * event is not sent to the server.
	 * @defaultValue `false`
	 * @see {@link Event.stop}
	 * @see {@link auStopped}
	 * @see {@link domStopped}
	 */
	stopped = false;
	/**
	 * Indicates whether to stop the sending of the AU request to the server.
	 * @defaultValue `false`
	 * @see {@link Event.stop}
	 * @see {@link stopped}
	 * @see {@link domStopped}
	 */
	auStopped = false;
	/**
	 * Indicates whether to stop the native DOM event.
	 * @defaultValue `false`
	 * @see {@link Event.stop}
	 * @see {@link stopped}
	 * @see {@link auStopped}
	 */
	domStopped = false;

	/**
	 * Creates a widget event.
	 * @param target - the target widget. If omitted, the event is sent to every desktop.
	 * @param name - the event name, such as onClick
	 * @param data - the data depending on the event.
	 * @param opts - the options. Refer to {@link opts}
	 * @param domEvent - the DOM event that causes this widget event.
	 */
	// NOTE: There are 3 instances where `target` is set to `undefined`, but these cases are rare; search for `zk.Event(undefined`.
	constructor(target: zk.Widget | undefined, name: string, data?: TData, opts?: EventOptions, domEvent?: JQuery.TriggeredEvent) { // FIXME: TriggeredEvent missing type parameters
		super();
		this.target = target!;
		this.currentTarget = target;
		this.name = name;
		this.data = data;
		if (data && typeof data == 'object' && !Array.isArray(data))
			zk.$default(this, data);

		this.opts = opts ?? {rtags: {}};
		if (this.domEvent = domEvent)
			this.domTarget = domEvent.target as HTMLElement;
	}
	/**
	 * Adds the options to {@link opts}. An existing option of the same name
	 * is overwritten.
	 * @param opts - a map of options to append to {@link opts}
	 */
	addOptions(opts: EventOptions): void {
		this.opts = Object.assign(this.opts, opts);
	}
	/**
	 * Stops the event propagation, the native DOM event and/or the sending of the
	 * AU request.
	 * ```ts
	 * evt.stop();
	 * evt.stop({propagation:true}); //stop only the event propagation
	 * evt.stop({au:true}); //stop only the sending of the AU request
	 * ```
	 * If you want to revoke the stop of the event propagation, you can specify
	 * `{revoke:true}` to the opts argument.
	 * ```ts
	 * evt.stop({propagation:true,revoke:true}); //revoke the event propagation
	 * ```
	 * Notice that the event won't be sent to the server if the event propagation is
	 * stopped by a listener ({@link stopped}) or the sending is
	 * stopped ({@link auStopped}).
	 *
	 * @param opts - control what to stop.
	 * If omitted, the event propagation ({@link stopped}) and the native DOM event ({@link domStopped}) are both stopped
	 * (but not {@link auStopped}).
	 * For fine control, you can use a combination of the following values:
	 * - `revoke`: revoke the stop, i.e., undo the last invocation of {@link stop}
	 * - `propagation`: stop (or revoke) the event propagation ({@link stopped}).
	 * - `dom`: stop (or revoke) the native DOM event ({@link domStopped}).
	 * - `au`: stop (or revoke) the sending of the AU request to the server
	 *   ({@link auStopped}). Notice that, unlike the propagation and dom options,
	 *   the sending of AU requests won't be stopped if opts is omitted.
	 *   In other words, to stop it, you have to specify the au option explicitly.
	 *
	 * If `opts` is given but a flag is not listed in it, that part is left unchanged.
	 */
	stop(opts?: EventStopOptions): void {
		var b = !opts || !opts.revoke;
		if (!opts || opts.propagation) this.stopped = b;
		if (!opts || opts.dom) this.domStopped = b;
		if (opts?.au) this.auStopped = b;
	}
	/**
	 * Indicates whether a key is currently pressed.
	 * You can also pass more than one key into this method as a key combination, but a
	 * combination only works with modifier keys (ALT/CONTROL/SHIFT/META)
	 * plus at most one other key.
	 * If you combine two (or more) keys that are not modifier keys, it throws an error (a
	 * string) since it is invalid, unless a modifier key listed before the second one is
	 * not down, in which case it returns `false`.
	 * For example:
	 * `isPressed(zKeys.CONTROL, zKeys.ALT, zKeys.ARROWDOWN)` is valid.
	 * `isPressed(zKeys.ARROWDOWN, zKeys.ARROWUP)` is invalid.
	 * @param args - The target key and the modifier keys
	 * @returns `true` if the non-modifier key (if any) is the pressed {@link key} and
	 * every modifier key is down
	 * @since 9.5.0
	 * @see {@link zKeys}
	 */
	isPressed(...args: zKeys[]): boolean {
		let keyCount = 0,
			result = true;
		for (var i = 0, len = args.length; i < len; i++) {
			var arg = args[i];
			if (arg != zKeys.META && arg != zKeys.ALT && arg != zKeys.CONTROL && arg != zKeys.SHIFT) {
				keyCount++;
				if (keyCount > 1)
					throw 'Invalid key combination';
				else if (arg as string != this.key)
					result = false;
			} else if ((arg == zKeys.META && !this.metaKey) || (arg == zKeys.ALT && !this.altKey)
					|| (arg == zKeys.CONTROL && !this.ctrlKey) || (arg == zKeys.SHIFT && !this.shiftKey)) {
				return false;
			}
		}
		return result;
	}
}
/**
 * The watches (system-level events) that can be listened with {@link zWatch.listen}.
 * Each property is a watch name; its value is the listener target (which
 * implements the method of the same name) or a pair of the target and the function.
 */
export interface ClientActivity {
	/** @internal */
	_onSyncScroll: {_onSyncScroll} | [unknown, CallableFunction];
	/** @internal */
	_beforeSizeForRead: {_beforeSizeForRead} | [unknown, CallableFunction];
	/** @internal */
	_onFontsLoaded: {_onFontsLoaded} | [unknown, CallableFunction];
	/** Fired before the sizes are recalculated, e.g., before `onFitSize` and `onSize`. */
	beforeSize: {beforeSize} | [unknown, CallableFunction];
	/** Fired after the sizes are recalculated. */
	afterSize: {afterSize} | [unknown, CallableFunction];
	onBindLevelChange: {onBindLevelChange} | [unknown, CallableFunction];
	/**
	 * Fired after a widget is replaced in the DOM by {@link zk.Widget.replaceWidget}, so
	 * the listeners are re-sorted by their bind level.
	 */
	onBindLevelMove: {onBindLevelMove} | [unknown, CallableFunction];
	/**
	 * Fired to let the widgets with a minimum flex size (`hflex="min"` or `vflex="min"`)
	 * fit their content; it is fired in the reverse order.
	 */
	onFitSize: {onFitSize} | [unknown, CallableFunction];
	/** Fired when widgets are going to be hidden. */
	onHide: {onHide} | [unknown, CallableFunction];
	/**
	 * Fired when the user clicks or focuses somewhere, so floating widgets, such as
	 * popups, can close themselves.
	 */
	onFloatUp: {onFloatUp} | [unknown, CallableFunction];
	/** Fired after the commands of an AU response are processed (with a zero timeout). */
	onResponse: {onResponse} | [unknown, CallableFunction];
	/** Fired after the commands of an AU response are processed, before `onResponse`. */
	onCommandReady: {onCommandReady} | [unknown, CallableFunction];
	onRestore: {onRestore} | [unknown, CallableFunction];
	/** Fired when the browser window or a scrollable widget is scrolled. */
	onScroll: {onScroll} | [unknown, CallableFunction];
	/**
	 * Fired before AU requests are sent to the server; the first argument after the
	 * controller tells whether the requests are implicit.
	 */
	onSend: {onSend} | [unknown, CallableFunction];
	/** Fired when the size of the browser window or of a widget is changed. */
	onSize: {onSize} | [unknown, CallableFunction];
	/** Fired when widgets are shown. */
	onShow: {onShow} | [unknown, CallableFunction];
	/**
	 * Fired when a widget's DOM element is moved to or from a virtual parent (such as a
	 * popup moved under the body), so that its effects, e.g., the shadow, can follow.
	 */
	onVParent: {onVParent} | [unknown, CallableFunction];
	/** Fired when a window is moved. */
	onMove: {onMove} | [unknown, CallableFunction];
}

/** The options of {@link zWatch.fire} and {@link zWatch.fireDown}. */
export interface FireOptions {
	/**
	 * Whether to call the child listeners before the parents (the default
	 * is parent-first).
	 */
	reverse: boolean;
	/**
	 * The delay (milliseconds) before calling the listeners. A negative value or omission
	 * calls them synchronously (0 still defers to the next tick).
	 */
	timeout: number;
	/** Whether the `onFloatUp` watch is triggered by a focus change. */
	triggerByFocus: boolean;
	/** The mouse button that triggers the `onFloatUp` watch. */
	triggerByClick: number;
	/** A map of anything that is passed to the listeners of the `onResponse` watch. */
	rtags: Record<string, unknown>;
}

type WatchInfo = [zk.Widget, (zk.Widget | [zk.Widget, CallableFunction])[]];
let _visiEvts = {onFitSize: true, onSize: true, onShow: true, onHide: true, beforeSize: true, afterSize: true, _onFontsLoaded: true},
	_watches: Record<string, WatchInfo[]> = {}, //Map(watch-name, [object, [watches..]]) [0]: obj, [1]: [inf]
	_dirty: boolean;

// See `ctl.orign` of `zul.wgt.Popup.prototype.onFloatUp`.
// `ZWatchController` was previously named `_Gun` and not exported.
// To export this class, the variables above and functions below are pulled out from `zWatch` (exported later in this file).
/**
 * The controller that a watch listener receives as its first argument.
 * It carries the {@link name} and the {@link origin} of the watch, and lets the
 * listener change the invocation sequence with {@link fire} and {@link fireDown}.
 */
export class ZWatchController extends zk.Object {
	/** The watch name, such as `onSize`. */
	name: string;
	/** The listeners that have not been called yet. */
	xinfs: WatchInfo[];
	/** The arguments passed to the listeners (the controller itself comes first). */
	args: unknown[];
	/** The origin passed to {@link zWatch.fire} or {@link zWatch.fireDown}. */
	origin: zk.Object;
	/** The collected invocations, if the watch is fired in the reverse order. */
	fns?: [CallableFunction, zk.Widget][];

	constructor(name: string, xinfs: WatchInfo[], args: unknown[], org: zk.Object, fns?: [CallableFunction, zk.Widget][]) {
		super();
		this.name = name;
		this.xinfs = xinfs;
		this.args = args;
		this.origin = org;
		this.fns = fns;
	}
	/**
	 * Calls the listeners of the given widget right now (and removes them from
	 * the remaining ones), so they run before the others.
	 * @param ref - the widget whose listeners to call. If omitted, all remaining
	 * listeners are called.
	 */
	fire(ref?: zk.Widget): void {
		let infs: (zk.Widget | [zk.Widget, CallableFunction])[] | undefined, xinf: WatchInfo | undefined,
			name = this.name,
			xinfs = this.xinfs,
			args = this.args,
			fns = this.fns;
		if (ref) {
			for (var j = 0, l = xinfs.length; j < l; ++j)
				if (xinfs[j][0] == ref) {
					infs = xinfs[j][1];
					xinfs.splice(j--, 1);
					--l;
					_invoke(name, infs, ref, args, fns);
				}
		} else
			while (xinf = xinfs.shift())
				_invoke(name, xinf[1], xinf[0], args, fns);
	}
	/**
	 * Calls the listeners of the given widget and of its descendants right now
	 * (and removes them from the remaining ones), so they run before the others.
	 * @param ref - the widget whose listeners and those of its descendants to call
	 */
	fireDown(ref: zk.Widget): void {
		if (!ref || ref.bindLevel == null)
			this.fire(ref);

		(new ZWatchController(this.name, _visiChildSubset(this.name, this.xinfs, ref, true), this.args, this.origin, this.fns))
		.fire();
	}
}

function _invoke(name: string, infs: (zk.Widget | [zk.Widget, CallableFunction])[], o: zk.Widget, args: unknown[], fns?: [CallableFunction, zk.Widget][]): void {
	for (let j = 0, l = infs.length; j < l;) {
		const f = _fn(infs[j++], o, name);

		if (fns)
			fns.push([f, o]); //store it fns first
		else
			f.bind(o)(...(args as []));
	}
	if (name == 'onSize') { //Feature ZK-1672: invoke onAfterSize after onSize
		var after = o.onAfterSize;
		if (after)
			after.call(o, ...(args as []));
	}
}
function _visible(name: string, c: zk.Widget): boolean {
	return !!(c.isWatchable_ && c.isWatchable_(name)); //in future, c might not be a widget
}
//Returns if c is a visible child of p (assuming p is visible)
function _visibleChild(name: string, p: zk.Widget, c: zk.Widget, cache: Record<string, unknown>): boolean {
	for (let w: zk.Widget | undefined = c; w; w = w.parent)
		if (p == w) //yes, c is a child of p
			return !cache || c.isWatchable_(name, p, cache);
	return false;
}
//Returns subset of xinfs that are visible and childrens of p
function _visiChildSubset(name: string, xinfs: WatchInfo[], p: zk.Object & {bindLevel?: number}, remove?: boolean): WatchInfo[] {
	let found: WatchInfo[] = [], bindLevel = p.bindLevel,
		cache = _visiEvts[name] ? {} : false, pvisible;
	if (p instanceof zk.Widget) {//in future, w might not be a widget
		for (let j = xinfs.length; j--;) {
			const xinf = xinfs[j],
				o = xinf[0],
				diff = bindLevel ? bindLevel > o.bindLevel : false;
			if (diff) //neither ancestor, nor this (nor sibling)
				break;

			if (!pvisible && cache) {
				if (!(pvisible = _visible(name, p as never))) //check p first (since _visibleChild checks only o)
					break;
				cache[p.uuid] = true; //cache result to speed up _visiChild
			}

			if (_visibleChild(name, p as never, o, cache)) {
				if (remove)
					xinfs.splice(j, 1);
				found.unshift(xinf); //parent first
			}
		}
	}
	return found;
}
function _visiSubset(name: string, xinfs: WatchInfo[]): WatchInfo[] {
	xinfs = xinfs.$clone(); //make a copy since unlisten might happen
	if (_visiEvts[name])
		for (var j = xinfs.length; j--;)
			if (!_visible(name, xinfs[j][0]))
				xinfs.splice(j, 1);
	return xinfs;
}
function _target(inf: zk.Widget | [zk.Widget, CallableFunction]): zk.Widget {
	return Array.isArray(inf) ? inf[0] : inf;
}
function _fn(inf, o: zk.Widget, name: string): CallableFunction {
	const fn = (Array.isArray(inf) ? inf[1] : o[name]) as undefined | CallableFunction;
	if (!fn)
		throw (o.className || o.widgetName) + ':' + name + ' not found';
	return fn;
}
function _sync(): void {
	if (!_dirty) return;

	_dirty = false;
	for (var nm in _watches) {
		var wts = _watches[nm];
		if (wts.length && wts[0][0].bindLevel != null)
			wts.sort(_cmpLevel);
	}
}
function _bindLevel(a: {bindLevel?: number}): number {
	let a1;
	return (a1 = a.bindLevel) == null || isNaN(a1 as number) ? -1 : a1 as number;
}
function _cmpLevel(a: WatchInfo, b: WatchInfo): number {
	return _bindLevel(a[0]) - _bindLevel(b[0]);
}

/** @internal */
export function _zsyncFns(name: string, org: zk.Object): void {
	if (name == 'onSize' || name == 'onShow' || name == 'onHide') {
		jq.zsync(org);
		if (name == 'onSize')
			setTimeout(zk.doAfterResize, 20); // invoked after mounted
	}
	if (name == 'onResponse')
		jq.doSyncScroll();
}
zk._zsyncFns = _zsyncFns;

function _reversefns(fns: undefined | [CallableFunction, zk.Widget][], args: unknown[]): void {
	if (fns)
		//we group methods together if their parents are the same
		//then we invoke them in the normal order (not reverse), s.t.,
		//child invokes firsd, but also superclass invoked first (first register, first call if same object)
		for (var j = fns.length, k = j - 1, i: number, f: [CallableFunction, zk.Widget], oldp: undefined | zk.Widget, newp: undefined | zk.Widget; j >= 0;) {
			if (--j < 0 || (oldp != (newp = fns[j][1].parent) && oldp)) {
				for (i = j; ++i <= k;) {
					f = fns[i];
					f[0].bind(f[1])(...args);
				}
				k = j;
			}
			oldp = newp;
		}
}
function _fire(name: string, org: zk.Object & {bindLevel?}, opts: EventOptions | undefined | unknown, vararg: IArguments): void {
	const wts = _watches[name];
	if (wts && wts.length) {
		const down = opts && (opts as EventOptions).down && org.bindLevel != null;
		if (down) _sync();

		const args: unknown[] = [],
			fns = opts && (opts as EventOptions).reverse ? [] : undefined,
			gun = new ZWatchController(name,
				down ? _visiChildSubset(name, wts, org) : _visiSubset(name, wts),
				args, org, fns);
		args.push(gun);
		for (var j = 2, l = vararg.length; j < l;) //skip name and origin
			args.push(vararg[j++]);

		if (opts && (opts as EventOptions).timeout != null && (opts as EventOptions).timeout! >= 0)
			setTimeout(function () {
				gun.fire();
				_reversefns(fns, args);
				zk._zsyncFns(name, org);
			}, (opts as EventOptions).timeout);
		else {
			gun.fire();
			_reversefns(fns, args);
			zk._zsyncFns(name, org);
		}
	} else
		zk._zsyncFns(name, org);
}
//Feature ZK-1672: check if already listen to the same listener
function _isListened(wts: unknown[] | undefined, inf: unknown): boolean {
	if (wts) {
		if (Array.isArray(inf)) {
			let isListen = false;
			for (let i = wts.length; i > 0; i--) {
				if (Array.isArray(wts[i]) && (wts[i] as []).$equals(inf)) {
					isListen = true;
					break;
				}
			}
			return isListen;
		}
		return wts.$contains(inf);
	}
	return false;
}

export namespace evt_global {
	/**
	 * A utility to manage watches.
	 *
	 * A watch is a system-level event, such as `onSize` and `beforeSize`. For example,
	 * when an AU request is going to be sent to the server, the `onSend` watch is fired
	 * so the client application and/or the widget implementation can listen to it.
	 *
	 * ### Add a Watch
	 *
	 * To add a listener to a watch, use {@link listen}. The listener must implement a
	 * method with the same name as the watch. For example,
	 * ```ts
	 * MyListener = zk.$extends(zk.Object, {
	 *   onSend: function() {
	 *   }
	 * });
	 * var ml = new MyListener();
	 * zWatch.listen({onSend: ml})
	 * ```
	 *
	 * Then, `ml.onSend` will be called when sending an AU request.
	 *
	 * ### Invocation Sequence
	 *
	 * The watch listener is added in the parent-first sequence if it has a bind level
	 * (`bindLevel`, a typical example is {@link zk.Widget}). Thus, the parent will be
	 * called before its children, if they are all registered to the same watch.
	 * Otherwise, the listeners are called in the order of registration.
	 * A listener can change the sequence with the controller it
	 * receives ({@link ZWatchController}).
	 */
	export class zWatch {
		/**
		 * Registers watch listener(s). For example,
		 * ```ts
		 * zWatch.listen({
		 *   onSize: this,
		 *   onShow: this,
		 *   onHide: [this, this._onHide]
		 * });
		 * ```
		 * As shown above, each key of the infs map is the watch name, and each value is
		 * the target against which the watch listener will be called, or a two-element
		 * array, where the first element is the target and the second the listener
		 * function. For example, `zWatch.listen({onSize: foo})` will cause `foo.onSize`
		 * to be called when `onSize` is fired. The arguments passed are the same
		 * as {@link fire}/{@link fireDown}.
		 *
		 * Note: the order is parent-first (if the target has a bind level, `bindLevel`),
		 * so the invocation ({@link fire}) is from the parent to the child if both
		 * are registered.
		 * @param infs - a map of the watch listeners. Each key of the map is the watch
		 * name, and each value is the target or a two-element array, where the first
		 * element is the target and the second the listener function. It assumes the
		 * target implements the method with the same name as the watch name. In addition,
		 * when the method is called, `this` references the target.
		 */
		static listen(infs: Partial<ClientActivity>): void {
			for (const name in infs) {
				const wts = _watches[name],
					inf = infs[name] as zk.Widget | [zk.Widget, CallableFunction],
					o = _target(inf),
					xinf: WatchInfo = [o, [inf]];

				if (wts) {
					var bindLevel = o.bindLevel;
					if (bindLevel != null) {
						for (var j = wts.length; ;) {
							if (--j < 0) {
								wts.unshift(xinf);
								break;
							}
							if (wts[j][0] == o) {
								if (!_isListened(wts[j][1], inf)) //Feature ZK-1672: check if already listened
									wts[j][1].push(inf);
								break;
							}
							if (bindLevel >= wts[j][0].bindLevel) { //parent first
								wts.splice(j + 1, 0, xinf);
								break;
							}
						}
					} else
						for (var j = wts.length; ;) {
							if (--j < 0) {
								wts.push(xinf);
								break;
							}
							if (wts[j][0] == o) {
								wts[j][1].push(inf);
								break;
							}
						}
				} else {
					_watches[name] = [xinf];
				}
			}
		}
		/**
		 * Removes watch listener(s).
		 * @param infs - a map of watch listeners. Each key is the watch name, and each
		 * value is the target or a two-element array, where the first element is the
		 * target and the second the listener function.
		 */
		static unlisten(infs: Partial<ClientActivity>): void {
			for (var name in infs) {
				var wts = _watches[name];
				if (wts) {
					const inf = infs[name] as zk.Widget | [zk.Widget, CallableFunction],
						o = _target(inf);
					for (var j = wts.length; j--;)
						// ZK-3605 might failed to remove listener because we remove in reverse order
						// listeners listening on the same event might be shadowed and failed to remove
						// should continue searching if the event name is a match but failed to remove
						if (wts[j][0] == o && wts[j][1].$remove(inf)) {
							if (!wts[j][1].length)
								wts.splice(j, 1);
							break;
						}
				}
			}
		}
		/**
		 * Removes all listeners of the specified watch.
		 * @param name - the watch name, such as onShow
		 */
		static unlistenAll(name: keyof ClientActivity): void {
			delete _watches[name];
		}
		/**
		 * Fires a watch that invokes all listeners of the watch. For `onSize`, `onShow`,
		 * `onHide`, `beforeSize`, `afterSize` and `onFitSize`, only the widgets that are
		 * watchable ({@link zk.Widget.isWatchable_}) are called.
		 *
		 * For example, `zWatch.fire('onX', null, 'a', 123)` will cause
		 * `ml.onX(ctl, 'a', 123)` being called -- assuming `ml` is a listener of `onX`.
		 *
		 * Notice that the first argument (`ctl` in the above example) is a
		 * special controller ({@link ZWatchController}).
		 * The first two arguments of {@link fire} become part of the controller
		 * (as the `name` and `origin` fields).
		 * In addition, the controller can be used to control the invocation sequence.
		 * For example, the invocation sequence is, by default, evaluated in the
		 * order of first-listen-first-call (parent-first for the listeners with a bind
		 * level), and you can use the controller to force
		 * the listeners of a certain target to be called first as follows.
		 * ```ts
		 * onX: function (ctl) {
		 *   ctl.fire(specialTarget); //run the listeners of specialTarget first
		 *   ...
		 * }
		 * ```
		 * If you want the listeners of descendants to execute too, use fireDown instead as follows:
		 * ```ts
		 * onX: function (ctl) {
		 *   ctl.fireDown(specialTarget); //run specialTarget and descendants first
		 *   ...
		 * }
		 * ```
		 * @param name - the watch name, such as onFloatUp.
		 * @param org - the origin (optional).
		 * It could be anything and it will become the `origin` member of the special
		 * controller (the first argument of the listener)
		 * @param opts - options (see {@link FireOptions}):
		 * - `reverse`: whether to reverse the execution order.
		 *   If false or omitted, the parent is called first.
		 *   If true, the child is called first. Notice that there is a limitation: if
		 *   reversed, the listeners are collected first and called after all of them
		 *   are visited, so `ctl.fire` has no effect in the callback.
		 * - `timeout`: how many milliseconds to wait before calling the listeners. If
		 *   omitted or negative, the listeners are invoked immediately.
		 *
		 * Notice that `opts` is not removed from the arguments of the listener:
		 * the listener receives
		 * `(ctl, opts, ...vararg)`, so with no options, the first of `vararg` is what
		 * `opts` stands for in the example above.
		 * @param vararg - any number of arguments to pass to the listener. They will
		 * follow the controller and `opts` when the listener is called.
		 */
		static fire(name: string, org: zk.Object, opts?: Partial<FireOptions> | unknown, ...vararg: unknown[]): void {
			_fire(name, org, opts, arguments);
		}
		/**
		 * Fires a watch but invokes only the listeners that are the same as or a
		 * descendant of the specified origin.
		 * In other words, if the specified origin is not the ancestor of a watch
		 * listener, the listener won't be called.
		 *
		 * Notice that it assumes:
		 * 1. The watch listener's parent can be retrieved by a property called `parent`.
		 * 2. It has a data member called `bindLevel` indicating which level the object is
		 *    in the parent-child tree.
		 *
		 * {@link zk.Widget} is a typical example ({@link zk.Widget.parent}
		 * and {@link zk.Widget.bindLevel}).
		 * If the origin has no `bindLevel`, all listeners are called as
		 * {@link fire} does.
		 *
		 * For example, `zWatch.fireDown('onX', wgt, opts, 'a', 123)` will cause
		 * `ml.onX(ctl, opts, 'a', 123)` being called -- assuming `ml` is a listener of
		 * `onX` and `zUtl.isAncestor(wgt, ml)` is true.
		 *
		 * Notice that the first argument (`ctl` in the above example) is a special
		 * controller ({@link ZWatchController}) that a listener can use to do further
		 * control. For example, the origin of `fireDown` can be retrieved by accessing
		 * the member of the controller called `origin`.
		 * ```ts
		 * onSize: function (ctl) {
		 *  if (ctl.origin) //retrieve the origin
		 *  ...
		 * }
		 * ```
		 * Notice that the second argument (`opts` in the above example) is also a special
		 * argument used to pass optional control info to the zWatch engine.
		 *
		 * The invocation sequence is, by default, evaluated in the order of parent-first,
		 * and you can use the controller to change it. For example, the following will
		 * cause the listener of `specialTarget`, if any, to execute first.
		 * ```ts
		 * onX: function (ctl) {
		 *   ctl.fire(specialTarget); //run the listeners of specialTarget first
		 *   ...
		 * }
		 * ```
		 * If you want the listeners of descendants to execute too, use `fireDown` of the
		 * controller as follows:
		 * ```ts
		 * onX: function (ctl) {
		 *   ctl.fireDown(specialTarget); //run specialTarget and descendants first
		 *   ...
		 * }
		 * ```
		 * It is useful if a listener depends on some of its children's listeners to
		 * complete (notice that the parent's listener is, by default, called first). For
		 * example, when `onSize` of a widget is called, it might want some of its
		 * children's `onSize` to be called first (so it can have their updated size).
		 * @param name - the watch name, such as onShow.
		 * @param org - the reference object used to decide what listeners to invoke
		 * (required). Notice, unlike {@link fire}, it cannot be omitted. It will become
		 * the `origin` member of the controller (the first argument when the listener
		 * is called).
		 * @param opts - options (see {@link FireOptions}):
		 * - `reverse`: whether to reverse the execution order.
		 *   If false or omitted, the parent is called first.
		 *   If true, the child is called first. Notice that there is a limitation: if
		 *   reversed, the listeners are collected first and called after all of them
		 *   are visited, so `ctl.fireDown` has no effect in the callback.
		 * - `timeout`: how many milliseconds to wait before calling the listeners. If
		 *   omitted or negative, the listeners are invoked immediately.
		 * @param vararg - any number of arguments to pass to the listener. They will
		 * follow the controller and `opts` when the listener is called.
		 */
		static fireDown(name: string, org: zk.Object, opts?: Partial<FireOptions>, ...vararg: unknown[]): void {
			_fire(name, org, zk.copy(opts, {down: true}), arguments);
		}
		/**
		 * The listener of the `onBindLevelMove` watch that {@link zWatch} registers
		 * for itself:
		 * it marks the listeners to be re-sorted by their bind level before the next
		 * {@link fireDown}. It is not designed to be called directly.
		 */
		static onBindLevelMove(): void {
			_dirty = true;
		}
	}
}
zk.copy(window, evt_global);
zWatch.listen({onBindLevelMove: zWatch});
zk.Event = Event;