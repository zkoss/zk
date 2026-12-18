/* DialModel.java

	Purpose:
		
	Description:
		
	History:
		Jun 24, 2009 3:21:41 PM, Created by henrichen

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/

package org.zkoss.zul;

import java.util.ArrayList;
import java.util.List;

import org.zkoss.lang.Objects;
import org.zkoss.util.ArraysX;
import org.zkoss.zul.event.ChartDataEvent;
import org.zkoss.zul.event.ChartDataListener;
import org.zkoss.zul.event.DialChartDataEvent;

/**
 * A data model to be used with dial chart.
 * A dial model holds a list of {@link DialModelScale}s (one needle each) and the
 * settings of the dial frame. A change fires a
 * {@link org.zkoss.zul.event.DialChartDataEvent} to the registered listeners,
 * except {@link DialModelRange#setRange}, which fires one only when the color differs.
 * @author henrichen
 *
 */
public class DialModel extends AbstractChartModel {
	private static final long serialVersionUID = 20091008183229L;

	private List<DialModelScale> _series = new ArrayList<DialModelScale>(4);

	//DialFrame background
	private String _bgColor = "#FFFFFF";
	private int[] _bgRGB = new int[] { 0xFF, 0xFF, 0xFF }; //background red, green, blue (0 ~ 255, 0 ~ 255, 0 ~ 255)
	private int _bgAlpha = 255; //background alpha transparency (0 ~ 255, default to 255)
	private String _bgColor1 = "#FFFFFF";
	private int[] _bgRGB1 = new int[] { 0xFF, 0xFF, 0xFF }; //background red, green, blue (0 ~ 255, 0 ~ 255, 0 ~ 255) for gradient background starting color
	private String _bgColor2 = "#AAAADC";
	private int[] _bgRGB2 = new int[] { 0xAA, 0xAA, 0xDC }; //background red, green, blue (0 ~ 255, 0 ~ 255, 0 ~ 255) for gradient background ending color

	//DialFrame foreground
	private String _fgColor;
	private int[] _fgRGB = new int[] { 0x80, 0x80, 0x80 }; //background red, green, blue (0 ~ 255, 0 ~ 255, 0 ~ 255)

	//DialBackground gradient direction
	private String _gdirection = "vertical";

	//DialCap radius
	private double _capRadius = 0.07;

	/**
	 * Returns the number of {@link DialModelScale}s.
	 * @return the number of scales
	 */
	public int size() {
		return _series.size();
	}

	/**
	 * new an instance of scale in this DialModel.
	 * @return an instance of scale in this DialModel.
	 */
	public DialModelScale newScale() {
		final DialModelScale entry = new DialModelScale(this);
		_series.add(entry);
		fireEvent(ChartDataEvent.ADDED, DialChartDataEvent.SCALE, entry);
		return entry;
	}

	/**
	 * new an instance of scale in this DialModel.
	 * @param lowerBound lower bound of this scale.
	 * @param upperBound upper bound of this scale.
	 * @param startAngle starting angle in degree associated to the sclae's lower bound(0 degree point to east, counter-clockwise is positive). 
	 * @param extent angles in degree extended from the starting angle (counter clockwise is positive).
	 * @param majorTickInterval the interval between major tick (in lower bound and upper bound).
	 * @param minorTickCount the number of minor ticks between major tick.
	 * @return the new scale, already added to this model
	 */
	public DialModelScale newScale(double lowerBound, double upperBound, double startAngle, double extent,
			double majorTickInterval, int minorTickCount) {
		final DialModelScale entry = new DialModelScale(this);
		_series.add(entry);
		entry.setScale(lowerBound, upperBound, startAngle, extent, majorTickInterval, minorTickCount);
		fireEvent(ChartDataEvent.ADDED, DialChartDataEvent.SCALE, entry);
		return entry;
	}

	/**
	 * Return the index of the specified model entry.
	 * @param entry the DialModelScale
	 * @return the index of the specified model entry, or -1 if it is not in this model.
	 */
	public int indexOf(DialModelScale entry) {
		return _series.indexOf(entry);
	}

	/**
	 * Returns the {@link DialModelScale} of the specified index.
	 * @param index the index of the entry.
	 * @return the DialModelScale.
	 * @throws IndexOutOfBoundsException if the index is out of range
	 */
	public DialModelScale getScale(int index) {
		return _series.get(index);
	}

	/**
	 * Remove the specified DialModelScale from this DialModel.
	 * @param scale the scale to remove
	 */
	public void removeScale(DialModelScale scale) {
		int index = _series.indexOf(scale);
		_series.remove(scale);
		fireEvent(ChartDataEvent.REMOVED, DialChartDataEvent.SCALE, index);
	}

