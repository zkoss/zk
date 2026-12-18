/* serverpush.ts

	Purpose:
		
	Description:
		
	History:
		Tue Feb 10 18:53:42     2009, Created by tomyeh

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

*/
/**
 * The client side of the polling-based server push (`cpsp`). It sends a dummy,
 * ignorable request to the server periodically so that the server can deliver
 * the pending server-push updates in the response.
 */
export class SPush extends zk.Object {
	/** The desktop that this server push serves. Set by {@link SPush.start}. */
	declare desktop?: zk.Desktop;
	/** The minimum delay, in milliseconds, between two polls. */
	declare min?: number;
	/** The maximum delay, in milliseconds, between two polls. */
	declare max?: number;
	/**
	 * The multiplier applied to the duration of the last request to compute the
	 * next delay.
	 */
	declare factor?: number;
	/** The id of the polling timer, or `undefined` if the push is stopped. */
	declare intv?: number;
	/**
	 * Starts polling. If no request has completed yet (`zAu.doneTime` is unset), the
	 * first poll sends a dummy request immediately. A timer wakes up every `max(min / 4, 500)` milliseconds and
	 * sends a dummy request only if the delay computed from the duration of the
	 * last request (`duration * factor`, clamped to `[min, max]`) has elapsed
	 * since the last response and no request is being processed.
	 * @param dt - the desktop to poll for
	 * @param min - the minimum delay in milliseconds; `1000` if not positive
	 * @param max - the maximum delay in milliseconds; `15000` if not positive
	 * @param factor - the duration multiplier; `5` if not positive
	 */
	start(dt: zk.Desktop, min: number, max: number, factor: number): void {
		this.desktop = dt;
		this.min = min > 0 ? min : 1000;
		this.max = max > 0 ? max : 15000;
		this.factor = factor > 0 ? factor : 5;

		var freq = this.min / 4;
		if (freq < 500) freq = 500;

		this.intv = setInterval(this.proxy(this._do), freq);
	}
	/** Stops polling. It has no effect if the push is not started. */
	stop(): void {
		clearInterval(this.intv);
		this.intv = undefined;
	}
	/** @internal */
	_do(): void {
		if (!zAu.processing()) {
			var doNow = !zAu.doneTime;
			if (!doNow) {
				var doneTime = zAu.doneTime || 0,
					delay = (doneTime - (zAu.sentTime || 0)) * this.factor!,
					max = this.max,
					min = this.min;
				if (delay > max!) delay = max!;
				else if (isNaN(delay) || delay < min!) delay = min!;
				doNow = jq.now() > doneTime + delay;
			}

			if (doNow)
				zAu.send(new zk.Event(this.desktop, 'dummy', undefined, {ignorable: true, rtags: {isDummy: true}}));
		}
	}
}
zk.cpsp.SPush = SPush;

zk.cpsp.start = start;
/**
 * Starts the polling-based server push of a desktop, replacing the one that is
 * already running for it.
 * @param dtid - the desktop ID
 * @param min - the minimum delay in milliseconds; see {@link SPush.start}
 * @param max - the maximum delay in milliseconds; see {@link SPush.start}
 * @param factor - the duration multiplier; see {@link SPush.start}
 */
export function start(dtid: string, min: number, max: number, factor: number): void {
	var dt = zk.Desktop.$(dtid);
	if (dt._cpsp instanceof zk.cpsp.SPush) dt._cpsp.stop();
	(dt._cpsp = new zk.cpsp.SPush()).start(dt, min, max, factor);
}
zk.cpsp.stop = stop;
/**
 * Stops the polling-based server push of a desktop. It does nothing if none is
 * running for the desktop.
 * @param dtid - the desktop ID
 */
export function stop(dtid: string): void {
	var dt = zk.Desktop.$(dtid);
	if (dt && dt._cpsp instanceof zk.cpsp.SPush) {
		dt._cpsp.stop();
		dt._cpsp = undefined;
	}
}
