/* LoadStatus.java
{{IS_NOTE
	Purpose:
		
	Description:
		
	History:
		Nov 11, 2009 10:53:01 AM, Created by henrichen
}}IS_NOTE

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul.impl;

/**
 * Tracks whether an item that is loaded on demand has been rendered.
 * The {@code ExtraCtrl} of a {@link org.zkoss.zul.Listitem} or
 * {@link org.zkoss.zul.Row} implements it, so that {@link ListboxDataLoader}
 * and {@link GridDataLoader} can reach that state from another package.
 * @author henrichen
 * @since 5.0
 */
public interface LoadStatus {
	/**
	 * Sets whether the item is loaded.
	 * @param loaded true to mark the item as loaded
	 * @see #isLoaded()
	 */
	public void setLoaded(boolean loaded);

	/**
	 * Returns whether the item is loaded.
	 * @return true if the item is loaded
	 */
	public boolean isLoaded();

	/**
	 * Sets the index of the item, so the client knows the position of an item
	 * that is not loaded yet.
	 * @param index the index of the item in its list
	 */
	public void setIndex(int index);
}
