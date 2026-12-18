/* ChartDataEvent.java

	Purpose:
		
	Description:
		
	History:
		Wed Aug 03 11:59:03     2006, Created by henrichen

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul.event;

import org.zkoss.zul.ChartModel;

/**
 * Defines an event that encapsulates changes to a chart's data model. It is
 * sent to the {@link ChartDataListener}s of the {@link ChartModel}.
 *
 * @author henrichen
 */
public class ChartDataEvent {
	/** Identifies one or more changes in the chart's contents. */
	public static final int CHANGED = 0;
	/** Identifies the addition of one or more items to the chart's data. */
	public static final int ADDED = 1;
	/** Identifies the removal of one or more items from the chart's data. */
	public static final int REMOVED = 2;

	private final ChartModel _model;
	private final int _type;
	private final Comparable _series;
	private final Comparable _category;
	private final Object _data;
	private int _sIndex = -1;
	private int _cIndex = -1;

	/** Constructs a chart data event.
	 *
	 * @param model the chart model that fires this event (never null)
	 * @param type one of {@link #CHANGED}, {@link #ADDED} or {@link #REMOVED}
	 * @param series the series of the change, or null if not applicable
	 * @param category the category of the change, or null if not applicable
	 * @param seriesIndex the index of the series, or -1 if not applicable
	 * @param categoryIndex the index of the category, or -1 if not applicable
	 * @param data the data of the change, which depends on the model
	 * @throws NullPointerException if model is null
	 */
	public ChartDataEvent(ChartModel model, int type, Comparable series, Comparable category, int seriesIndex,
			int categoryIndex, Object data) {
		if (model == null)
			throw new NullPointerException();
		_model = model;
		_type = type;
		_series = series;
		_data = data;
		_sIndex = seriesIndex;
		_cIndex = categoryIndex;
		_category = category;
	}

	/**
	 * Returns the series index, if any.
	 * @return the series index, or -1 if not applicable
	 * @since 7.0.1
	 */
	public int getSeriesIndex() {
		return _sIndex;
	}

	/**
	 * Returns the category index, if any.
	 * @return the category index, or -1 if not applicable
	 * @since 7.0.1
	 */
	public int getCategoryIndex() {
		return _cIndex;
	}

	/** Returns the category of the chart data model.
	 * @return the category, or null if not applicable
	 * @since 7.0.1
	 */
	public Comparable getCategory() {
		return _category;
	}

	/** Returns the chart model that fires this event.
	 * @return the chart model (never null)
	 */
	public ChartModel getModel() {
		return _model;
	}

	/** Returns the event type: {@link #CHANGED}, {@link #ADDED} or {@link #REMOVED}.
	 * @return the event type
	 */
	public int getType() {
		return _type;
	}

	/** Returns the series of the chart data model.
	 * @return the series, or null if not applicable
	 */
	public Comparable getSeries() {
		return _series;
	}

	/** Returns the data of the change. What it holds depends on the model that
	 * fires this event, for example the changed value.
	 * @return the data, or null if the model supplies none
	 */
	public Object getData() {
		return _data;
	}
}
