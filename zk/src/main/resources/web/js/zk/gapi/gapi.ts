/* gapi.ts

	Purpose:
		Google's AJAX APIs
		
	Description:
		http://code.google.com/apis/ajax/documentation/
		
		Used to access Google's service, e.g. Maps API, Search API, Feed API, etc..
		Since it requires a user to sign up and get a "googleAPIkey" to use it,
		you have to	get such key on the Google's web site first:
		
		http://code.google.com/apis/maps/signup.html
		
		Then you specify the key in the ZK's page using following mechanism:
		
		<script content="zk.googleAPIkey='your-key-here'/>
		
		And that is all!
		
	History:
		Fri Dec 04 13:24:19     2009, Created by henrichen

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * The maximum time, in milliseconds, to wait for the Google API to load before the
 * callback of {@link waitUntil} is called anyway. `waitUntil` reads it from
 * `zk.gapi.GOOGLE_API_LOADING_TIMEOUT`, so assign it on that namespace.
 * @defaultValue `10000` (ten seconds)
 */
export let GOOGLE_API_LOADING_TIMEOUT = 10000;
zk.gapi.GOOGLE_API_LOADING_TIMEOUT = GOOGLE_API_LOADING_TIMEOUT;
zk.gapi.loadAPIs = loadAPIs;

interface GAPIOptions {
	condition: CallableFunction;
	callback: CallableFunction;
	message: string;
	inittime?: number;
	timeout?: number;
	/** @internal */
	_mask?: zk.eff.Mask;
}

/**
 * Runs `callback` once the Google AJAX API (`window.google.load`) is available.
 * While waiting, a mask with `msg` covers `wgt`. If the API is already available,
 * `callback` is called immediately. It only waits; the jsapi script itself is not
 * loaded by this function.
 * @param wgt - the widget to mask while waiting
 * @param callback - the function to call when the API is available, or when
 * `GOOGLE_API_LOADING_TIMEOUT` has passed
 * @param msg - the message shown on the mask
 * @param timeout - not used; the timeout is {@link GOOGLE_API_LOADING_TIMEOUT}
 */
export function loadAPIs(wgt: zk.Widget, callback: () => void, msg: string, timeout: number): void {
	var opts = {
		condition(): boolean {
			// eslint-disable-next-line @typescript-eslint/no-unsafe-member-access
			return !!(window['google'] && window['google'].load);
		},
		callback(): void {
			callback();
			delete zk.gapi['LOADING'];
		},
		message: msg,
	};
	if (!opts.condition()) {
		zk.gapi.waitUntil(wgt, opts);
		if (!zk.gapi['LOADING']) { //avoid double loading Google Ajax APIs
			zk.gapi['LOADING'] = true;
			if (!opts.condition) {
				const url: string = 'https://www.google.com/jsapi?key=' + zk['googleAPIkey'];
				if (DOMPurify.isValidAttribute('a', 'href', url)) {
					zk.loadScript(url);
				}
			}
		}
	} else
		callback();
}
zk.gapi.waitUntil = waitUntil;
/**
 * Polls every 100 ms until `opts.condition()` is true or `opts.timeout` has passed,
 * then calls `opts.callback()` and removes the mask. A mask with `opts.message`
 * covers `wgt` meanwhile.
 * @param wgt - the widget to mask while waiting
 * @param opts - the condition and callback; `condition` and `callback` are
 * required, `message` is the mask text, `inittime` defaults to now and `timeout`
 * to {@link GOOGLE_API_LOADING_TIMEOUT}
 */
export function waitUntil(wgt: zk.Widget, opts: Partial<GAPIOptions>): void {
	opts.inittime = opts.inittime || new Date().getTime();
	opts.timeout = opts.timeout || zk.gapi.GOOGLE_API_LOADING_TIMEOUT;
	initMask(wgt, opts);
	_waitUntil(wgt, opts);
}
function _waitUntil(wgt, opts: Partial<GAPIOptions>): void {
	if (!opts.condition!()) {
		var timestamp0 = new Date().getTime();
		if ((timestamp0 - opts.inittime!) < opts.timeout!) {
			setTimeout(function () {_waitUntil(wgt, opts);}, 100);
			return;
		}
	}
	opts.callback!();
	clearMask(wgt, opts);
}
function initMask(wgt: zk.Widget, opts: Partial<GAPIOptions>): void {
	var opt = {};
	opt['anchor'] = wgt;
	if (opts.message) opt['message'] = opts.message;
	opts['_mask'] = new zk.eff.Mask(opt);
}
function clearMask(wgt, opts: {_mask?: {destroy()}}): void {
	if (opts._mask)
		opts._mask.destroy();
}
