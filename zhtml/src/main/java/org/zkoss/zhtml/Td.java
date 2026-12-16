/* Td.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec 13 14:54:30     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zhtml;

import org.zkoss.zhtml.impl.AbstractTag;
import org.zkoss.zk.ui.WrongValueException;

/**
 * The {@code <td>} element: a data cell of a table row ({@link Tr}).
 *
 * @author tomyeh
 */
public class Td extends AbstractTag {
	/**
	 * Creates a {@code <td>} element.
	 */
	public Td() {
		super("td");
	}
	/**
	 * Returns the {@code colspan} attribute, the number of columns the cell spans.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public Integer getColspan() {
		return (Integer) getDynamicProperty("colspan");
	}

	/**
	 * Sets the {@code colspan} attribute.
	 * @param colspan the value, or {@code null} to remove the attribute
	 * @see #getColspan
	 * @since 8.0.3
	 */
	public void setColspan(Integer colspan) throws WrongValueException {
		setDynamicProperty("colspan", colspan);
	}
	/**
	 * Returns the {@code headers} attribute, the ids of the header cells that apply to this cell,
	 * separated by spaces.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getHeaders() {
		return (String) getDynamicProperty("headers");
	}

	/**
	 * Sets the {@code headers} attribute.
	 * @param headers the value, or {@code null} to remove the attribute
	 * @see #getHeaders
	 * @since 8.0.3
	 */
	public void setHeaders(String headers) throws WrongValueException {
		setDynamicProperty("headers", headers);
	}
	/**
	 * Returns the {@code rowspan} attribute, the number of rows the cell spans.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public Integer getRowspan() {
		return (Integer) getDynamicProperty("rowspan");
	}

	/**
	 * Sets the {@code rowspan} attribute.
	 * @param rowspan the value, or {@code null} to remove the attribute
	 * @see #getRowspan
	 * @since 8.0.3
	 */
	public void setRowspan(Integer rowspan) throws WrongValueException {
		setDynamicProperty("rowspan", rowspan);
	}
}
