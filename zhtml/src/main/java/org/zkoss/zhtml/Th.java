/* Th.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec 13 15:05:50     2005, Created by tomyeh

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
 * The {@code <th>} element: a header cell of a table row ({@link Tr}).
 *
 * @author tomyeh
 */
public class Th extends AbstractTag {
	/**
	 * Creates a {@code <th>} element.
	 */
	public Th() {
		super("th");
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
	/**
	 * Returns the {@code scope} attribute, the cells this header cell applies to: {@code "row"},
	 * {@code "col"}, {@code "rowgroup"} or {@code "colgroup"}.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getScope() {
		return (String) getDynamicProperty("scope");
	}

	/**
	 * Sets the {@code scope} attribute.
	 * @param scope the value, or {@code null} to remove the attribute
	 * @see #getScope
	 * @since 8.0.3
	 */
	public void setScope(String scope) throws WrongValueException {
		setDynamicProperty("scope", scope);
	}

	/**
	 * Returns the {@code abbr} attribute, a short form of the header cell content, used by
	 * assistive technologies.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 10.0.0
	 */
	public String getAbbr() {
		return (String) getDynamicProperty("abbr");
	}

	/**
	 * Sets the {@code abbr} attribute.
	 * @param abbr the value, or {@code null} to remove the attribute
	 * @see #getAbbr
	 * @since 10.0.0
	 */
	public void setAbbr(String abbr) throws WrongValueException {
		setDynamicProperty("abbr", abbr);
	}
}
