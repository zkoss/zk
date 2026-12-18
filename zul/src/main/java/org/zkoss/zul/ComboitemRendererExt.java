/* ComboitemRendererExt.java

	Purpose:
		
	Description:
		
	History:
		Dec 27, 2007 11:27:33 AM , Created by jumperchen

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

/**
 * Lets a {@link ComboitemRenderer} create the {@link Comboitem}s that a
 * {@link Combobox} renders from its model, for example to use a subclass of
 * {@link Comboitem}. The renderer implements both interfaces.
 *
 * @author jumperchen
 */
public interface ComboitemRendererExt {
	/**
	 * Creates a comboitem for rendering an element of the model. The combobox adds
	 * the returned item as its child and then passes it to
	 * {@link ComboitemRenderer#render}, so do not call {@link Comboitem#setParent}.
	 *
	 * <p>Call {@link Comboitem#applyProperties} on the new item so that it gets the
	 * properties defined in its component definition. If null is returned, the
	 * combobox creates the item as follows:
	 *
	 * <pre>{@code
	 * final Comboitem item = new Comboitem();
	 * item.applyProperties();
	 * return item;
	 * }</pre>
	 *
	 * @param combobox the combobox that the item is created for
	 * @return the new comboitem, or null to let the combobox create a
	 * {@link Comboitem}
	 */
	public Comboitem newComboitem(Combobox combobox);
}
