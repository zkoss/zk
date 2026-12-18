/* TreeSelectedItemConverter.java

	Purpose:
		
	Description:
		
	History:
		Aug 17, 2011 6:10:20 PM, Created by henrichen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/

package org.zkoss.bind.converter.sys;

import java.util.Iterator;

import org.zkoss.bind.BindContext;
import org.zkoss.bind.Converter;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zul.Tree;
import org.zkoss.zul.TreeModel;
import org.zkoss.zul.Treeitem;
import org.zkoss.zul.ext.TreeSelectableModel;

/**
 * Convert tree selected treeitem to bean and vice versa.
 * The bean value is the model element (with a model) or the value of the treeitem
 * (without a model).
 * @author henrichen
 * @author dennis
 * @since 6.0.0
 */
public class TreeSelectedItemConverter implements Converter, java.io.Serializable {
	private static final long serialVersionUID = 201109261823L;

	/**
	 * Selects the treeitem of the bean value.
	 * A tree model must be a {@link TreeSelectableModel}, and its selection is
	 * cleared first. A non-null {@code val} with a model is then selected by its path in
	 * the model and {@link #IGNORED_VALUE} is returned. If there is no model, or the
	 * model has no path for {@code val}, the first rendered {@link Treeitem} whose value
	 * equals {@code val} is returned. If nothing is selected, the result is
	 * {@link #IGNORED_VALUE} with a model, otherwise null.
	 * @param val the bean value
	 * @param comp the {@link Tree}
	 * @param ctx the bind context
	 * @return the treeitem to select, null, or {@link #IGNORED_VALUE}
	 * @throws UiException if the model is not a {@link TreeSelectableModel}
	 */
	public Object coerceToUi(Object val, Component comp, BindContext ctx) {
		Tree tree = (Tree) comp;
		final TreeModel<Object> model = tree.getModel();

		if (model != null && !(model instanceof TreeSelectableModel)) {
			//model has to implement TreeSelectableModel if binding to selectedItem
			throw new UiException("model doesn't implement TreeSelectableModel");
		}
		final TreeSelectableModel smodel = (TreeSelectableModel) model;
		if (smodel != null && !smodel.isSelectionEmpty()) {
			smodel.clearSelection();
		}

		if (val != null) {
			if (model != null) {
				int[] path = model.getPath(val);
				if (path != null && smodel != null) {
					smodel.addSelectionPath(path);
					return IGNORED_VALUE;
				}
				//what if a model is not a tree selection model, there has same issue if a treeitem is not rendered yet as zk-766
			}
			//if user want better performance, he should get the selection from model directly
			for (final Iterator<?> it = tree.getItems().iterator(); it.hasNext();) {
				final Treeitem ti = (Treeitem) it.next();
				Object bean = ti.getValue();
				if (val.equals(bean)) {
					return ti;
				}
			}
		}

		if (smodel != null) {
			if (smodel.getSelectionCount() > 0)
				smodel.clearSelection();
			return IGNORED_VALUE;
		}
		return null;
	}

	/**
	 * Returns the bean value of the selected treeitem.
	 * With a model, it is the element at the selection path of the model, or null if
	 * there is none. Without a model, it is the value of {@code val}.
	 * @param val the selected {@link Treeitem}
	 * @param comp the {@link Tree}
	 * @param ctx the bind context
	 * @return the bean value, or null if {@code val} is null
	 * @throws UiException if {@code val} is not null and the model is not a
	 * {@link TreeSelectableModel}
	 */
	public Object coerceToBean(Object val, Component comp, BindContext ctx) {
		if (val != null) {
			final Tree tree = (Tree) comp;
			final TreeModel<?> model = tree.getModel();
			if (model != null && !(model instanceof TreeSelectableModel)) {
				throw new UiException("model doesn't implement TreeSelectableModel");
			}
			if (model != null) {
				int[] path = ((TreeSelectableModel) model).getSelectionPath();
				if (path == null)
					return null;
				return model.getChild(path);
			} else {
				return ((Treeitem) val).getValue();
			}
		}
		return null;
	}
}
