/* SimpleXYModel.java

	Purpose:
		
	Description:
		
	History:
		Thu Aug 14 11:30:51     2006, Created by henrichen

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.zkoss.zul.event.ChartDataEvent;

/**
 * A XY data model implementation of {@link XYModel}.
 * A XY model is an N series of (X, Y) data objects .
 * A {@link org.zkoss.zul.event.ChartDataEvent} is fired when a value is added,
 * changed or removed, a series is removed, or the model is cleared.
 * {@link #isAutoSort} is true by default.
 *
 * @author henrichen
 * @see XYModel
 * @see Chart
 */
public class SimpleXYModel extends AbstractChartModel implements XYModel {
	private static final long serialVersionUID = 20091008182904L;
	/** The data of each series, keyed by series. */
	protected Map<Comparable<?>, List<XYPair>> _seriesMap = new HashMap<Comparable<?>, List<XYPair>>(8); //(series, XYPair)
	/** The series, in the order they were first added. */
	protected List<Comparable<?>> _seriesList = new ArrayList<Comparable<?>>();
	private boolean _autoSort = true;

	public Comparable<?> getSeries(int index) {
		return _seriesList.get(index);
	}

	public Collection<Comparable<?>> getSeries() {
		return _seriesList;
	}

	public int getDataCount(Comparable<?> series) {
		final List<XYPair> xyPairs = _seriesMap.get(series);
		return xyPairs != null ? xyPairs.size() : 0;
	}

	public Number getX(Comparable<?> series, int index) {
		final List<XYPair> xyPairs = _seriesMap.get(series);

		if (xyPairs != null) {
			return xyPairs.get(index).getX();
		}
		return null;
	}

	public Number getY(Comparable<?> series, int index) {
		final List<XYPair> xyPairs = _seriesMap.get(series);

		if (xyPairs != null) {
			return xyPairs.get(index).getY();
		}
		return null;
	}

	public void setValue(Comparable<?> series, Number x, Number y, int index) {
		removeValue0(series, index);
		int cIndex = addValue0(series, x, y, index);
		fireEvent(ChartDataEvent.CHANGED, series, (Comparable<?>) x, _seriesList.indexOf(series), cIndex, y);
	}

	public void addValue(Comparable<?> series, Number x, Number y) {
		addValue(series, x, y, -1);
	}

	public void addValue(Comparable<?> series, Number x, Number y, int index) {
		int cIndex = addValue0(series, x, y, index);
		fireEvent(ChartDataEvent.ADDED, series, (Comparable<?>) x, _seriesList.indexOf(series), cIndex, y);
	}

	private int addValue0(Comparable<?> series, Number x, Number y, int index) {
		List<XYPair> xyPairs = _seriesMap.get(series);
		if (xyPairs == null) {
			xyPairs = new ArrayList<XYPair>(15);
			_seriesMap.put(series, xyPairs);
			_seriesList.add(series);
		}
		int i = index;
		if (index >= 0)
			xyPairs.add(index, new XYPair(x, y));
		else {
			i = xyPairs.size();
			xyPairs.add(new XYPair(x, y));
		}
		return i;
	}

	public void setAutoSort(boolean auto) {
		_autoSort = auto;
	}

	public boolean isAutoSort() {
		return _autoSort;
	}

	public void removeSeries(Comparable<?> series) {
		_seriesMap.remove(series);

		final int sIndex = _seriesList.indexOf(series);
		_seriesList.remove(series);
		//bug 2555730: Unnecessary String cast on 'series' in SimpleCategoryModel
		fireEvent(ChartDataEvent.REMOVED, series, null, sIndex, -1, null);
	}

	public void removeValue(Comparable<?> series, int index) {
		XYPair pair = removeValue0(series, index);
		fireEvent(ChartDataEvent.REMOVED, series, (Comparable<?>) (pair != null ? pair.getX() : null),
				_seriesList.indexOf(series), index, pair != null ? pair.getY() : null);
	}

	private XYPair removeValue0(Comparable<?> series, int index) {
		List<XYPair> xyPairs = _seriesMap.get(series);
		if (xyPairs == null) {
			return null;
		}
		return xyPairs.remove(index);
	}

	public void clear() {
		_seriesMap.clear();
		_seriesList.clear();
		fireEvent(ChartDataEvent.REMOVED, null, null, -1, -1, null);
	}

	/** An (x,y) data of a series. */
	protected static class XYPair implements java.io.Serializable {
		private static final long serialVersionUID = 20091008182941L;
		private Number _x;
		private Number _y;

		/** Constructs an (x,y) data.
		 * @param x the x value
		 * @param y the y value
		 */
		protected XYPair(Number x, Number y) {
			_x = x;
			_y = y;
		}

		/** Returns the x value.
		 * @return the x value
		 */
		public Number getX() {
			return _x;
		}

		/** Returns the y value.
		 * @return the y value
		 */
		public Number getY() {
			return _y;
		}

		/** Returns the values as an array.
		 * @return the values in the order x, y
		 */
		public Number[] toNumbers() {
			return new Number[] { _x, _y };
		}
	}

	public Object clone() {
		SimpleXYModel clone = (SimpleXYModel) super.clone();
		if (_seriesMap != null)
			clone._seriesMap = new HashMap<Comparable<?>, List<XYPair>>(_seriesMap);
		if (_seriesList != null)
			clone._seriesList = new ArrayList<Comparable<?>>(_seriesList);
		return clone;
	}
}
