/* RadioRenderer.java

	Purpose:
		
	Description:
		
	History:
		Jan 11, 2012 18:39:46 , Created by tonyq

Copyright (C) 2012 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

/**
 * Renders an element of the model of a {@link Radiogroup} ({@link Radiogroup#getModel})
 * into a {@link Radio}. Assign it with {@link Radiogroup#setRadioRenderer}.
 *
 * <pre>{@code
 * radiogroup.setRadioRenderer((Radio radio, Option option, int index) -> {
 *     radio.setLabel(option.getName());
 *     radio.setValue(option);
 * });
 * }</pre>
 *
 * <p>To be notified before and after the radios of a request are rendered, the
 * renderer can also implement {@link RendererCtrl}.
 *
 * @author tonyq
 * @see ListModel
 * @see Radio
 * @see Radiogroup
 */
public interface RadioRenderer<T> {
	/**
	 * Renders the data into the radio, usually by setting its label and value.
	 * The radio is a new {@link Radio} already appended to the radiogroup. The
	 * radiogroup does not set the value of the radio; set it here if you need
	 * {@link Radio#getValue}.
	 *
	 * <p>If it throws, the label of the radio is set to the message of the
	 * exception and the exception is passed on, to {@link RendererCtrl#doCatch} if
	 * the renderer implements {@link RendererCtrl}, or else wrapped in a
	 * {@link org.zkoss.zk.ui.UiException}.
	 *
	 * @param item the radio to render into
	 * @param data the element returned by {@link ListModel#getElementAt}
	 * @param index the index of the data in the model
	 * @throws Exception if the rendering fails
	 */
	public void render(Radio item, T data, int index) throws Exception;
}
