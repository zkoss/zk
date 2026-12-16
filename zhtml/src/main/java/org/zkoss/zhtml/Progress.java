/* Progress.java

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
 * The {@code <progress>} element: the completion progress of a task.
 *
 * @author jameschu
 */
public class Progress extends AbstractTag {
	/** Constructs a {@code <progress>} element. */
	public Progress() {
		super("progress");
	}

	/**
	 * Returns the {@code max} attribute, how much work the task requires in total.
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
	 * Returns the {@code value} attribute, how much of the task has been completed.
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
}
