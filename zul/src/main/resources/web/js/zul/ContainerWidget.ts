/* ContainerWidget.ts

	Purpose:

	Description:

	History:
		Thu Feb 13 12:31:44     2014, Created by NoahHuang

Copyright (C) 2014 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/** The container related widgets, such as window, groupbox, tabpanel, panelchildren.
 */

/**
 * The base class of the container widgets: {@link zul.wnd.Window},
 * {@link zul.wnd.Panelchildren}, {@link zul.wgt.Groupbox} and
 * {@link zul.tab.Tabpanel}.
 *
 * @remarks
 * It adds nothing to {@link zul.Widget} any more; it remains an empty extension for
 * compatibility.
 */
@zk.WrapClass('zul.ContainerWidget')
export class ContainerWidget extends zul.Widget {
	// eslint-disable-next-line @typescript-eslint/no-useless-constructor
	constructor(props?: Record<string, unknown> | typeof zkac) {
		super(props);
	}
}