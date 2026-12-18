/* ListgroupRendererExt.java

	Purpose:
		
	Description:
		
	History:
		Fri Aug 29 15:22:30     2008, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

/**
 * An optional interface a {@link ListitemRenderer} implements to control how
 * a {@link Listbox} creates the {@link Listgroup} and {@link Listgroupfoot} of a
 * {@link GroupsModel} before they are rendered.
 *
 * <p>The listbox calls {@link #newListgroup} for each group head and
 * {@link #newListgroupfoot} for each group foot of the model, marks the result
 * unloaded, adds a placeholder cell (see {@link ListitemRendererExt#newListcell}) and
 * attaches it; it is passed to {@link ListitemRenderer#render} later.
 *
 * @author tomyeh
 * @since 3.5.0
 */
public interface ListgroupRendererExt {
	/** Creates the {@link Listgroup} for a group head of the model. The listbox
	 * then sets whether it is open from the model.
	 *
	 * <p>Call {@link Listgroup#applyProperties} on the component you create, so
	 * it gets the properties defined in its component definition.
	 * Do not call {@link Listgroup#setParent}: the listbox attaches it.
	 *
	 * <p>If null is returned, the listbox creates it as follows.
	 * <pre>{@code
	 * final Listgroup group = new Listgroup();
	 * group.applyProperties();
	 * return group;
	 * }</pre>
	 *
	 * @param listbox the listbox the group head is created for
	 * @return the group head, or null to let the listbox create it
	 */
	public Listgroup newListgroup(Listbox listbox);

	/** Creates the {@link Listgroupfoot} for a group foot of the model.
	 *
	 * <p>Call {@link Listgroupfoot#applyProperties} on the component you create, so
	 * it gets the properties defined in its component definition.
	 * Do not call {@link Listgroupfoot#setParent}: the listbox attaches it.
	 *
	 * <p>If null is returned, the listbox creates it as follows.
	 * <pre>{@code
	 * final Listgroupfoot groupfoot = new Listgroupfoot();
	 * groupfoot.applyProperties();
	 * return groupfoot;
	 * }</pre>
	 *
	 * @param listbox the listbox the group foot is created for
	 * @return the group foot, or null to let the listbox create it
	 */
	public Listgroupfoot newListgroupfoot(Listbox listbox);
}
