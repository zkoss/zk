/* historystate.ts

	Purpose:

	Description:

	History:
		Wed Jul 26 12:25:26 CST 2017, Created by rudyhuang

Copyright (C) 2017 Potix Corporation. All Rights Reserved.

	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
*/
let popped = ('state' in window.history);
const initialURL = location.href;

/**
 * Support of the browser history state (`history.pushState`). When enabled, a
 * `popstate` event is sent to the server as an `onHistoryPopState` event of the
 * desktop, carrying the `state` and the current `url`.
 */
export let historystate = {
	/**
	 * Whether to listen to `popstate`. It is read once, when the page finishes
	 * mounting, so set it before that (the `hs` option of `zkopt` does).
	 * @defaultValue `true`
	 */
	enabled: true,
	/**
	 * The `popstate` listener. The first pop that merely reports the initial page
	 * load (in a browser that fires `popstate` on load) is ignored.
	 * @param event - the `popstate` event of the browser
	 */
	onPopState(event: PopStateEvent): void {
		const initialPop = !popped && location.href == initialURL;
		popped = true;
		if (initialPop) return;

		var data = {
			state: event.state as never,
			url: location.href
		};
		zAu.send(new zk.Event(zk.Desktop._dt, 'onHistoryPopState', data, {implicit: true}), 1);
		if (zk.bmk.checkBookmark)
			zk.bmk.checkBookmark();
	},
	/**
	 * Registers {@link onPopState} on `window` if {@link enabled} is `true`.
	 * It is called once by ZK after the page is mounted; applications need not
	 * call it.
	 */
	register(): void {
		if (zk.historystate.enabled)
			window.addEventListener('popstate', this.onPopState);
	}
};
zk.historystate = historystate;
zk._apac(function () {
	zk.historystate.register();
}); //see mount.js (after page AU cmds)