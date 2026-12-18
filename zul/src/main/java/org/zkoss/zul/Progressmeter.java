/* Progressmeter.java

	Purpose:
		
	Description:
		
	History:
		Mon Aug 14 16:38:24     2006, Created by tomyeh

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.io.IOException;

import org.zkoss.zk.ui.UiException;
import org.zkoss.zul.impl.XulElement;

/**
 * A progress meter is a bar that indicates how much of a task has been completed.
 * The component has no child. Its default width is 100px.
 *
 * <p>Default {@link #getZclass}: z-progressmeter. (since 3.5.0)
 *
 * @author tomyeh
 */
public class Progressmeter extends XulElement {
	private int _val;
	private boolean _resetWidth = true; //B80-ZK-2895
	private boolean _indeterminate = false; //F86-ZK-3629

	/** Constructs a progress meter with the value 0 and the width of 100px.
	 */
	public Progressmeter() {
		super.setWidth("100px");
	}

	/** Constructs a progress meter with the given value.
	 * @param value the current value, between 0 and 100 inclusive.
	 * @throws UiException if value is out of the range.
	 * @see #setValue
	 */
	public Progressmeter(int value) {
		this();
		setValue(value);
	}

	/** Overrides the method in HtmlBasedComponent, to avoid misuse hflex and width at the same time.
	 * <p>Once it is called, {@link #setHflex} no longer clears the width.
	 * @since 8.0.1
	 */
	@Override
	public void setWidth(String width) { //B80-ZK-2895
		_resetWidth = false;
		super.setWidth(width);
	}

	/** Overrides the method in HtmlBasedComponent, to avoid misuse hflex and width at the same time.
	 * <p>Unless {@link #setWidth} has been called, it first resets the default
	 * width of 100px to empty.
	 * @since 8.0.1
	 */
	@Override
	public void setHflex(String flex) { //B80-ZK-2895
		if (_resetWidth)
			super.setWidth("");
		super.setHflex(flex);
	}

	/** Sets the current value of the progress meter.
	 * <p>Range: 0~100.
	 * <p>If the value changes, the client is updated.
	 * @param value the value in percent, between 0 and 100 inclusive.
	 * @throws UiException if value is out of the range.
	 * @see #getValue
	 */
	public void setValue(int value) {
		if (value < 0 || value > 100)
			throw new UiException("Illegal value: " + value + ". Range: 0 ~ 100");
		if (_val != value) {
			_val = value;
			smartUpdate("value", _val);
		}
	}

	/** Returns the current value of the progress meter.
	 * <p>Default: 0.
	 * @return the value in percent, between 0 and 100.
	 */
	public int getValue() {
		return _val;
	}

	/** Sets the indeterminate state of the progress meter.
	 * <p>If the value changes, the client is updated.
	 * @param indeterminate whether it is in the indeterminate state.
	 * @see #isIndeterminate
	 * @since 8.6.1
	 */
	public void setIndeterminate(boolean indeterminate) {
		if (_indeterminate != indeterminate) {
			_indeterminate = indeterminate;
			smartUpdate("indeterminate", _indeterminate);
		}
	}
	
	/** Returns the indeterminate state of the progress meter.
	 * <p>Default: false.
	 * @return true if it is in the indeterminate state.
	 * @since 8.6.1
	 */
	public boolean isIndeterminate() {
		return _indeterminate;
	}

	public String getZclass() {
		return _zclass == null ? "z-progressmeter" : _zclass;
	}

	protected boolean isChildable() {
		return false;
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws IOException {
		super.renderProperties(renderer);
		render(renderer, "value", "" + _val);
		render(renderer, "indeterminate", _indeterminate);
	}
}