	/**
	 * Get value of the scale per the specified index.
	 * @param index the scale index.
	 * @return the value of the scale
	 * @throws IndexOutOfBoundsException if the index is out of range
	 */
	public double getValue(int index) {
		return getScale(index).getValue();
	}

	/**
	 * add or update the value of a specified scale index.
	 * @param index the index of the Scale
	 * @param value the value
	 * @throws IndexOutOfBoundsException if the index is out of range
	 * @see #getValue
	 */
	public void setValue(int index, double value) {
		getScale(index).setValue(value);
	}

	/**
	 * clear the model.
	 */
	public void clear() {
		if (!_series.isEmpty()) {
			_series.clear();
			fireEvent(ChartDataEvent.REMOVED, DialChartDataEvent.SCALE, -1); // -1 means all
		}
	}

	/**
	 * Set the background alpha of the dial frame (transparency, 0 ~ 255).
	 * @param alpha the transparency of background color (0 ~ 255, default to 255 opaque).
	 * A value out of this range is treated as 255.
	 * @see #getFrameBgAlpha
	 */
	public void setFrameBgAlpha(int alpha) {
		if (alpha == _bgAlpha) {
			return;
		}
		if (alpha > 255 || alpha < 0) {
			alpha = 255;
		}
		_bgAlpha = alpha;
		fireEvent(ChartDataEvent.CHANGED, DialChartDataEvent.FRAME_BG_ALPHA, alpha);
	}

	/**
	 * Get the background alpha of the dial frame (transparency, 0 ~ 255, opacue).
	 * @return the alpha; default to 255
	 */
	public int getFrameBgAlpha() {
		return _bgAlpha;
	}

	/**
	 * Set the background color of the dial frame.
	 * @param color in #RRGGBB format (hexadecimal); null means default.
	 * @throws org.zkoss.zk.ui.UiException if the color is not of the form #RRGGBB
	 * (a value with non-hexadecimal digits throws NumberFormatException)
	 * @see #getFrameBgColor
	 */
	public void setFrameBgColor(String color) {
		if (Objects.equals(color, _bgColor)) {
			return;
		}
		_bgColor = color;
		if (_bgColor == null) {
			_bgRGB = null;
		} else {
			_bgRGB = new int[3];
			Chart.decode(_bgColor, _bgRGB);
		}
		fireEvent(ChartDataEvent.CHANGED, DialChartDataEvent.FRAME_BG_COLOR, color);
	}

	/**
	 * Get the background color of the dial frame (in string as #RRGGBB).
	 * null means default.
	 * @return the color; default to "#FFFFFF"
	 */
	public String getFrameBgColor() {
		return _bgColor;
	}

	/**
	 * Get the background color of the dial frame in int array (0: red, 1: green, 2:blue).
	 * null means default.
	 * @return the color components, or null if the color is null
	 */
	public int[] getFrameBgRGB() {
		return _bgRGB;
	}

	/**
	 * Set the foreground color of the dial frame.
	 * @param color in #RRGGBB format (hexadecimal); null means default.
	 * @throws org.zkoss.zk.ui.UiException if the color is not of the form #RRGGBB
	 * (a value with non-hexadecimal digits throws NumberFormatException)
	 * @see #getFrameFgColor
	 */
	public void setFrameFgColor(String color) {
		if (Objects.equals(color, _fgColor)) {
			return;
		}
		_fgColor = color;
		if (_fgColor == null) {
			_fgRGB = null;
		} else {
			_fgRGB = new int[3];
			Chart.decode(_fgColor, _fgRGB);
		}
		fireEvent(ChartDataEvent.CHANGED, DialChartDataEvent.FRAME_FG_COLOR, color);
	}

	/**
	 * Get the foreground color of the dial frame (in string as #RRGGBB).
	 * null means default.
	 * @return the color; null until it is set
	 */
	public String getFrameFgColor() {
		return _fgColor;
	}

	/**
	 * Get the foreground color of the dial frame in int array (0: red, 1: green, 2:blue).
	 * null means default.
	 * @return the color components; {128, 128, 128} until the color is set, and null
	 * once it was set to a color and then to null
	 */
	public int[] getFrameFgRGB() {
		return _fgRGB;
	}

	/**
	 * Set the 1st background color of the dial frame (for gradient starting color).
	 * @param color in #RRGGBB format (hexadecimal); the gradient is drawn only if
	 * the 2nd color is not null, and a null 1st color then fails when drawing
	 * @throws org.zkoss.zk.ui.UiException if the color is not of the form #RRGGBB
	 * (a value with non-hexadecimal digits throws NumberFormatException)
	 * @see #getFrameBgColor1
	 */
	public void setFrameBgColor1(String color) {
		if (Objects.equals(color, _bgColor1)) {
			return;
		}
		_bgColor1 = color;
		if (_bgColor1 == null) {
			_bgRGB1 = null;
		} else {
			_bgRGB1 = new int[3];
			Chart.decode(_bgColor1, _bgRGB1);
		}
		fireEvent(ChartDataEvent.CHANGED, DialChartDataEvent.FRAME_BG_COLOR_1, color);
	}

