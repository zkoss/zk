/* ListboxSelectedItemsConverter.java

	Purpose:
		
	Description:
		
	History:
		Aug 17, 2011 6:10:20 PM, Created by henrichen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/

package org.zkoss.bind.converter.sys;

import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;

import org.zkoss.bind.BindContext;
import org.zkoss.bind.Converter;
import org.zkoss.lang.Classes;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zul.ListModel;
import org.zkoss.zul.Listbox;
import org.zkoss.zul.Listitem;
import org.zkoss.zul.ext.Selectable;

/**
 * Convert listbox selected listitems to bean and vice versa.
 * The bean value is a Set of the model elements (with a model) or of the values of
 * the listitems (without a model).
 * @author dennis
 * @since 6.0.0
 */
public class ListboxSelectedItemsConverter implements Converter, java.io.Serializable {
	private static final long serialVersionUID = 201108171811L;

	/**
	 * Selects the listitems of the bean values.
	 * With a model, the selection of the model is replaced with {@code val}, or
	 * cleared if {@code val} is null or empty, and {@link #IGNORED_VALUE} is returned.
	 * Without a model, a Set of the {@link Listitem}s whose value is in {@code val}
	 * is returned, which is empty if {@code val} is null or empty.
	 * A value that cannot be coerced to a Set, such as an array, throws a
	 * ClassCastException.
	 * @param val the bean value, a Collection of the selected values, or null
	 * @param comp the {@link Listbox}
	 * @param ctx the bind context
	 * @return the Set of listitems to select, or {@link #IGNORED_VALUE} if a model
	 * is used
	 * @throws UiException if the model is not {@link Selectable}
	 */
	@SuppressWarnings("unchecked")
	public Object coerceToUi(Object val, Component comp, BindContext ctx) {
		Listbox lbx = (Listbox) comp;
		final ListModel<?> model = lbx.getModel();
		if (model != null && !(model instanceof Selectable)) {
			//model has to implement Selectable if binding to selectedItems
			throw new UiException("model doesn't implement Selectable");
		}

		final Set<Listitem> items = new LinkedHashSet<Listitem>();
		Set<Object> vals = val == null ? null : (Set<Object>) Classes.coerce(LinkedHashSet.class, val);

		if (vals != null && vals.size() > 0) {
			if (model != null) {
				((Selectable<Object>) model).setSelection(vals);
			} else {
				for (final Iterator<?> it = lbx.getItems().iterator(); it.hasNext();) {
					final Listitem li = (Listitem) it.next();
					Object bean = li.getValue();

					if (vals.contains(bean)) {
						items.add(li);
					}
				}
			}
		} else if (model != null && !((Selectable<Object>) model).isSelectionEmpty()) {
			((Selectable<Object>) model).clearSelection();
		}

		return model == null ? items : IGNORED_VALUE;
	}

	/**
	 * Returns the bean values of the selected listitems.
	 * With a model, it is a copy of the selection of the model. Without a model, it
	 * holds the value of each listitem in {@code val}.
	 * @param val the Set of the selected {@link Listitem}s
	 * @param comp the {@link Listbox}
	 * @param ctx the bind context
	 * @return a new Set of the selected values, which is empty if {@code val} is null
	 * @throws UiException if {@code val} is not null and the model is not
	 * {@link Selectable}
	 */
	@SuppressWarnings("unchecked")
	public Object coerceToBean(Object val, Component comp, BindContext ctx) {
		Set<Object> vals = new LinkedHashSet<Object>();
		if (val != null) {
			final Listbox lbx = (Listbox) comp;
			final ListModel<?> model = lbx.getModel();
			if (model != null && !(model instanceof Selectable)) {
				throw new UiException("model doesn't implement Selectable");
			}

			if (model != null) {
				Set<?> selection = ((Selectable<?>) model).getSelection();
				if (selection != null && selection.size() > 0) {
					for (Object o : selection) {
						vals.add(o);
					}
				}
			} else {
				final Set<Listitem> items = (Set<Listitem>) Classes.coerce(HashSet.class, val);
				for (Listitem item : items) {
					vals.add(item.getValue());
				}
			}
		}
		return vals;
	}

}
