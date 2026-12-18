/* RowRenderer.java

	Purpose:
		
	Description:
		
	History:
		Thu Mar  8 10:55:50     2007, Created by tomyeh

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

/**
 * Renders the data of a {@link ListModel} element into a {@link Row} of a
 * {@link Grid}.
 *
 * <p>Assign a renderer with {@link Grid#setRowRenderer(RowRenderer)}.
 * Without one, the grid uses its {@code model} template or, if there is no
 * template, a single {@link Label} showing the data converted by
 * {@link org.zkoss.lang.Objects#toString(Object)}.
 * The grid calls {@link #render} only for a row that is not loaded yet, so
 * with paging or render-on-demand only the rows about to be shown are
 * rendered.
 *
 * <pre>{@code
 * grid.setRowRenderer((Row row, Person person, int index) -> {
 *     row.appendChild(new Label(person.getName()));
 *     row.appendChild(new Label(String.valueOf(person.getAge())));
 *     row.setValue(person);
 * });
 * }</pre>
 *
 * <p>To control how the grid creates the rows and their placeholder cells,
 * implement {@link RowRendererExt} too; for the group heads and group feet
 * of a {@link GroupsModel}, implement {@link GroupRendererExt}.
 * To be notified before and after a batch of rows is rendered (for example,
 * to use one transaction for the whole batch), implement {@link RendererCtrl}.
 *
 * @author tomyeh
 * @see ListModel
 * @see Grid
 * @see RowRendererExt
 * @see GroupRendererExt
 */
public interface RowRenderer<T> {
	/** Renders the data to the specified row.
	 *
	 * <p>The row is already attached to the grid. Unless this renderer
	 * implements {@link RowRendererExt} and {@link RowRendererExt#getControls}
	 * leaves out {@link RowRendererExt#DETACH_ON_RENDER}, the row has no
	 * child when this method is called; otherwise it still holds the
	 * placeholder cell created by {@link RowRendererExt#newCell}.
	 * If the row has no child when this method returns, the placeholder
	 * cell is attached back.
	 *
	 * <p>Append one component per column. When the model is a
	 * {@link GroupsModel}, the row is a {@link Group} or a {@link Groupfoot}
	 * for a group head or foot.
	 *
	 * @param row the row to render the data into
	 * @param data the model element, as returned by {@link ListModel#getElementAt}
	 * @param index the index of the data in the model
	 * @throws Exception if the data cannot be rendered. The grid appends a
	 * {@link Label} with the exception message to the row, marks it loaded and
	 * passes the exception to {@link RendererCtrl#doCatch} if this renderer
	 * implements {@link RendererCtrl}; otherwise it rethrows it wrapped in a
	 * {@link org.zkoss.zk.ui.UiException}.
	 */
	public void render(Row row, T data, int index) throws Exception;
}
