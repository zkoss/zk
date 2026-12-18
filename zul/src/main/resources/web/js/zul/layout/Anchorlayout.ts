/* Anchorlayout.ts

	Purpose:

	Description:

	History:
		Mon Oct  3 11:14:17 TST 2011, Created by jumperchen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * An anchorlayout lays out a container which can resize
 * its children based on its width and height. Its children must be
 * {@link Anchorchildren}.
 *
 * The default {@link getZclass} is `z-anchorlayout`.
 *
 * @author peterkuo
 * @deprecated As of release 10.0.0, use {@link zul.box.Vlayout} and
 * {@link zul.box.Hlayout} instead.
 * @since 6.0.0
 */
@zk.WrapClass('zul.layout.Anchorlayout')
export class Anchorlayout extends zul.Widget {
}