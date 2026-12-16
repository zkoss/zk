/** TabboxEngine.java.

	Purpose:
		
	Description:
		
	History:
		10:23:44 AM Nov 14, 2013, Created by jumperchen

Copyright (C) 2013 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zul.impl;

import org.zkoss.zul.ListModel;
import org.zkoss.zul.Tabbox;
import org.zkoss.zul.event.ListDataEvent;

/**
 * Renders the tabs and tab panels of a {@link Tabbox} from its {@link ListModel}.
 *
 * <p>A tabbox uses the engine given to {@link Tabbox#setEngine(TabboxEngine)};
 * without one, it instantiates the class named by the library property
 * {@code org.zkoss.zul.tabbox.engine.class}. Rendering a tabbox from a model
 * is available in ZK EE only.
 *
 * @author jumperchen
 * @since 7.0.0
 * @see Tabbox#setModel(ListModel)
 */
public interface TabboxEngine {
	/** The name of the tabbox attribute set while an {@code onInitRender} event is posted and not yet processed. */
	public static final String ATTR_ON_INIT_RENDER_POSTED = "org.zkoss.zul.onInitLaterPosted";
	/** The name of the tabbox attribute set while the tabbox changes its selected tab, to prevent a recursive selection. */
	public static final String ATTR_CHANGING_SELECTION = "org.zkoss.zul.tabbox.changingSelection";

	/**
	 * Renders all tabs and tab panels of the given tabbox from its model.
	 * It is called when the tabbox processes {@code onInitRender}.
	 * @param tabbox the tabbox to render
	 */
	public void doInitRenderer(Tabbox tabbox);

	/**
	 * Updates the tabs and tab panels of the given tabbox after its model changed.
	 * @param tabbox the tabbox whose model changed
	 * @param event the change of the model
	 */
	public void doDataChange(Tabbox tabbox, ListDataEvent event);
}
