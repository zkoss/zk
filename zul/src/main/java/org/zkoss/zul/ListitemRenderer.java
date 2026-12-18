/* ListitemRenderer.java

	Purpose:
		
	Description:
		
	History:
		Wed Aug 17 17:44:13     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

/**
 * Renders the data of a {@link ListModel} element into a {@link Listitem} of
 * a {@link Listbox}.
 *
 * <p>Assign a renderer with {@link Listbox#setItemRenderer(ListitemRenderer)}.
 * Without one, the listbox uses its {@code model} template or, if there is no
 * template, a single cell showing the data converted by
 * {@link org.zkoss.lang.Objects#toString(Object)}. The listbox
 * calls {@link #render} only for an item that is not loaded yet, so with
 * paging or render-on-demand only the items about to be shown are rendered.
 *
 * <pre>{@code
 * listbox.setItemRenderer((Listitem item, Person person, int index) -> {
 *     item.appendChild(new Listcell(person.getName()));
 *     item.appendChild(new Listcell(String.valueOf(person.getAge())));
 *     item.setValue(person);
 * });
 * }</pre>
 *
 * <p>To control how the listbox creates the items and their placeholder
 * cells, implement {@link ListitemRendererExt} too; for the group heads and
 * group feet of a {@link GroupsModel}, implement {@link ListgroupRendererExt}.
 * To be notified before and after a batch of items is rendered (for example,
 * to use one transaction for the whole batch), implement {@link RendererCtrl}.
 *
 * @author tomyeh
 * @see ListModel
 * @see Listbox
 * @see ListitemRendererExt
 * @see ListgroupRendererExt
 */
public interface ListitemRenderer<T> {
	/** Renders the data to the specified list item.
	 *
	 * <p>The item is already attached to the listbox. Unless this renderer
	 * implements {@link ListitemRendererExt} and {@link ListitemRendererExt#getControls}
	 * leaves out {@link ListitemRendererExt#DETACH_ON_RENDER}, the item has
	 * no child when this method is called; otherwise it still holds the
	 * placeholder cell created by {@link ListitemRendererExt#newListcell}.
	 * If the item has no child when this method returns, the placeholder
	 * cell is attached back.
	 *
	 * <p>Create one or more {@link Listcell} explicitly, or call
	 * {@link Listitem#setLabel}, which creates the first cell if there is none.
	 * When the model is a {@link GroupsModel}, the item is a {@link Listgroup}
	 * or a {@link Listgroupfoot} for a group head or foot.
	 *
	 * @param item the list item to render the data into
	 * @param data the model element, as returned by {@link ListModel#getElementAt}
	 * @param index the index of the data in the model
	 * @throws Exception if the data cannot be rendered. The listbox sets the
	 * item's label to the exception message, marks it loaded and passes the
	 * exception to {@link RendererCtrl#doCatch} if this renderer implements
	 * {@link RendererCtrl}; otherwise it rethrows it wrapped in a
	 * {@link org.zkoss.zk.ui.UiException}.
	 */
	public void render(Listitem item, T data, int index) throws Exception;
}
