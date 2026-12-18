/* TabboxSelectedTabConverter.java

{{IS_NOTE
	Purpose:
		
	Description:
		
	History:
		Tue Nov 13 14:39:14     2007, Created by Henri
}}IS_NOTE

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
}}IS_RIGHT
*/
package org.zkoss.bind.converter.sys;

import java.util.Iterator;
import java.util.Set;

import org.zkoss.bind.BindContext;
import org.zkoss.bind.Converter;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zul.ListModel;
import org.zkoss.zul.Tab;
import org.zkoss.zul.Tabbox;
import org.zkoss.zul.Tabs;
import org.zkoss.zul.ext.Selectable;

/**
 * Convert tabbox selected tab and vice versa.
 * The bean value is the model element (with a model) or the label of the tab
 * (without a model).
 *
 * @author Dennis
 * @since 6.0.0
 */
public class TabboxSelectedTabConverter implements Converter, java.io.Serializable {
	private static final long serialVersionUID = 200808190445L;

	/**
	 * Selects the tab of the bean value.
	 * With a model, the selection of the model is changed and {@link #IGNORED_VALUE}
	 * is returned: a non-null {@code val} is added to the selection, null clears it.
	 * Without a model, the first {@link Tab} of the tabbox whose label equals
	 * {@code val} is returned, and null if there is none or {@code val} is null.
	 * @param val the bean value
	 * @param comp the {@link Tabbox}
	 * @param ctx the bind context
	 * @return the tab to select, null, or {@link #IGNORED_VALUE} if a model is used
	 * @throws UiException if the model is not {@link Selectable}
	 */
	@SuppressWarnings("unchecked")
	public Object coerceToUi(Object val, Component comp, BindContext ctx) {
		Tabbox tbx = (Tabbox) comp;
		final ListModel<?> model = tbx.getModel();
		//ZK-762 selection of ListModelList is not correct if binding to selectedItem
		if (model != null && !(model instanceof Selectable)) {
			//model has to implement Selectable if binding to selectedItem
			throw new UiException("model doesn't implement Selectable");
		}

		if (val != null) {
			if (model != null) {
				((Selectable<Object>) model).addToSelection(val);
				return IGNORED_VALUE;
			} else {
				Tabs tabs = ((Tabbox) comp).getTabs();
				if (tabs != null) {
					for (Iterator<Component> it = tabs.getChildren().iterator(); it.hasNext();) {
						final Component child = it.next();
						if (child instanceof Tab) {
							if (val.equals(((Tab) child).getLabel())) {
								return child;
							}
						}
					}
				}
			}
		}

		if (model != null) {
			Set<Object> sels = ((Selectable<Object>) model).getSelection();
			if (sels != null && sels.size() > 0)
				((Selectable<Object>) model).clearSelection();
			return IGNORED_VALUE;
		}
		return null;
	}

	/**
	 * Returns the bean value of the selected tab.
	 * With a model, it is the first element of the selection of the model, or null
	 * if the selection is empty. Without a model, it is the label of {@code val}.
	 * @param val the selected {@link Tab}
	 * @param comp the {@link Tabbox}
	 * @param ctx the bind context
	 * @return the bean value, or null if {@code val} is null
	 * @throws UiException if {@code val} is not null and the model is not
	 * {@link Selectable}
	 */
	public Object coerceToBean(Object val, Component comp, BindContext ctx) {
		if (val != null) {
			final Tabbox tbx = (Tabbox) comp;
			final ListModel<?> model = tbx.getModel();
			if (model != null && !(model instanceof Selectable)) {
				throw new UiException("model doesn't implement Selectable");
			}
			if (model != null) {
				Set<?> selection = ((Selectable<?>) model).getSelection();
				if (selection == null || selection.size() == 0)
					return null;
				return selection.iterator().next();
			} else {
				return ((Tab) val).getLabel();
			}
		}
		return null;
	}
}
