/* RadiogroupSelectedItemConverter.java

{{IS_NOTE
	Purpose:
		
	Description:
		
	History:
		Mon Mar 12 11:05:43     2007, Created by Henri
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
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;
import org.zkoss.zul.ext.Selectable;

/**
 * Convert Radiogroup selected item to radio value and vice versa.
 * The bean value is the model element (with a model) or the value of the radio
 * (without a model).
 *
 * @author Dennis
 * @since 6.0.0
 */
public class RadiogroupSelectedItemConverter implements Converter, java.io.Serializable {
	private static final long serialVersionUID = 200808191534L;

	/**
	 * Selects the radio of the bean value.
	 * With a model, the selection of the model is changed and {@link #IGNORED_VALUE}
	 * is returned: a non-null {@code val} is added to the selection, null clears it.
	 * Without a model, the first {@link Radio} whose value equals {@code val}
	 * is returned, and null if there is none or {@code val} is null.
	 * @param val the bean value
	 * @param comp the {@link Radiogroup}
	 * @param ctx the bind context
	 * @return the radio to select, null, or {@link #IGNORED_VALUE} if a model is used
	 * @throws UiException if the model is not {@link Selectable}
	 */
	@SuppressWarnings("unchecked")
	public Object coerceToUi(Object val, Component comp, BindContext ctx) {
		Radiogroup radiogroup = (Radiogroup) comp;
		final ListModel<?> model = radiogroup.getModel();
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
				for (final Iterator<?> it = radiogroup.getItems().iterator(); it.hasNext();) {
					final Radio radio = (Radio) it.next();
					if (val.equals(radio.getValue())) {
						return radio;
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
	 * Returns the bean value of the selected radio.
	 * The model is that of the radiogroup of {@code val}. With a model, it is the first
	 * element of the selection of the model, or null if the selection is empty.
	 * Without a model, it is the value of {@code val}.
	 * @param val the selected {@link Radio}
	 * @param comp the {@link Radiogroup}
	 * @param ctx the bind context
	 * @return the bean value, or null if {@code val} is null
	 * @throws UiException if {@code val} is not null and the model is not
	 * {@link Selectable}
	 */
	public Object coerceToBean(Object val, Component comp, BindContext ctx) {
		if (val != null) {
			final ListModel<?> model = ((Radio) val).getRadiogroup().getModel();

			if (model != null && !(model instanceof Selectable)) {
				throw new UiException("model doesn't implement Selectable");
			}
			if (model != null) {
				Set<?> selection = ((Selectable<?>) model).getSelection();
				if (selection == null || selection.size() == 0)
					return null;
				return selection.iterator().next();
			} else {
				return ((Radio) val).getValue();
			}
		}
		return null;
	}
}
