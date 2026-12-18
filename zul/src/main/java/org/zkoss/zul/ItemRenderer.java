/* ItemRenderer.java

	Purpose:
		
	Description:
		
	History:
		Fri Sep 30 10:53:25 TST 2011, Created by jumperchen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import org.zkoss.zk.ui.Component;

/**
 * Renders each element of a component's model to a string, for components
 * that show a model element as a string rather than as child components,
 * such as {@link Selectbox}.
 *
 * <p>The owner component calls {@link #render} once for each element when it
 * renders its model, and decides how the string is shown. {@link Selectbox},
 * for example, shows it as the text of an option, escaped by the browser widget.
 *
 * @author jumperchen
 * @since 6.0.0
 */
public interface ItemRenderer<T> {

	/** Renders the data to a string and returns it.
	 *
	 * @param owner the component that this renderer belongs to (never null).
	 * @param data the model element being rendered
	 * @param index the index of the data in a list model, or among its siblings
	 * in a tree model
	 * @return the string representing the data. How it is shown depends
	 * on the owner component.
	 * @throws Exception if the data cannot be rendered. {@link Selectbox}
	 * wraps it in a {@link org.zkoss.zk.ui.UiException}.
	 */
	public String render(Component owner, T data, int index) throws Exception;
}
