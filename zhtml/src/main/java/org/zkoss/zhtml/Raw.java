/* Raw.java

	Purpose:
		
	Description:
		
	History:
		Tue Oct  4 09:15:59     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zhtml;

import org.zkoss.zhtml.impl.AbstractTag;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zk.ui.ext.DynamicTag;

/**
 * A ZHTML component for an HTML element that has no dedicated class in this package. In a page
 * of the {@code xhtml} language, ZK creates a {@link Raw} for each element whose tag name is not
 * defined, and gives it the tag name by {@link #setTag}.
 *
 * @author tomyeh
 */
public class Raw extends AbstractTag implements DynamicTag {
	/**
	 * Creates a component for the given HTML element.
	 * @param tagname the tag name
	 * @throws IllegalArgumentException if {@code tagname} is null or empty
	 */
	public Raw(String tagname) {
		super(tagname);
	}

	/**
	 * Creates a component without a tag name. Call {@link #setTag} before it is rendered.
	 */
	public Raw() {
	}

	/**
	 * Returns whether the given tag name is allowed: any name except {@code null},
	 * {@code "zscript"} and {@code "attribute"}.
	 */
	public boolean hasTag(String tagname) {
		return tagname != null && !"zscript".equals(tagname) && !"attribute".equals(tagname);
	}

	/**
	 * Sets the tag name of the HTML element.
	 * @param tagname the tag name
	 * @throws WrongValueException if {@code tagname} is null or empty
	 */
	public void setTag(String tagname) throws WrongValueException {
		if (tagname == null || tagname.length() == 0)
			throw new WrongValueException("A tag name is required");
		_tagnm = tagname;
	}
}
