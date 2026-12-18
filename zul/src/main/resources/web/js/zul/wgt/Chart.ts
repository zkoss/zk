/* Chart.ts

	Purpose:

	Description:

	History:
		Thu Mar 26 16:11:12     2009, Created by tomyeh

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
/**
 * The generic chart component.
 *
 * The server renders the chart as an image (and its hot areas as
 * {@link zul.wgt.Area}), so this widget adds nothing to {@link zul.wgt.Imagemap}.
 */
@zk.WrapClass('zul.wgt.Chart')
export class Chart extends zul.wgt.Imagemap {}