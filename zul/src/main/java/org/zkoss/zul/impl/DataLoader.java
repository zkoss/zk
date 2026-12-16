/* DataLoader.java
{{IS_NOTE
	Purpose:
		
	Description:
		
	History:
		Oct 28, 2009 5:05:54 PM, Created by henrichen
}}IS_NOTE

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul.impl;

import org.zkoss.zk.ui.Component;
import org.zkoss.zul.event.GroupsDataEvent;
import org.zkoss.zul.event.ListDataEvent;

/**
 * Loads the data of a {@link org.zkoss.zul.Grid} or {@link org.zkoss.zul.Listbox}
 * from its model into components, and keeps those components in sync with the model.
 *
 * <p>The owner creates its loader itself: {@link ListboxDataLoader} and
 * {@link GridDataLoader} by default, or, when render on demand is enabled, the
 * class named by the library property {@code org.zkoss.zul.listbox.DataLoader.class}
 * or {@code org.zkoss.zul.grid.DataLoader.class}. It is used only by component developers.
 *
 * @author henrichen
 * @since 5.0.0
 */
public interface DataLoader {
	/**
	 * Called by the owner component to initialize this loader.
	 * @param owner the owner component of this loader
	 * @param offset the offset of the first item to load
	 * @param limit the number of items to load initially
	 */
	public void init(Component owner, int offset, int limit);

	/**
	 * Called by the owner component to reset this loader, before the owner
	 * discards it.
	 */
	public void reset();

	/**
	 * Returns the owner component of this loader.
	 * @return the owner given to {@link #init}
	 */
	public Component getOwner();

	/**
	 * Returns the offset of the first <b>visible</b> item in the data chunk loaded now.
	 * @return the offset of the first visible item
	 */
	public int getOffset();

	/**
	 * Returns how many <b>visible</b> items of the data chunk loaded now are shown on the screen.
	 * @return the number of visible items to show
	 */
	public int getLimit();

	/**
	 * Updates the owner component after the model fires a {@link ListDataEvent}.
	 * @param event the change of the model
	 */
	public void doListDataChange(ListDataEvent event);

	/**
	 * Updates the owner component after the model fires a {@link GroupsDataEvent}.
	 * @param event the change of the model
	 * @since 8.0.4
	 */
	public void doGroupsDataChange(GroupsDataEvent event);

	/**
	 * Returns the total size of the data.
	 * @return the total size of the data.
	 */
	public int getTotalSize();

	/** Synchronizes the owner component with its model within the given range.
	 *
	 * @param offset the index of the first item to synchronize; a negative value lets the
	 * implementation choose where to start, such as 0 or the first item of the active page
	 * @param limit the number of items to synchronize; -1 means the current range
	 */
	public void syncModel(int offset, int limit);

	/** Sends extra control information, such as the offset and the total size, to the client;
	 * a loader with nothing extra to send does nothing.
	 */
	public void updateModelInfo();

	/** Returns the renderer used to render each item: the renderer set on
	 * the owner or, without one, a default renderer that applies the owner's
	 * {@code model} template, or shows each item as a string when there is no template.
	 * @return a {@code RowRenderer} for a grid, a {@code ListitemRenderer} for a listbox
	 */
	public Object getRealRenderer();

	/**
	 * Sets whether to load all items of the model rather than only the visible ones.
	 * The owner calls it with its own setting, such as
	 * {@link org.zkoss.zul.Listbox#renderAll()}; a loader that loads all items anyway ignores it.
	 * @param b true to load all items
	 */
	public void setLoadAll(boolean b);
}
