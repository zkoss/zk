/* Map.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec 13 15:22:31     2005, Created by tomyeh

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
 * The {@code <map>} element: an image map, that is, a set of {@link Area} elements that an image
 * refers to by its {@code usemap} attribute.
 *
 * @author tomyeh
 */
public class Map extends AbstractTag {
	/** Constructs a {@code <map>} element. */
	public Map() {
		super("map");
	}
	/**
	 * Returns the {@code name} attribute, the name of the image map, which {@code usemap}
	 * attributes refer to.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getName() {
		return (String) getDynamicProperty("name");
	}

	/**
	 * Sets the {@code name} attribute.
	 * @param name the value, or {@code null} to remove the attribute
	 * @see #getName
	 * @since 8.0.3
	 */
	public void setName(String name) throws WrongValueException {
		setDynamicProperty("name", name);
	}
}
