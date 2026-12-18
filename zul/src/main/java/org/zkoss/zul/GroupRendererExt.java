/* GroupRendererExt.java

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
 * An optional interface a {@link RowRenderer} implements to control how
 * a {@link Grid} creates the {@link Group} and {@link Groupfoot} of a
 * {@link GroupsModel} before they are rendered.
 *
 * <p>The grid calls {@link #newGroup} for each group head and
 * {@link #newGroupfoot} for each group foot of the model, marks the result
 * unloaded, adds a placeholder cell (see {@link RowRendererExt#newCell}) and
 * attaches it; it is passed to {@link RowRenderer#render} later.
 *
 * @author tomyeh
 * @since 3.5.0
 */
public interface GroupRendererExt {
	/** Creates the {@link Group} for a group head of the model. The grid
	 * then sets whether it is open from the model.
	 *
	 * <p>Call {@link Group#applyProperties} on the component you create, so
	 * it gets the properties defined in its component definition.
	 * Do not call {@link Group#setParent}: the grid attaches it.
	 *
	 * <p>If null is returned, the grid creates it as follows.
	 * <pre>{@code
	 * final Group group = new Group();
	 * group.applyProperties();
	 * return group;
	 * }</pre>
	 *
	 * @param grid the grid the group head is created for
	 * @return the group head, or null to let the grid create it
	 */
	public Group newGroup(Grid grid);

	/** Creates the {@link Groupfoot} for a group foot of the model.
	 *
	 * <p>Call {@link Groupfoot#applyProperties} on the component you create, so
	 * it gets the properties defined in its component definition.
	 * Do not call {@link Groupfoot#setParent}: the grid attaches it.
	 *
	 * <p>If null is returned, the grid creates it as follows.
	 * <pre>{@code
	 * final Groupfoot groupfoot = new Groupfoot();
	 * groupfoot.applyProperties();
	 * return groupfoot;
	 * }</pre>
	 *
	 * @param grid the grid the group foot is created for
	 * @return the group foot, or null to let the grid create it
	 */
	public Groupfoot newGroupfoot(Grid grid);
}
