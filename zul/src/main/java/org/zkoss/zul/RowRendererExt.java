/* RowRendererExt.java

	Purpose:
		
	Description:
		
	History:
		Thu Mar  8 10:57:52     2007, Created by tomyeh

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import org.zkoss.zk.ui.Component;

/**
 * An optional interface a {@link RowRenderer} implements to control how a
 * {@link Grid} with a model creates its rows before they are rendered.
 *
 * <p>When the grid creates the rows for its model, it creates each row
 * unloaded: it calls {@link #newRow}, adds the placeholder cell returned by
 * {@link #newCell} and attaches the row. Later, when the row is about to be
 * shown, it calls {@link RowRenderer#render}, which fills it with the data.
 * {@link #getControls} decides whether the placeholder cell is removed
 * before that call.
 *
 * <p>Assigning a renderer that implements this interface to a grid that
 * has a model makes the grid remove all its rows and create them again.
 *
 * @author tomyeh
 */
public interface RowRendererExt {
	/** Creates the {@link Row} for a model element. The grid marks it
	 * unloaded, adds the placeholder cell from {@link #newCell} and attaches
	 * it; it is passed to {@link RowRenderer#render} later.
	 * When the model is a {@link GroupsModel}, this method is called for the
	 * elements that are not a group head or foot; see
	 * {@link GroupRendererExt} for those.
	 *
	 * <p>Call {@link Row#applyProperties} on the row you create, so it gets
	 * the properties defined in its component definition.
	 * Do not call {@link Row#setParent}: the grid attaches the row.
	 *
	 * <p>If null is returned, the grid creates the row as follows.
	 * <pre>{@code
	 * final Row row = new Row();
	 * row.applyProperties();
	 * return row;
	 * }</pre>
	 *
	 * @param grid the grid the row is created for
	 * @return the row, or null to let the grid create it
	 */
	public Row newRow(Grid grid);

	/** Creates the placeholder cell of an <b>unloaded</b> row, that is, a row
	 * that {@link RowRenderer#render} has not filled with data yet. It is
	 * called for every row the grid creates for its model, group heads and
	 * feet included.
	 *
	 * <p>The cell is only a placeholder: return an empty component and show
	 * the data in {@link RowRenderer#render}. Create one cell only, not one
	 * per column.
	 *
	 * <p>Call {@link Component#applyProperties} on the component you create,
	 * so it gets the properties defined in its component definition.
	 * Do not call {@link Component#setParent} or {@link Row#setParent}:
	 * the grid attaches them.
	 *
	 * <p>If null is returned, the grid creates a {@link Label} whose value is
	 * a single space and whose {@link Label#isPre} is true, so the empty row
	 * keeps its height, and calls {@link Label#applyProperties} on it.
	 *
	 * @param row the unloaded row: the one returned by {@link #newRow}, or
	 * the group head or foot created for a {@link GroupsModel}
	 * @return the cell, or null to let the grid create it
	 */
	public Component newCell(Row row);

	/** A flag of {@link #getControls}: the placeholder cell added by
	 * {@link #newCell} is detached before {@link RowRenderer#render} is
	 * called.
	 *
	 * <p>A renderer that does not implement this interface behaves as if
	 * this flag is set. Without this flag, {@link RowRenderer#render}
	 * receives the row with its placeholder cell and must take that cell into
	 * account. In both cases, if the row has no child after rendering, the
	 * placeholder cell is attached back.
	 */
	public static final int DETACH_ON_RENDER = 0x0001;

	/** Returns how the grid renders the rows of its model.
	 * It is called each time a row is rendered.
	 *
	 * @return {@link #DETACH_ON_RENDER}, or 0 to keep the placeholder cell
	 * when {@link RowRenderer#render} is called
	 */
	public int getControls();
}
