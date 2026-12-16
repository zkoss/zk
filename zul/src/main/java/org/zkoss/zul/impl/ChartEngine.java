/* ChartEngine.java

	Purpose:
		
	Description:
		
	History:
		Wed Aug 03 11:22:44     2006, Created by henrichen

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul.impl;

/**
 * Renders the image of a {@link org.zkoss.zul.Chart}.
 *
 * <p>A chart uses the engine given to {@link org.zkoss.zul.Chart#setEngine(ChartEngine)};
 * without one, it instantiates the class named by the library property
 * {@code org.zkoss.zul.chart.engine.class}. ZK PE and EE set this property; without
 * it, {@link org.zkoss.zul.Chart#getEngine} throws {@link org.zkoss.zk.ui.UiException}.
 *
 * @author henrichen
 * @see org.zkoss.zul.Chart
 * @see org.zkoss.zul.ChartModel
 * @see org.zkoss.zul.event.ChartAreaListener
 */
public interface ChartEngine {
	/**
	 * Draws the chart and returns it as an encoded image.
	 * @param data the data to draw; its type depends on the implementation, and
	 * {@link org.zkoss.zul.Chart} passes itself
	 * @return the encoded image
	 */
	public byte[] drawChart(Object data);
}
