/* ComboboxSelectedItemConverter.java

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
import org.zkoss.zul.Combobox;
import org.zkoss.zul.Comboitem;
import org.zkoss.zul.ListModel;
import org.zkoss.zul.ext.Selectable;

/**
 * Convert combobox selected comboitem to bean and vice versa.
 * The bean value is the model element (with a model) or the value of the comboitem
 * (without a model).
 * @author henrichen
 * @author dennis
 * @since 6.0.0
 */
public class ComboboxSelectedItemConverter implements Converter, java.io.Serializable {
	private static final long serialVersionUID = 201108171811L;

	/**
	 * Selects the comboitem of the bean value.
	 * With a model, the selection of the model is changed and {@link #IGNORED_VALUE}
	 * is returned: a non-null {@code val} is added to the selection, null clears it.
	 * Without a model, the first {@link Comboitem} whose value equals {@code val}
	 * is returned, and null if there is none or {@code val} is null.
	 * @param val the bean value
	 * @param comp the {@link Combobox}
	 * @param ctx the bind context
	 * @return the comboitem to select, null, or {@link #IGNORED_VALUE} if a model is used
	 * @throws UiException if the model is not {@link Selectable}
	 */
	@SuppressWarnings("unchecked")
	public Object coerceToUi(Object val, Component comp, BindContext ctx) {
		Combobox cbx = (Combobox) comp;
		final ListModel<?> model = cbx.getModel();
		//ZK-762 selection of ListModelList is not correct if binding to selectedItem
		if (model != null && !(model instanceof Selectable)) {
			//model has to implement Selectable if binding to selectedItem
			throw new UiException("model doesn't implement Selectable");
		}

		//Notice, clear selection will cause combobox fire onAfterRender, and then reload selectedItem , 
		//it cause infinity loop

		if (val != null) {
			if (model != null) {
				((Selectable<Object>) model).addToSelection(val);
				return IGNORED_VALUE;
			} else {
				for (final Iterator<?> it = cbx.getItems().iterator(); it.hasNext();) {
					final Comboitem ci = (Comboitem) it.next();

					Object bean = ci.getValue();

					if (val.equals(bean)) {
						return ci;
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
	 * Returns the bean value of the selected comboitem.
	 * With a model, it is the first element of the selection of the model, or null
	 * if the selection is empty. Without a model, it is the value of {@code val}.
	 * @param val the selected {@link Comboitem}
	 * @param comp the {@link Combobox}
	 * @param ctx the bind context
	 * @return the bean value, or null if {@code val} is null
	 * @throws UiException if {@code val} is not null and the model is not
	 * {@link Selectable}
	 */
	public Object coerceToBean(Object val, Component comp, BindContext ctx) {
		if (val != null) {
			final Combobox lbx = (Combobox) comp;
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
				return ((Comboitem) val).getValue();
			}
		}
		return null;
	}

}
