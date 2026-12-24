/* AbstractSelectedIndexConverter.java

	Purpose:
		
	Description:
		
	History:
		Feb 3, 2012 6:10:20 PM, Created by dennis

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/

package org.zkoss.bind.converter.sys;

import java.util.Set;

import org.zkoss.bind.BindContext;
import org.zkoss.bind.Converter;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zul.ListModel;
import org.zkoss.zul.ext.Selectable;

/**
 * Convert selected index to bean and vice versa.
 * The selected index is loaded to the component's {@link Selectable} model if it
 * has one; otherwise the index is returned as is for the component to select.
 * @param <C> the type of the component the converter is applied to
 * @author dennis
 * @since 6.0.0
 */
public abstract class AbstractSelectedIndexConverter<C extends Component>
		implements Converter<Object, Object, C>, java.io.Serializable {
	private static final long serialVersionUID = 201108171811L;

	/**
	 * Selects the model element at the given index.
	 * If the component has a model, the selection of the model is changed and
	 * {@link #IGNORED_VALUE} is returned: a null or negative index clears the
	 * selection, otherwise the element at the index is added to it.
	 * If the component has no model, {@code val} is returned as is.
	 * @param val the selected index (an Integer), or null for no selection
	 * @param comp the component whose model is changed
	 * @param ctx the bind context
	 * @return {@link #IGNORED_VALUE}, or {@code val} if the component has no model
	 * @throws UiException if the model of the component is not {@link Selectable}
	 */
	@SuppressWarnings("unchecked")
	public Object coerceToUi(Object val, C comp, BindContext ctx) {

		final ListModel<?> model = getComponentModel(comp);
		//ZK-762 selection of ListModelList is not correct if binding to selectedItem
		if (model != null && !(model instanceof Selectable)) {
			//model has to implement Selectable if binding to selectedItem
			throw new UiException("model doesn't implement Selectable");
		}

		if (val != null) {
			if (model != null) {
				int index = ((Integer) val).intValue();
				if (index < 0) {
					Set<Object> sels = ((Selectable<Object>) model).getSelection();
					if (sels != null && sels.size() > 0)
						((Selectable<Object>) model).clearSelection();
				} else {
					((Selectable<Object>) model).addToSelection(model.getElementAt(index));
				}
				return IGNORED_VALUE;
			} else {
				return val;
			}
		}

		if (model != null) {
			Set<Object> sels = ((Selectable<Object>) model).getSelection();
			if (sels != null && sels.size() > 0)
				((Selectable<Object>) model).clearSelection();
			return IGNORED_VALUE;
		}
		return val;
	}

	/**
	 * Returns the list model currently set on the component.
	 * @param comp the component that has listmodel
	 * @return the model of the component, or null if the component has no list model
	 */
	protected abstract ListModel<?> getComponentModel(C comp);

	/**
	 * Returns the value as is.
	 * @param val the value of the component attribute
	 * @param comp the component
	 * @param ctx the bind context
	 * @return {@code val}
	 */
	public Object coerceToBean(Object val, C comp, BindContext ctx) {
		return val;
	}

}
