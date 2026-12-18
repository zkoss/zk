/* ListboxSelectedItemConverter.java

	Purpose:
		
	Description:
		
	History:
		Aug 17, 2011 6:10:20 PM, Created by henrichen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/

package org.zkoss.bind.converter.sys;

import java.util.Iterator;
import java.util.Set;

import org.zkoss.bind.BindContext;
import org.zkoss.bind.Converter;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zul.ListModel;
import org.zkoss.zul.Listbox;
import org.zkoss.zul.Listitem;
import org.zkoss.zul.ext.Selectable;

/**
 * Convert listbox selected listitem to bean and vice versa.
 * The bean value is the model element (with a model) or the value of the listitem
 * (without a model).
 * @author henrichen
 * @author dennis
 * @since 6.0.0
 */
public class ListboxSelectedItemConverter implements Converter, java.io.Serializable {
	private static final long serialVersionUID = 201108171811L;

	/**
	 * Selects the listitem of the bean value.
	 * With a model, the selection of the model is changed and {@link #IGNORED_VALUE}
	 * is returned: a non-null {@code val} is added to the selection, null clears it.
	 * Without a model, the first {@link Listitem} whose value equals {@code val}
	 * is returned, and null if there is none or {@code val} is null.
	 * @param val the bean value
	 * @param comp the {@link Listbox}
	 * @param ctx the bind context
	 * @return the listitem to select, null, or {@link #IGNORED_VALUE} if a model is used
	 * @throws UiException if the model is not {@link Selectable}
	 */
	@SuppressWarnings("unchecked")
	public Object coerceToUi(Object val, Component comp, BindContext ctx) {
		Listbox lbx = (Listbox) comp;
		final ListModel<?> model = lbx.getModel();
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
				for (final Iterator<?> it = lbx.getItems().iterator(); it.hasNext();) {
					final Listitem li = (Listitem) it.next();
					Object bean = li.getValue();
					if (val.equals(bean)) {
						return li;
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
	 * Returns the bean value of the selected listitem.
	 * With a model, it is the first element of the selection of the model, or null
	 * if the selection is empty. Without a model, it is the value of {@code val}.
	 * @param val the selected {@link Listitem}
	 * @param comp the {@link Listbox}
	 * @param ctx the bind context
	 * @return the bean value, or null if {@code val} is null
	 * @throws UiException if {@code val} is not null and the model is not
	 * {@link Selectable}
	 */
	public Object coerceToBean(Object val, Component comp, BindContext ctx) {
		if (val != null) {
			final Listbox lbx = (Listbox) comp;
			final ListModel<?> model = lbx.getModel();
			if (model != null && !(model instanceof Selectable)) {
				throw new UiException("model doesn't implement Selectable");
			}
			if (model != null) {
				Set<?> selection = ((Selectable<?>) model).getSelection();
				if (selection == null || selection.size() == 0)
					return null;
				return selection.iterator().next();
			} else {
				return ((Listitem) val).getValue();
			}
		}
		return null;
	}

}
