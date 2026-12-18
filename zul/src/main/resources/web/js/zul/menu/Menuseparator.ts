/* Menuseparator.ts

	Purpose:

	Description:

	History:
		Thu Jan 15 09:02:35     2009, Created by jumperchen

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * Used to create a separator between menu items.
 *
 * The corresponding Java class is `org.zkoss.zul.Menuseparator`.
 * The default ZCSS class is `z-menuseparator`.
 */
@zk.WrapClass('zul.menu.Menuseparator')
export class Menuseparator extends zul.Widget {
	/**
	 * Returns whether the parent is a {@link Menupopup}.
	 * @returns `true` if the parent is a menupopup.
	 */
	isPopup(): boolean {
		return !!this.parent && this.parent instanceof zul.menu.Menupopup;
	}

	/**
	 * Returns the {@link Menubar} that contains this menuseparator.
	 * @returns the menubar; `undefined` if not available.
	 */
	getMenubar(): zul.menu.Menubar | undefined {
		for (var p = this.parent; p; p = p.parent)
			if (p instanceof zul.menu.Menubar)
				return p;
		return undefined;
	}

	/**
	 * Closes the open menupopups by the `onFloatUp` watch if any is open; then calls the
	 * super method.
	 * @param evt - the widget event
	 */
	override doMouseOver_(evt: zk.Event): void {
		if (zul.menu._nOpen)
			zWatch.fire('onFloatUp', this);
		super.doMouseOver_(evt);
	}
}
