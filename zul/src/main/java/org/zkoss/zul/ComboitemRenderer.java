/* ComboitemRenderer.java

	Purpose:
		
	Description:
		
	History:
		Dec 27, 2007 11:25:46 AM , Created by jumperchen

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

/**
 * Renders an element of the model of a {@link Combobox} ({@link Combobox#getModel})
 * into a {@link Comboitem}. Assign it with {@link Combobox#setItemRenderer}.
 *
 * <pre>{@code
 * combobox.setItemRenderer((Comboitem item, Person person, int index) -> {
 *     item.setLabel(person.getName());
 *     item.setDescription(person.getEmail());
 *     item.setValue(person);
 * });
 * }</pre>
 *
 * <p>To create the comboitems yourself, the renderer can also implement
 * {@link ComboitemRendererExt}. To be notified before and after the items of a
 * request are rendered, for example to render them all in one transaction, it
 * can also implement {@link RendererCtrl}.
 *
 * @author jumperchen
 * @see ListModel
 * @see Combobox
 * @see ComboitemRendererExt
 */
public interface ComboitemRenderer<T> {
	/**
	 * Renders the data into the comboitem, usually by setting its label and value.
	 * The item is already a child of the combobox. The combobox does not set the
	 * value of the item; set it here if you need {@link Comboitem#getValue}. With a
	 * {@link ListSubModel} model,
	 * {@link org.zkoss.zk.ui.event.SelectEvent#getSelectedObjects} is built from
	 * {@link Comboitem#getValue}, so it holds null for an item whose value is not set.
	 *
	 * <p>If it throws, the label of the item is set to the message of the
	 * exception and the exception is passed on, to {@link RendererCtrl#doCatch} if
	 * the renderer implements {@link RendererCtrl}, or else wrapped in a
	 * {@link org.zkoss.zk.ui.UiException}.
	 *
	 * @param item the comboitem to render into
	 * @param data the element returned by {@link ListModel#getElementAt}, or by the
	 * sub-model when the model is a {@link ListSubModel}
	 * @param index the index of the data in the (sub-)model
	 * @throws Exception if the rendering fails
	 */
	public void render(Comboitem item, T data, int index) throws Exception;
}
