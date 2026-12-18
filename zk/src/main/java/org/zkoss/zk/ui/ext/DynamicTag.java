/* DynamicTag.java

	Purpose:
		
	Description:
		
	History:
		Mon Oct  3 22:03:28     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.ext;

import org.zkoss.zk.ui.WrongValueException;

/**
 * Represents a component that is used to represent a broad range of tags.
 *
 * <p>For example, {@code org.zkoss.zhtml.Raw} is used to generate any HTML tags
 * that doesn't have the ZK counterpart. Reason: there are too many
 * HTML extended tags available and developers might choose to use them.
 *
 * <p>How to use:
 * <ol>
 * <li>First, extends a class from {@link org.zkoss.zk.ui.AbstractComponent}
 * and implements this interface</li>
 * <li>Declares the class as a component in lang.xml and names it with
 * &lt;component-name&gt; inside a &lt;dynamic-tag&gt; element.
 * Then, any tag that ZK doesn't understand will use the class, and ZK calls
 * {@link #setTag} with the tag name.</li>
 * </ol>
 *
 * @author tomyeh
 */
public interface DynamicTag extends DynamicPropertied {
	/** Sets the tag name.
	 * @param tagname the tag name
	 * @throws WrongValueException if the tag name is not acceptable
	 */
	public void setTag(String tagname) throws WrongValueException;

	/** Returns whether the specified tag is allowed.
	 * @param tagname the tag name
	 * @return true if the tag name is allowed
	 */
	public boolean hasTag(String tagname);
}
