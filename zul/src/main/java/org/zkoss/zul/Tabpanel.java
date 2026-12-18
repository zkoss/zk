/* Tabpanel.java

	Purpose:
		
	Description:
		
	History:
		Tue Jul 12 10:43:10     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.util.Iterator;

import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zul.impl.XulElement;

/**
 * The content of a tab in a {@link Tabbox}. Its parent must be a {@link Tabpanels};
 * the n-th tab panel belongs to the n-th {@link Tab} ({@link #getLinkedTab}), and
 * it is shown only while that tab is selected.
 *
 * <p>Default {@link #getZclass}: "z-tabpanel" (since 3.5.0).
 *
 * @author tomyeh
 */
public class Tabpanel extends XulElement {
	/**
	 * Constructs a tab panel.
	 */
	public Tabpanel() {
	}

	/** Returns the tabbox that owns this component, or null if it is not in a tabbox.
	 * @return the tabbox, or null if this panel is not in one
	 */
	public Tabbox getTabbox() {
		final Tabpanels panels = (Tabpanels) getParent();
		return panels != null ? panels.getTabbox() : null;
	}

	/** Returns the tab at the same index as this tab panel, or null if there is none.
	 * @return the linked tab, or null if there is none
	 */
	public Tab getLinkedTab() {
		final int j = getIndex();
		if (j >= 0) {
			final Tabbox tabbox = getTabbox();
			if (tabbox != null) {
				final Tabs tabs = tabbox.getTabs();
				if (tabs != null && tabs.getChildren().size() > j)
					return (Tab) tabs.getChildren().get(j);
			}
		}
		return null;
	}

	/** Returns whether the linked tab ({@link #getLinkedTab}) is selected.
	 * @return true if the linked tab exists and is selected
	 */
	public boolean isSelected() {
		final Tab tab = getLinkedTab();
		return tab != null && tab.isSelected();
	}

	/** Returns the index of this panel, or -1 if it doesn't belong to any
	 * tabpanels.
	 * @return the index of this panel among the tab panels, or -1 if it has no parent
	 */
	public int getIndex() {
		final Tabpanels tabpanels = (Tabpanels) getParent();
		if (tabpanels == null)
			return -1;
		int j = 0;
		for (Iterator<Component> it = tabpanels.getChildren().iterator();; ++j)
			if (it.next() == this)
				return j;
	}

	/** Returns the style class.
	 * <p>Default: "z-tabpanel".
	 * @since 3.5.0
	 */
	public String getZclass() {
		return _zclass == null ? "z-tabpanel" : _zclass;
	}

	/**
	 * Returns whether this tab panel is visible: it must be visible itself and
	 * selected ({@link #isSelected}).
	 */
	public boolean isVisible() {
		return super.isVisible() && isSelected();
	}

	// used for stateless API to get real visible state.
	private boolean isRawVisible() {
		return super.isVisible();
	}

	public void beforeParentChanged(Component parent) {
		if (parent != null && !(parent instanceof Tabpanels))
			throw new UiException("Wrong parent: " + parent);
		super.beforeParentChanged(parent);
	}
}
