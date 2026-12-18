/* Meter.java

	Purpose:
		
	Description:
		
	History:
		Tue Nov 14 10:19:42 2017, Created by jameschu

Copyright (C) 2017 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zhtml;

import org.zkoss.zhtml.impl.AbstractTag;
import org.zkoss.zk.ui.WrongValueException;

/**
 * The {@code <meter>} element: a scalar value within a known range, such as disk usage.
 *
 * @author jameschu
 */
public class Meter extends AbstractTag {
	/** Constructs a {@code <meter>} element. */
	public Meter() {
		super("meter");
	}

	/**
	 * Returns the {@code value} attribute, the current value.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.5.1
	 */
	public Integer getValue() {
		return (Integer) getDynamicProperty("value");
	}

	/**
	 * Sets the {@code value} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param value the value, or {@code null} to remove the attribute
	 * @see #getValue
	 * @since 8.5.1
	 */
	public void setValue(Integer value) throws WrongValueException {
		setDynamicProperty("value", value);
	}
	/**
	 * Returns the {@code min} attribute, the lower bound of the range.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.5.1
	 */
	public Integer getMin() {
		return (Integer) getDynamicProperty("min");
	}

	/**
	 * Sets the {@code min} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param min the value, or {@code null} to remove the attribute
	 * @see #getMin
	 * @since 8.5.1
	 */
	public void setMin(Integer min) throws WrongValueException {
		setDynamicProperty("min", min);
	}
	/**
	 * Returns the {@code max} attribute, the upper bound of the range.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.5.1
	 */
	public Integer getMax() {
		return (Integer) getDynamicProperty("max");
	}

	/**
	 * Sets the {@code max} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param max the value, or {@code null} to remove the attribute
	 * @see #getMax
	 * @since 8.5.1
	 */
	public void setMax(Integer max) throws WrongValueException {
		setDynamicProperty("max", max);
	}
	/**
	 * Returns the {@code low} attribute, the upper bound of the low range.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.5.1
	 */
	public Integer getLow() {
		return (Integer) getDynamicProperty("low");
	}

	/**
	 * Sets the {@code low} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param low the value, or {@code null} to remove the attribute
	 * @see #getLow
	 * @since 8.5.1
	 */
	public void setLow(Integer low) throws WrongValueException {
		setDynamicProperty("low", low);
	}
	/**
	 * Returns the {@code high} attribute, the lower bound of the high range.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.5.1
	 */
	public Integer getHigh() {
		return (Integer) getDynamicProperty("high");
	}

	/**
	 * Sets the {@code high} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param high the value, or {@code null} to remove the attribute
	 * @see #getHigh
	 * @since 8.5.1
	 */
	public void setHigh(Integer high) throws WrongValueException {
		setDynamicProperty("high", high);
	}
	/**
	 * Returns the {@code optimum} attribute, the optimal value.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.5.1
	 */
	public Integer getOptimum() {
		return (Integer) getDynamicProperty("optimum");
	}

	/**
	 * Sets the {@code optimum} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param optimum the value, or {@code null} to remove the attribute
	 * @see #getOptimum
	 * @since 8.5.1
	 */
	public void setOptimum(Integer optimum) throws WrongValueException {
		setDynamicProperty("optimum", optimum);
	}
	/**
	 * Returns the {@code volume} attribute. HTML defines no such attribute on {@code <meter>}, so
	 * browsers ignore it.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.5.1
	 */
	public Integer getVolume() {
		return (Integer) getDynamicProperty("volume");
	}

	/**
	 * Sets the {@code volume} attribute.
	 * <p>The attribute is rendered as is, but browsers ignore it.
	 * @param volume the value, or {@code null} to remove the attribute
	 * @see #getVolume
	 * @since 8.5.1
	 */
	public void setVolume(Integer volume) throws WrongValueException {
		setDynamicProperty("volume", volume);
	}

	/**
	 * Returns the {@code form} attribute. HTML does not associate a {@code <meter>} with a form,
	 * so browsers ignore it.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.5.1
	 */
	public String getForm() {
		return (String) getDynamicProperty("form");
	}

	/**
	 * Sets the {@code form} attribute.
	 * <p>The attribute is rendered as is, but browsers ignore it.
	 * @param form the value, or {@code null} to remove the attribute
	 * @see #getForm
	 * @since 8.5.1
	 */
	public void setForm(String form) throws WrongValueException {
		setDynamicProperty("form", form);
	}
}
