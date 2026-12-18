/* ChartAreaListener.java

	Purpose:
		
	Description:
		
	History:
		Tue Aug 1 14:04:21     2006, Created by henrichen

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul.event;

import org.zkoss.zul.Area;

/**
 * A callback to customize each area (hot spot) of a {@link org.zkoss.zul.Chart},
 * for example to set up a drilldown. It is registered with
 * {@link org.zkoss.zul.Chart#setAreaListener(ChartAreaListener)}.
 *
 * @author henrichen
 * @see org.zkoss.zul.Chart
 */
public interface ChartAreaListener {
	/** Called when the chart is being cut into areas. When this method is called, the 
	 * area has been initiated with its default value already. Each time the 
	 * chart is repainted, the area is new created.
	 *
	 * @param area the area that cutting a chart.
	 * Note: when this method is called, the area has been initiated with
	 * its default value already.
	 * @param data engine-specific data the area is derived from, passed on by the
	 * {@link org.zkoss.zul.impl.ChartEngine}. The JFreeChart engine passes the
	 * chart entity of the area.
	 * @throws Exception any exception the implementation raises. The JFreeChart
	 * engine wraps it with a {@link org.zkoss.zk.ui.UiException}.
	 */
	public void onRender(Area area, Object data) throws Exception;
}
