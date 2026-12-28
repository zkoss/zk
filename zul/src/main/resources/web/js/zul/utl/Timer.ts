/* Timer.ts

	Purpose:

	Description:

	History:
		Thu Dec 11 17:37:20     2008, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * Fires one or more timer after a specified delay.
 *
 * {@link Timer} is a special component that is invisible. It fires the `onTimer`
 * event each time it expires; it is sent to the server if listened.
 *
 * Notice that the timer won't fire any event until it is attached to a page.
 *
 * The corresponding Java class is `org.zkoss.zul.Timer`.
 */
@zk.WrapClass('zul.utl.Timer')
export class Timer extends zk.Widget {
	/** @internal */
	_running = true;
	/** @internal */
	_delay = 0;
	/** @internal */
	_repeats = false;
	/** @internal */
	_iid?: number;
	/** @internal */
	_tid?: number;

	/**
	 * Returns whether the timer shall send Event repeatedly.
	 * @returns `true` if the event is sent each time the delay expires; `false` if it
	 * is sent once and the timer then stops.
	 * @defaultValue `false`
	 * @see {@link setRepeats}
	 */
	isRepeats(): boolean {
		return this._repeats;
	}

	/**
	 * Sets whether the timer shall send Event repeatedly. The timer is restarted (stopped
	 * if not running) when the widget is attached and the value is changed.
	 * @param repeats - whether to send the event repeatedly
	 * @param opts - `force` to restart even if the value is unchanged.
	 * @see {@link isRepeats}
	 */
	setRepeats(repeats: boolean, opts?: Record<string, boolean>): this {
		const o = this._repeats;
		this._repeats = repeats;

		if (o !== repeats || opts?.force) {
			if (this.desktop) this._sync();
		}

		return this;
	}

	/**
	 * Returns the delay, the number of milliseconds between
	 * successive action events.
	 * @returns the delay in milliseconds
	 * @defaultValue `0` (immediately)
	 * @see {@link setDelay}
	 */
	getDelay(): number {
		return this._delay;
	}

	/**
	 * Sets the delay, the number of milliseconds between
	 * successive action events. The timer is restarted (stopped if not running) when the
	 * widget is attached and the value is changed.
	 * @param delay - the delay in milliseconds
	 * @param opts - `force` to restart even if the value is unchanged.
	 * @see {@link getDelay}
	 */
	setDelay(delay: number, opts?: Record<string, boolean>): this {
		const o = this._delay;
		this._delay = delay;

		if (o !== delay || opts?.force) {
			if (this.desktop) this._sync();
		}

		return this;
	}

	/**
	 * Returns whether this timer is running.
	 *
	 * A timer that is not repeating becomes not running when it fires.
	 * @returns `true` if the timer is running.
	 * @defaultValue `true`
	 * @see {@link setRunning}
	 * @see {@link play}
	 * @see {@link stop}
	 */
	isRunning(): boolean {
		return this._running;
	}

	/**
	 * Starts or stops the timer. The timer is restarted (stopped if not running) when the
	 * widget is attached and the value is changed.
	 * @param running - `true` to start, `false` to stop
	 * @param opts - `force` to restart even if the value is unchanged.
	 * @see {@link isRunning}
	 */
	setRunning(running: boolean, opts?: Record<string, boolean>): this {
		const o = this._running;
		this._running = running;

		if (o !== running || opts?.force) {
			if (this.desktop) this._sync();
		}

		return this;
	}

	/**
	 * Starts the timer; it is the same as `setRunning(true)`.
	 * @see {@link setRunning}
	 */
	play(): void {
		this.setRunning(true);
	}

	/**
	 * Stops the timer; it is the same as `setRunning(false)`.
	 * @see {@link setRunning}
	 */
	stop(): void {
		this.setRunning(false);
	}

	/** @internal */
	_sync(): void {
		this._stop();
		this._play();
	}

	/** @internal */
	_play(): void {
		if (this._running) {
			var fn = this.proxy(this._tmfn);
			if (this._repeats) {
				this._iid = setInterval(fn, this._delay);
				zAu.onError(this.proxy(this._onErr));
			} else
				this._tid = setTimeout(fn, this._delay);
		}
	}

	/** @internal */
	_stop(): void {
		var id = this._iid;
		if (id) {
			delete this._iid;
			clearInterval(id);
		}
		id = this._tid;
		if (id) {
			delete this._tid;
			clearTimeout(id);
		}
		zAu.unError(this.proxy(this._onErr));
	}

	/** @internal */
	_onErr(req: unknown, errCode: number | string): boolean {
		if (errCode == 410 || errCode == 404 || errCode == 405)
			this._stop();
		return false;
	}

	/** @internal */
	_tmfn(): void {
		if (!this._repeats) this._running = false;
		this.fire('onTimer', undefined, {
			ignorable: true,
			rtags: { onTimer: 1 } // Bug ZK-2720 only timer-keep-alive should reset the timeout
		});
	}
	
	/**
	 * Renders nothing, since a timer is invisible.
	 * @param out - the array to push the HTML into; nothing is pushed
	 * @param skipper - not used
	 */
	override redraw(out: string[], skipper?: zk.Skipper): void {
		// empty
	}

	/**
	 * Binds the widget, which is never visible, and starts the timer if it is running.
	 * @see {@link zk.Widget.bind_}
	 */
	override bind_(desktop?: zk.Desktop, skipper?: zk.Skipper, after?: CallableFunction[]): void {
		super.bind_(desktop, skipper, after);
		this._visible = false; //Bug ZK-1516: no DOM element widget should always return false.
		if (this._running) this._play();
	}

	/**
	 * Unbinds the widget; it also stops the timer.
	 * @see {@link zk.Widget.unbind_}
	 */
	override unbind_(skipper?: zk.Skipper, after?: CallableFunction[], keepRod?: boolean): void {
		this._stop();
		super.unbind_(skipper, after, keepRod);
	}
}