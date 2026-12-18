/* GroupsModel.java

	Purpose:
		
	Description:
		
	History:
		Mon Sep  1 10:10:34     2008, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import org.zkoss.zul.event.GroupsDataListener;
import org.zkoss.zul.ext.GroupsSortableModel;

/**
 * The data model of a {@link Listbox} or {@link Grid} that shows its data
 * in groups. Each group has a head, its children and an optional foot.
 *
 * <p>Generics:
 * <dl>
 * <dt>D</dt><dd>The class of each child (an element of a group)</dd>
 * <dt>H</dt><dd>The class of each group head</dd>
 * <dt>F</dt><dd>The class of each group foot</dd>
 * </dl>
 *
 * <p>Assign it with {@link Listbox#setModel(GroupsModel)} or
 * {@link Grid#setModel(GroupsModel)}. The component shows each group as a
 * {@link Listgroup} or {@link Group} with the head, then the children, then
 * a {@link Listgroupfoot} or {@link Groupfoot} with the foot if
 * {@link #hasGroupfoot} returns true. The children of a closed group are not
 * rendered until the group is opened. The component listens to the model's
 * {@link org.zkoss.zul.event.GroupsDataEvent}s to update itself when the
 * data changes.
 *
 * <p>To sort the data when the user clicks a sortable column header, the
 * model must also implement {@link GroupsSortableModel}. A {@link Listbox}
 * uses the selection of the model if it implements
 * {@link org.zkoss.zul.ext.Selectable}; otherwise it keeps the selection
 * itself.
 * {@link GroupsModelArray} implements both; {@link SimpleGroupsModel} keeps
 * fixed groups. {@link AbstractGroupsModel} is a base for your own model.
 *
 * @author tomyeh
 * @since 3.5.0
 * @see GroupsSortableModel
 * @see ListModel
 */
public interface GroupsModel<D, H, F> {
	/** Returns the head of the group at the specified index.
	 * It is the data rendered into the {@link Group} or {@link Listgroup}.
	 * @param groupIndex the index of the group.
	 * @return the head of the group
	 */
	public H getGroup(int groupIndex);

	/** Returns the number of groups.
	 * @return the number of groups
	 */
	public int getGroupCount();

	/** Returns the child at the specified index of the specified group.
	 * @param groupIndex the index of the group.
	 * @param index the index of the child in the group.
	 * @return the child
	 */
	public D getChild(int groupIndex, int index);

	/** Returns the number of children of the specified group.
	 * <p>Note: it does <i>not</i> include the group head or foot.
	 * @param groupIndex the index of the group.
	 * @return the number of children of the group
	 */
	public int getChildCount(int groupIndex);

	/** Returns the foot of the specified group, or null if the group has no
	 * foot. It is the data rendered into the {@link Groupfoot} or
	 * {@link Listgroupfoot}.
	 *
	 * <p>Note: it is called only if {@link #hasGroupfoot} returns true.
	 * @param groupIndex the index of the group.
	 * @return the foot of the group, or null if it has none
	 */
	public F getGroupfoot(int groupIndex);

	/** Returns whether the specified group has a foot. If false, the component
	 * shows no group foot for the group.
	 * @param groupIndex the index of the group.
	 * @return true if the group has a foot
	 */
	public boolean hasGroupfoot(int groupIndex);

	/** Adds a listener that is notified each time the data of this model
	 * changes. Components add their own listener when the model is assigned
	 * to them.
	 * @param l the listener to add
	 */
	public void addGroupsDataListener(GroupsDataListener l);

	/** Removes a listener added by {@link #addGroupsDataListener}.
	 * @param l the listener to remove
	 */
	public void removeGroupsDataListener(GroupsDataListener l);

	/** Returns whether the group at the specified index is open.
	 * The component reads it when it renders the model, and shows the
	 * children of a closed group only after the group is opened.
	 * @param groupIndex the index of the group.
	 * @return true if the group is open
	 * @since 6.0.0
	 */
	public boolean isGroupOpened(int groupIndex);

	/** Opens the group at the specified index.
	 * The component calls it when the user opens a group.
	 * @param groupIndex the index of the group.
	 * @return true if the group was closed and is opened now; false if it
	 * was already open.
	 * @since 6.0.0
	 */
	public boolean addOpenGroup(int groupIndex);

	/** Closes the group at the specified index.
	 * The component calls it when the user closes a group.
	 * @param groupIndex the index of the group.
	 * @return true if the group was open and is closed now; false if it
	 * was already closed.
	 * @since 6.0.0
	 */
	public boolean removeOpenGroup(int groupIndex);
}
