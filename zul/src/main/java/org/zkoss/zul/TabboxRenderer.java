/** TabboxRenderer.java.

	Purpose:
		
	Description:
		
	History:
		11:48:37 AM Nov 6, 2013, Created by jumperchen

Copyright (C) 2013 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zul;

/**
 * Renders the data of a {@link ListModel} element into a {@link Tab} and a
 * {@link Tabpanel} of a {@link Tabbox}. Rendering a tabbox from a model
 * requires ZK EE.
 *
 * <p>Assign a renderer with {@link Tabbox#setTabboxRenderer(TabboxRenderer)}.
 * Without one, the tabbox uses its {@code model:tab} and
 * {@code model:tabpanel} templates or, if there is none, sets the tab's label
 * and adds a {@link Label} to the tabpanel, both showing
 * the data converted by {@link org.zkoss.lang.Objects#toString(Object)}.
 *
 * <p>For each model element, the tabbox creates an empty {@link Tab},
 * inserts it at the element's index and calls {@link #renderTab}; then it
 * does the same with a {@link Tabpanel} and {@link #renderTabpanel}.
 * An exception thrown by either method is logged and stops the rendering of
 * the remaining elements.
 *
 * @author jumperchen
 * @see ListModel
 * @since 7.0.0
 */
public interface TabboxRenderer<T> {
	/** Renders the data to the specified tab.
	 *
	 * @param tab the tab to render the data into. It is already attached to
	 * the tabbox's {@link Tabs} and has no child.
	 * @param data the model element, as returned by {@link ListModel#getElementAt}
	 * @param index the index of the data in the model
	 * @throws Exception if the data cannot be rendered. The tabbox sets the
	 * tab's label to the exception message.
	 */
	public void renderTab(Tab tab, T data, int index) throws Exception;

	/** Renders the data to the specified tabpanel. It is called after
	 * {@link #renderTab} for the same data.
	 *
	 * @param tabpanel the tabpanel to render the data into. It is already
	 * attached to the tabbox's {@link Tabpanels} and has no child.
	 * @param data the model element, as returned by {@link ListModel#getElementAt}
	 * @param index the index of the data in the model
	 * @throws Exception if the data cannot be rendered. The tabbox adds a
	 * {@link Label} with the exception message to the tabpanel.
	 */
	public void renderTabpanel(Tabpanel tabpanel, T data, int index) throws Exception;

}
