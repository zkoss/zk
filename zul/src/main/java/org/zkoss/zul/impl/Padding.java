/* Padding.java
{{IS_NOTE
	Purpose:
		
	Description:
		
	History:
		Nov 20, 2009 5:26:16 PM, Created by henrichen
}}IS_NOTE

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul.impl;

/**
 * Controls the top padding height of a component that renders its items on
 * demand: the blank space, in pixels, standing for the items above those rendered.
 * The {@code ExtraCtrl} of {@link org.zkoss.zul.Grid} and
 * {@link org.zkoss.zul.Listbox} implements it. It is used only by component developers.
 * @author henrichen
 */
public interface Padding {
	/**
	 * Sets the padding height.
	 * @param height the padding height in pixels, or -1 to have the client recompute it
	 * @see #getHeight()
	 */
	public void setHeight(int height);

	/**
	 * Returns the padding height.
	 * @return the padding height in pixels
	 */
	public int getHeight();
}
