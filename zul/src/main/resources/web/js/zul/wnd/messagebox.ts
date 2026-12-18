/* messagebox.ts

		Purpose:
				
		Description:
				
		History:
				Wed Dec 14 13:02:53 CST 2011, Created by tomyeh

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
/**
 * The client side of the message box dialog of `Messagebox.show` (the
 * `messagebox.zul` page), which calls {@link onBind} from the `onBind` event
 * of the message label.
 */
export let Messagebox = {
	/**
	 * Sizes and positions the message box window when its message label is bound:
	 * it applies the width, centers the window, and moves it up to no lower than
	 * 100px below the visible top of the page.
	 * @param label - the label of the message, inside the window
	 * @param minWidth - the width to apply in pixels; `0` or an empty string keeps the
	 * size the browser gave to the window
	 */
	onBind(label: zk.Widget, minWidth: number): void {
		var win = label.$o()!,
			outer = win.$n()!,
			msgbox = label.$n_().parentElement!,
			outerOrigWd = outer.offsetWidth;

		if (minWidth) {
			outer.style.width = jq.px0(Math.min(zk.parseInt(minWidth), jq.innerWidth() - 20));
			msgbox.style.width = jq.px0(zk.parseInt(minWidth) - (outerOrigWd - msgbox.offsetWidth));
		}
		zk(outer).center();
		var top = zk.parseInt(outer.style.top), y = jq.innerY();
		if (y) {
			var y1 = top - y;
			if (y1 > 100) outer.style.top = jq.px0(top - (y1 - 100));
		} else if (top > 100)
			outer.style.top = '100px';
		win.onSize();
	}
};
zul.wnd.Messagebox = Messagebox;