/* ListitemRendererExt.java

	Purpose:
		
	Description:
		
	History:
		Mon Feb  5 10:10:12     2007, Created by tomyeh

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

/**
 * An optional interface a {@link ListitemRenderer} implements to control how
 * a {@link Listbox} with a model creates its items before they are rendered.
 *
 * <p>When the listbox creates the items for its model, it creates each item
 * unloaded: it calls {@link #newListitem}, adds the placeholder cell returned
 * by {@link #newListcell} and attaches the item. Later, when the item is
 * about to be shown, it calls {@link ListitemRenderer#render}, which fills it
 * with the data. {@link #getControls} decides whether the placeholder cell is
 * removed before that call.
 *
 * <p>Assigning a renderer that implements this interface to a listbox that
 * has a model makes the listbox remove all its items and create them again.
 *
 * @author tomyeh
 * @see ListitemRenderer
 */
public interface ListitemRendererExt {
	/** Creates the {@link Listitem} for a model element. The listbox marks it
	 * unloaded, adds the placeholder cell from {@link #newListcell} and
	 * attaches it; it is passed to {@link ListitemRenderer#render} later.
	 * When the model is a {@link GroupsModel}, this method is called for the
	 * elements that are not a group head or foot; see
	 * {@link ListgroupRendererExt} for those.
	 *
	 * <p>Call {@link Listitem#applyProperties} on the item you create, so it
	 * gets the properties defined in its component definition.
	 * Do not call {@link Listitem#setParent}: the listbox attaches the item.
	 *
	 * <p>If null is returned, the listbox creates the item as follows.
	 * <pre>{@code
	 * final Listitem item = new Listitem();
	 * item.applyProperties();
	 * return item;
	 * }</pre>
	 *
	 * @param listbox the listbox the item is created for
	 * @return the list item, or null to let the listbox create it
	 */
	public Listitem newListitem(Listbox listbox);

	/** Creates the placeholder {@link Listcell} of an <b>unloaded</b> list
	 * item, that is, an item that {@link ListitemRenderer#render} has not
	 * filled with data yet. It is called for every item the listbox creates
	 * for its model, group heads and feet included.
	 *
	 * <p>The cell is only a placeholder: return an empty cell and show the
	 * data in {@link ListitemRenderer#render}. Create one cell only, not one
	 * per column.
	 *
	 * <p>Call {@link Listcell#applyProperties} on the cell you create, so it
	 * gets the properties defined in its component definition.
	 * Do not call {@link Listcell#setParent} or {@link Listitem#setParent}:
	 * the listbox attaches them.
	 *
	 * <p>If null is returned, the listbox creates the cell as follows.
	 * <pre>{@code
	 * final Listcell cell = new Listcell();
	 * cell.applyProperties();
	 * return cell;
	 * }</pre>
	 *
	 * @param item the unloaded list item: the one returned by
	 * {@link #newListitem}, or the group head or foot created for a
	 * {@link GroupsModel}
	 * @return the list cell, or null to let the listbox create it
	 */
	public Listcell newListcell(Listitem item);

	/** A flag of {@link #getControls}: the placeholder cell added by
	 * {@link #newListcell} is detached before {@link ListitemRenderer#render}
	 * is called.
	 *
	 * <p>A renderer that does not implement this interface behaves as if
	 * this flag is set. Without this flag, {@link ListitemRenderer#render}
	 * receives the item with its placeholder cell and must take that cell into
	 * account. In both cases, if the item has no child after rendering, the
	 * placeholder cell is attached back.
	 */
	public static final int DETACH_ON_RENDER = 0x0001;

	/** Returns how the listbox renders the items of its model.
	 * It is called each time an item is rendered.
	 *
	 * @return {@link #DETACH_ON_RENDER}, or 0 to keep the placeholder cell
	 * when {@link ListitemRenderer#render} is called
	 */
	public int getControls();
}
