/* zswipe.ts

	Purpose:
		Support swipe event for tablet
	Description:

	History:
		Tue, July 3, 2012  12:24:28 PM, Created by vincentjian

Copyright (C) 2012 Potix Corporation. All Rights Reserved.
*/
let hastouch = 'ontouchstart' in window,
	startEvt = hastouch ? 'touchstart' : 'mousedown',
	moveEvt = hastouch ? 'touchmove' : 'mousemove',
	endEvt = hastouch ? 'touchend' : 'mouseup',
	start: {coords: zk.Offset; time: number} | undefined,
	stop: {coords: zk.Offset; time: number} | undefined;

function _doEvt(wevt: zk.Event): void {
	var wgt = wevt.target;
	if (wgt && !wgt.$weave) {
		var en = wevt.name;
		if (!wevt.stopped)
			(wgt['do' + en.substring(2) + '_'] as CallableFunction)(wevt);
//	no need to stop the event for domtouch.js
//			if (wevt.domStopped)
//				wevt.domEvent.stop();
	}
}
/** The options of {@link Swipe}. */
export interface SwipeOptions {
	/**
	 * The displacement (pixel) beyond which the page scrolling is prevented.
	 * @defaultValue `5`
	 */
	scrollThreshold: number;
	/**
	 * The longest time (millisecond) from the start to the end of a swipe. A
	 * slower gesture is not a swipe, and the event carries no direction.
	 * @defaultValue `500`
	 */
	duration: number;
	/**
	 * The displacement (pixel) used to tell a horizontal swipe from a vertical one:
	 * the swipe is horizontal if it moves farther than this on the X axis, or else
	 * vertical if it does on the Y axis. It is not a minimum: a shorter swipe has a
	 * direction, too.
	 * @defaultValue `30`
	 */
	minDisplacement: number;
	/**
	 * Used only for a swipe that moves no farther than {@link minDisplacement} on both
	 * axes: it is vertical if its Y displacement exceeds its X displacement by more than
	 * `maxDisplacement - minDisplacement` (in pixels), or else horizontal. It has no effect
	 * if it is at least twice `minDisplacement`, as with the defaults.
	 * @defaultValue `75`
	 */
	maxDisplacement: number;
}
/** The options ({@link zk.Event.opts}) of an `onSwipe` event. */
export interface SwipeEventOptions extends zk.EventOptions {
	/** Where and when the gesture started. */
	start: {coords: zk.Offset; time: number};
	/** Where and when the gesture ended. */
	stop: {coords: zk.Offset; time: number};
	/** The direction of the swipe; `undefined` if it took {@link SwipeOptions.duration} or longer. */
	dir: 'left' | 'right' | 'up' | 'down';
}
/**
 * A swipe object used to make a DOM element swipe-able.
 * @remarks
 * When a swipe ends, an `onSwipe` event is sent to the widget, i.e., the widget's
 * `doSwipe_` is called. Its data holds `dispT` (the time in milliseconds) and, only if
 * that is shorter than {@link SwipeOptions.duration}, `dispX` and `dispY` (the absolute
 * displacement in pixels) and `dir`; otherwise these three are `undefined`. It is loaded
 * only when touch is enabled ({@link zk.touchEnabled}).
 */
