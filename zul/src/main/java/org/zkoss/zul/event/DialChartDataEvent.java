/** DialChartDataEvent.java.

	Purpose:
		
	Description:
		
	History:
		11:19:20 AM Jan 23, 2014, Created by jumperchen

Copyright (C) 2014 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zul.event;

import org.zkoss.zul.ChartModel;

/**
 * A dial chart data event that tells which property of a
 * {@link org.zkoss.zul.DialModel} (or of its scales and ranges) is changed;
 * see {@link #getPropertyKey}.
 * @author jumperchen
 * @since 7.0.1
 */
public class DialChartDataEvent extends ChartDataEvent {
	private String _prop;

	// DialModel
	/** The property key ({@link #getPropertyKey}) of the event for a scale of the
	 * {@link org.zkoss.zul.DialModel}, which is added, removed or has its geometry
	 * changed.
	 */
	public static String SCALE = "scale";
	/** The property key ({@link #getPropertyKey}) of the event for the frame background
	 * alpha of the {@link org.zkoss.zul.DialModel}.
	 */
	public static String FRAME_BG_ALPHA = "frameBgAlpha";
	/** The property key ({@link #getPropertyKey}) of the event for the frame background
	 * color of the {@link org.zkoss.zul.DialModel}.
	 */
	public static String FRAME_BG_COLOR = "frameBgColor";
	/** The property key ({@link #getPropertyKey}) of the event for the first frame
	 * background gradient color of the {@link org.zkoss.zul.DialModel}.
	 */
	public static String FRAME_BG_COLOR_1 = "frameBgColor1";
	/** The property key ({@link #getPropertyKey}) of the event for the second frame
	 * background gradient color of the {@link org.zkoss.zul.DialModel}.
	 */
	public static String FRAME_BG_COLOR_2 = "frameBgColor2";
	/** The property key ({@link #getPropertyKey}) of the event for the frame foreground
	 * color of the {@link org.zkoss.zul.DialModel}.
	 */
	public static String FRAME_FG_COLOR = "frameFgColor";
	/** The property key ({@link #getPropertyKey}) of the event for the frame background
	 * gradient direction of the {@link org.zkoss.zul.DialModel}.
	 */
	public static String GRADIENT_DIRECTION = "gradientDirection";
	/** The property key ({@link #getPropertyKey}) of the event for the cap radius of
	 * the {@link org.zkoss.zul.DialModel}.
	 */
	public static String CAP_RADIUS = "capRadius";

	// DialModelRange
	/** The property key ({@link #getPropertyKey}) of the event for the color of a
	 * {@link org.zkoss.zul.DialModelRange}.
	 */
	public static String RANGE_COLOR = "rangeColor";
	/** The property key ({@link #getPropertyKey}) of the event for the inner radius of
	 * a {@link org.zkoss.zul.DialModelRange}.
	 */
	public static String INNER_RADIUS = "innerRadius";
	/** The property key ({@link #getPropertyKey}) of the event for the outer radius of
	 * a {@link org.zkoss.zul.DialModelRange}.
	 */
	public static String OUTER_RADIUS = "outerRadius";
	/** The property key ({@link #getPropertyKey}) of the event for the lower bound of a
	 * {@link org.zkoss.zul.DialModelRange}.
	 */
	public static String LOWER_BOUND = "lowerBound";
	/** The property key ({@link #getPropertyKey}) of the event for the upper bound of a
	 * {@link org.zkoss.zul.DialModelRange}.
	 */
	public static String UPPER_BOUND = "upperBound";

	// DialModelScale
	/** The property key ({@link #getPropertyKey}) of the event for the value of a
	 * {@link org.zkoss.zul.DialModelScale}.
	 */
	public static String SCALE_VALUE = "scaleValue";
	/** The property key ({@link #getPropertyKey}) of the event for the text
	 * annotation of a {@link org.zkoss.zul.DialModelScale}.
	 */
	public static String SCALE_TEXT = "scaleText";
	/** The property key ({@link #getPropertyKey}) of the event for the text annotation
	 * font of a {@link org.zkoss.zul.DialModelScale}.
	 */
	public static String SCALE_FONT = "scaleFont";
	/** The property key ({@link #getPropertyKey}) of the event for the text radius of a
	 * {@link org.zkoss.zul.DialModelScale}.
	 */
	public static String TEXT_RADIUS = "textRadius";
	/** The property key ({@link #getPropertyKey}) of the event for the value font of a
	 * {@link org.zkoss.zul.DialModelScale}.
	 */
	public static String VALUE_FONT = "valueFont";
	/** The property key ({@link #getPropertyKey}) of the event for the value radius of
	 * a {@link org.zkoss.zul.DialModelScale}.
	 */
	public static String VALUE_RADIUS = "valueRadius";
	/** The property key ({@link #getPropertyKey}) of the event for the value angle of a
	 * {@link org.zkoss.zul.DialModelScale}.
	 */
	public static String VALUE_ANGLE = "valueAngle";
	/** The property key ({@link #getPropertyKey}) of the event for the tick font of a
	 * {@link org.zkoss.zul.DialModelScale}.
	 */
	public static String TICK_FONT = "tickFont";
	/** The property key ({@link #getPropertyKey}) of the event for the tick label
	 * offset of a {@link org.zkoss.zul.DialModelScale}.
	 */
	public static String TICK_LABEL_OFFSET = "tickLabelOffset";
	/** The property key ({@link #getPropertyKey}) of the event for the tick color of a
	 * {@link org.zkoss.zul.DialModelScale}.
	 */
	public static String TICK_COLOR = "tickColor";
	/** The property key ({@link #getPropertyKey}) of the event for the tick radius of a
	 * {@link org.zkoss.zul.DialModelScale}.
	 */
	public static String TICK_RADIUS = "tickRadius";
	/** The property key ({@link #getPropertyKey}) of the event for a
	 * {@link org.zkoss.zul.DialModelRange} added to or removed from a
	 * {@link org.zkoss.zul.DialModelScale}.
	 */
	public static String RANGE = "range";
	/** The property key ({@link #getPropertyKey}) of the event for the needle type of a
	 * {@link org.zkoss.zul.DialModelScale}.
	 */
	public static String NEEDLE_TYPE = "needleType";
	/** The property key ({@link #getPropertyKey}) of the event for the needle color of
	 * a {@link org.zkoss.zul.DialModelScale}.
	 */
	public static String NEEDLE_COLOR = "needleColor";
	/** The property key ({@link #getPropertyKey}) of the event for the needle radius of
	 * a {@link org.zkoss.zul.DialModelScale}.
	 */
	public static String NEEDLE_RADIUS = "needleRadius";

	/** Constructs a dial chart data event.
	 *
	 * @param model the chart model that fires this event (never null)
	 * @param type one of {@link #CHANGED}, {@link #ADDED} or {@link #REMOVED}
	 * @param prop the key of the property that is changed
	 * @param data the data of the change. It is, for example, the new value
	 * of the property, or the index of the removed scale or range
	 * @throws NullPointerException if model is null
	 */
	public DialChartDataEvent(ChartModel model, int type, String prop, Object data) {
		super(model, type, null, null, -1, -1, data);
		_prop = prop;
	}

	/**
	 * Returns the key of the property that is changed.
	 * @return one of the property keys defined in this class
	 */
	public String getPropertyKey() {
		return _prop;
	}
}
