/* XYModel.java

	Purpose:
		
	Description:
		
	History:
		Thu Aug 14 10:27:21     2006, Created by henrichen

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.util.Collection;

/**
 * A XY chart data model.
 *
 * @author henrichen
 * @see Chart
 * @see SimpleXYModel
 */
public interface XYModel extends ChartModel {

	/**
	 * Returns the series of the specified index.
	 * @param index the index of the series (0 based)
	 * @return the series
	 */
	public Comparable<?> getSeries(int index);

	/**
	 * Returns all series as a collection.
	 * @return the series
	 */
	public Collection<Comparable<?>> getSeries();

	/**
	 * Get data count of a specified series.
	 * @param series the specified series.
	 * @return the number of (x,y) data of the series, or 0 if there is no such series
	 */
	public int getDataCount(Comparable<?> series);

	/**
	 * Get X value of a specified series and data index.
	 * @param series the series.
	 * @param index the data index.
	 * @return the X value, or null if there is no such series (what
	 * {@link SimpleXYModel} returns)
	 * @throws IndexOutOfBoundsException if the index is out of range (what
	 * {@link SimpleXYModel} throws)
	 */
	public Number getX(Comparable<?> series, int index);

	/**
	 * Get Y value of a specified series and data index.
	 * @param series the series.
	 * @param index the data index.
	 * @return the Y value, or null if there is no such series (what
	 * {@link SimpleXYModel} returns)
	 * @throws IndexOutOfBoundsException if the index is out of range (what
	 * {@link SimpleXYModel} throws)
	 */
	public Number getY(Comparable<?> series, int index);

	/**
	 * Replace the value of the new (x,y) into a series at specified index.
	 * @param series the series
	 * @param x the x value
	 * @param y the y value
	 * @param index the data index
	 * @since 5.0.0
	 */
	public void setValue(Comparable<?> series, Number x, Number y, int index);

	/**
	 * Append an (x,y) into a series.
	 * @param series the series.
	 * @param x the x value.
	 * @param y the y value.
	 */
	public void addValue(Comparable<?> series, Number x, Number y);

	/**
	 * Add an (x,y) into a series at specified index.
	 * @param series the series.
	 * @param x the x value.
	 * @param y the y value.
	 * @param index the data index.
	 * @since 5.0.0
	 */
	public void addValue(Comparable<?> series, Number x, Number y, int index);

	/**
	 * Set model to autosort on x value for each series.
	 * @param auto whether to autosort on x value
	 * @see #isAutoSort
	 */
	public void setAutoSort(boolean auto);

	/**
	 * check whether to autosort on x value for each series; default is true.
	 * @return whether to autosort on x value
	 */
	public boolean isAutoSort();

	/**
	 * Remove data of a specified series.
	 * @param series the series
	 */
	public void removeSeries(Comparable<?> series);

	/**
	 * Remove (x,y) value of a specified series and data index.
	 * @param series the series.
	 * @param index the data index.
	 */
	public void removeValue(Comparable<?> series, int index);

	/**
	 * clear this model.
	 */
	public void clear();
}