export class Swipe extends zk.Object {
	/** The object that receives `onSwipe`; `undefined` after {@link destroy}. */
	declare widget?: zk.Widget;
	/** The swipe-able DOM element; `undefined` after {@link destroy}. */
	declare node?: HTMLElement;
	/** The options in effect, defaults filled in; `undefined` after {@link destroy}. */
	declare opts?: SwipeOptions;
	/**
	 * The Constructor.
	 * @param widget - the object for swipe.
	 * It can be anything, but it is usually a widget ({@link zk.Widget}).
	 * @param node - the DOM element that is made to be swipe-able.
	 * If omitted and widget is a widget, {@link zk.Widget.$n} is assumed.
	 * @param opts - the options; an omitted one takes its default. See
	 * {@link SwipeOptions}.
	 * @throws a string if no DOM element can be found for `node` or `widget`
	 */
	constructor(widget: zk.Widget, node?: HTMLElement, opts?: Partial<SwipeOptions>) {
		super();
		this.widget = widget;
		// eslint-disable-next-line @typescript-eslint/dot-notation
		this.node = node ? jq(node, zk)[0] as HTMLElement | undefined : widget['node'] as HTMLElement | undefined || (widget.$n ? widget.$n() : undefined);
		if (!this.node)
			throw 'Handle required for ' + widget.uuid + ' on ' + widget.widgetName;

		this.opts = zk.$default(opts, {
			scrollThreshold: 5,
			duration: 500,
			minDisplacement: 30,
			maxDisplacement: 75
		});

		jq(this.node).on(startEvt, this.proxy(this._swipeStart));
	}

	/**
	 * Destroys this swipe-able object.
	 * This method must be called to clean up, if you don't want to associate the swipe-able feature to a DOM element.
	 * @param node - the DOM element to stop listening on. It should be the one
	 * given to the constructor (or the widget's own node).
	 */
	destroy(node: HTMLElement): void {
		jq(node).off(startEvt, this.proxy(this._swipeStart));
		this.widget = this.node = this.opts = undefined;
	}

	/** @internal */
	_swipeStart(devt: JQuery.TriggeredEvent): void {
		var evt = devt.originalEvent as TouchEvent,
			data = evt.touches ? evt.touches[0] : (evt as unknown as MouseEvent);

		start = {
			time: evt.timeStamp || Date.now(),
			coords: [data.pageX, data.pageY]
		};
		jq(this.node)
			.on(moveEvt, this.proxy(this._swipeMove) as unknown as false)
			.one(endEvt, this.proxy(this._swipeEnd) as unknown as false);
	}

	/** @internal */
	_swipeMove(devt: JQuery.TriggeredEvent): void {
		if (!start) return;
		var evt = devt.originalEvent as TouchEvent,
			data = evt.touches ? evt.touches[0] : (evt as unknown as MouseEvent);
		evt.stopPropagation();

		// eslint-disable-next-line no-global-assign
		stop = {
			time: evt.timeStamp || Date.now(),
			coords: [data.pageX, data.pageY]
		};

		var dispX = Math.abs(start.coords[0] - stop.coords[0]),
			dispY = Math.abs(start.coords[1] - stop.coords[1]),
			scrollThreshold = this.opts!.scrollThreshold;
		if (dispX > scrollThreshold || dispY > scrollThreshold)
			evt.preventDefault();
	}

	/** @internal */
	_swipeEnd(devt: JQuery.TriggeredEvent): void {
		jq(this.node).off(moveEvt, this.proxy(this._swipeMove));
		if (start && stop && this.opts) {
			var dispX: number | undefined, dispY: number | undefined,
				dispT = stop.time - start.time, dir: 'left' | 'right' | 'up' | 'down' | undefined;

			if (dispT < this.opts.duration) {
				var deltaX = start.coords[0] - stop.coords[0],
					deltaY = start.coords[1] - stop.coords[1],
					min = this.opts.minDisplacement,
					max = this.opts.maxDisplacement;

				dispX = Math.abs(deltaX);
				dispY = Math.abs(deltaY);

				if (dispX > min) {
					dir = deltaX > 0 ? 'left' : 'right';
				} else if (dispY > min && dispX < max) {
					dir = deltaY > 0 ? 'up' : 'down';
				} else if (dispY - max > dispX - min) {
					dir = deltaY > 0 ? 'up' : 'down';
				} else {
					dir = deltaX > 0 ? 'left' : 'right';
				}
			}

			var wgt = this.widget;
			if (wgt)
				_doEvt(new zk.Event(wgt, 'onSwipe',
					{dispX: dispX, dispY: dispY, dispT: dispT, dir: dir},
					{start: start, stop: stop, dir: dir}, devt));
		}
		// eslint-disable-next-line no-global-assign
		start = stop = undefined;
	}
}
zk.Swipe = Swipe;