	/**
	 * Get the 1st background color of the dial frame (in string as #RRGGBB) for gradient starting color.
	 * @return the color; default to "#FFFFFF"
	 */
	public String getFrameBgColor1() {
		return _bgColor1;
	}

	/**
	 * Get the 1st background color of the dial frame in int array (0: red, 1: green, 2:blue) for gradient starting color.
	 * @return the color components, or null if the color is null
	 */
	public int[] getFrameBgRGB1() {
		return _bgRGB1;
	}

	/**
	 * Set the 2nd background color of the dial frame (for gradient ending color).
	 * @param color in #RRGGBB format (hexadecimal); null means no gradient background
	 * @throws org.zkoss.zk.ui.UiException if the color is not of the form #RRGGBB
	 * (a value with non-hexadecimal digits throws NumberFormatException)
	 * @see #getFrameBgColor2
	 */
	public void setFrameBgColor2(String color) {
		if (Objects.equals(color, _bgColor2)) {
			return;
		}
		_bgColor2 = color;
		if (_bgColor2 == null) {
			_bgRGB2 = null;
		} else {
			_bgRGB2 = new int[3];
			Chart.decode(_bgColor2, _bgRGB2);
		}
		fireEvent(ChartDataEvent.CHANGED, DialChartDataEvent.FRAME_BG_COLOR_2, color);
	}

	/**
	 * Get the 2nd background color of the dial frame (in string as #RRGGBB) for gradient ending color.
	 * null means no gradient background.
	 * @return the color; default to "#AAAADC"
	 */
	public String getFrameBgColor2() {
		return _bgColor2;
	}

	/**
	 * Get the 2nd background color of the dial frame in int array (0: red, 1: green, 2:blue) for gradient ending color.
	 * null means no gradient background.
	 * @return the color components, or null if the color is null
	 */
	public int[] getFrameBgRGB2() {
		return _bgRGB2;
	}

	/**
	 * Set the Frame background gradient color direction (from bgColor1 to bgColor2); 
	 * center_horizontal, center_vertical, horizontal, vertical. 
	 * @param direction the direction; default to "vertical"
	 * @see #getGradientDirection
	 */
	public void setGradientDirection(String direction) {
		_gdirection = direction;
		fireEvent(ChartDataEvent.CHANGED, DialChartDataEvent.GRADIENT_DIRECTION, direction); //ZK-1693
	}

	/**
	 * Returns the Frame background gradient color direction (from bgColor1 to bgColor2); 
	 * center_horizontal, center_vertical, horizontal, vertical. 
	 * @return the direction; default to "vertical"
	 */
	public String getGradientDirection() {
		return _gdirection;
	}

	/**
	 * Sets the radius percentage(0 ~ 1) of the meter's cap; default to 0.07.
	 * @param radius the radius percentage(0 ~ 1) of the meter's cap.
	 * @see #getCapRadius
	 */
	public void setCapRadius(double radius) {
		_capRadius = radius;
		fireEvent(ChartDataEvent.CHANGED, DialChartDataEvent.CAP_RADIUS, radius);
	}

	/**
	 * Return the radius percentage(0 ~ 1) of the meter's cap; default to 0.07.
	 * @return the radius percentage(0 ~ 1) of the meter's cap.
	 */
	public double getCapRadius() {
		return _capRadius;
	}

	/**
	 * Fire the chart data event with the given property key.
	 * @param type the event type, one of {@link ChartDataEvent#CHANGED},
	 * {@link ChartDataEvent#ADDED} and {@link ChartDataEvent#REMOVED}
	 * @param propertyKey the key of the changed property, see {@link DialChartDataEvent}
	 * @param data the new value of the property, or the affected scale or index
	 * @since 7.0.1
	 */
	protected void fireEvent(int type, String propertyKey, Object data) {
		final ChartDataEvent evt = new DialChartDataEvent(this, type, propertyKey, data);
		for (ChartDataListener l : _listeners)
			l.onChange(evt);
	}

	public Object clone() {
		DialModel clone = (DialModel) super.clone();
		if (_bgRGB != null)
			clone._bgRGB = (int[]) ArraysX.duplicate(_bgRGB);
		if (_bgRGB1 != null)
			clone._bgRGB1 = (int[]) ArraysX.duplicate(_bgRGB1);
		if (_bgRGB2 != null)
			clone._bgRGB2 = (int[]) ArraysX.duplicate(_bgRGB2);
		if (_fgRGB != null)
			clone._fgRGB = (int[]) ArraysX.duplicate(_fgRGB);
		return clone;
	}
}
