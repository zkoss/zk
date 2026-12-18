/* Vlayout.ts

	Purpose:

	Description:

	History:
		Fri Aug  6 12:37:19 TST 2010, Created by jumperchen

Copyright (C) 2010 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * A layout that stacks its children vertically, one below another, with
 * {@link getSpacing} between adjacent children. Each child is wrapped in its own
 * `div`.
 *
 * The default {@link getZclass} is `z-vlayout`.
 * @since 5.0.4
 */
@zk.WrapClass('zul.box.Vlayout')
export class Vlayout extends zul.box.Layout {
    override isVertical_(): boolean {
		return true;
	}

    override getFlexDirection_(): string {
		return 'column';
	}
}