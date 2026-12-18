/* ListModels.java

{{IS_NOTE
	Purpose:
		
	Description:
		
	History:
		Aug 25, 2010 4:37:32 PM , Created by jumperchen
}}IS_NOTE

Copyright (C) 2010 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.zkoss.lang.Objects;
import org.zkoss.zul.event.ListDataListener;
import org.zkoss.zul.ext.Selectable;
import org.zkoss.zul.ext.SelectionControl;

/**
 * Utilities for {@link ListModel}: the matching comparators for
 * {@link ListSubModel#getSubModel}, and {@link #toListSubModel}, which wraps
 * any model so that a {@link Combobox} or an EE {@code Chosenbox} that uses it shows
 * only the elements that match the text the user typed.
 * <pre>{@code
 * combobox.setModel(ListModels.toListSubModel(new ListModelList<>(names)));
 * }</pre>
 *
 * <p>Each comparator returns 0 if the element matches the typed text and 1
 * otherwise, so it is a match test, not an ordering. It converts the typed
 * text and the element with {@link Objects#toString(Object)}; a null or
 * empty typed text matches nothing.
 *
 * @author jumperchen
 * @since 5.0.4
 */
public class ListModels {

	private ListModels() {
	}

	/**
	 * Matches an element whose string form starts with the typed text,
	 * case-sensitively. A null element matches nothing.
	 */
	public static final Comparator STRING_COMPARATOR = new Comparator() {
		public int compare(Object key, Object value) {
			String idx = Objects.toString(key);
			return idx != null && value != null && idx.length() > 0 && Objects.toString(value).startsWith(idx) ? 0 : 1;
		}
	};

	/**
	 * Matches an element whose string form contains the typed text,
	 * case-sensitively. A null element matches nothing.
	 * @since 10.3.0
	 */
	public static final Comparator STRING_CONTAINS_COMPARATOR = new Comparator() {
		public int compare(Object key, Object value) {
			String idx = Objects.toString(key);
			return idx != null && value != null && idx.length() > 0 && Objects.toString(value).contains(idx) ? 0 : 1;
		}
	};

	/**
	 * Matches a {@link Map.Entry}, the element of a {@link ListModelMap},
	 * whose value's string form starts with the typed text, case-sensitively.
	 * A null element matches nothing. For a non-empty typed text, an element
	 * that is not a {@link Map.Entry} throws {@link ClassCastException}, and
	 * an entry with a null value throws {@link NullPointerException}.
	 */
	public static final Comparator MAP_COMPARATOR = new Comparator() {
		public int compare(Object key, Object value) {
			String idx = Objects.toString(key);
			return idx != null && value != null && idx.length() > 0
					&& Objects.toString(((Map.Entry) value).getValue()).startsWith(idx) ? 0 : 1;
		}
	};

	/**
	 * Matches a {@link Map.Entry}, the element of a {@link ListModelMap},
	 * whose value's string form contains the typed text, case-sensitively.
	 * It treats elements the same way as {@link #MAP_COMPARATOR}.
	 * @since 10.3.0
	 */
	public static final Comparator MAP_CONTAINS_COMPARATOR = new Comparator() {
		public int compare(Object key, Object value) {
			String idx = Objects.toString(key);
			return idx != null && value != null && idx.length() > 0
					&& Objects.toString(((Map.Entry) value).getValue()).contains(idx) ? 0 : 1;
		}
	};

	/**
	 * Returns a model that wraps the given one and implements
	 * {@link ListSubModel}. The wrapper reads the elements and the selection from
	 * {@code model} and adds and removes its listeners on it; its
	 * {@code getListDataListeners} returns an empty list. {@code model} must implement
	 * {@link Selectable}: its selection methods, except
	 * {@code setSelectionControl} and {@code getSelectionControl} (which do
	 * nothing and return null), and {@code getSubModel} throw
	 * {@link ClassCastException} otherwise.
	 *
	 * <p>{@code getSubModel(value, n)} returns a new {@link ListModelList} of
	 * the matching elements, in order, with the {@link Selectable#isMultiple}
	 * of {@code model} and the selected ones among them selected. A null or
	 * empty value matches every element, without the comparator. The number
	 * of matches is {@code n}, or the given {@code nRows} if {@code n} is
	 * negative; the search stops after a match brings it to zero or below,
	 * so a limit of zero or less still returns the first match.
	 * @param <T> the class of the elements
	 * @param model the model to wrap
	 * @param comparator the match test: it gets the typed text first and an
	 * element second, and returns 0 if the element matches
	 * @param nRows the number of matches when the caller passes a negative
	 * one
	 * @return the wrapping model
	 */
	public static <T> ListModel<T> toListSubModel(ListModel<T> model, Comparator<T> comparator, int nRows) {
		return new SubModel<T>(model, comparator, nRows);
	}

	/**
	 * Returns a model that wraps the given one and implements
	 * {@link ListSubModel}, as {@link #toListSubModel(ListModel, Comparator, int)}
	 * does, except that a null or empty value returns the first
	 * {@code initRenderCount} elements when {@code initRenderCount} is
	 * positive, such as the options an EE {@code Chosenbox} shows before the user
	 * types.
	 * @param <T> the class of the elements
	 * @param model the model to wrap
	 * @param comparator the match test: it gets the typed text first and an
	 * element second, and returns 0 if the element matches
	 * @param nRows the number of matches when the caller passes a negative
	 * one
	 * @param initRenderCount the number of elements returned for an empty
	 * value; 0 or less to use the usual limit
	 * @return the wrapping model
	 * @since 10.3.0
	 */
	public static <T> ListModel<T> toListSubModel(ListModel<T> model, Comparator<T> comparator, int nRows, int initRenderCount) {
		return new SubModel<T>(model, comparator, nRows, initRenderCount);
	}

	/**
	 * Returns {@link #toListSubModel(ListModel, Comparator, int, int)} with
	 * {@link #MAP_COMPARATOR} for a {@link ListModelMap},
	 * {@link #STRING_COMPARATOR} for any other model, and 15 matches.
	 * @param <T> the class of the elements
	 * @param model the model to wrap
	 * @param initRenderCount the number of elements returned for an empty
	 * value; 0 or less to use the usual limit
	 * @return the wrapping model
	 * @see #toListSubModel(ListModel, Comparator, int, int)
	 * @since 10.3.0
	 */
	public static <T> ListModel<T> toListSubModel(ListModel<T> model, int initRenderCount) {
		return new SubModel<T>(model, (model instanceof ListModelMap) ? MAP_COMPARATOR : STRING_COMPARATOR, 15, initRenderCount);
	}

	/**
	 * Returns {@link #toListSubModel(ListModel, Comparator, int)} with
	 * {@link #MAP_COMPARATOR} for a {@link ListModelMap},
	 * {@link #STRING_COMPARATOR} for any other model, and 15 matches.
	 * @param <T> the class of the elements
	 * @param model the model to wrap
	 * @return the wrapping model
	 * @see #toListSubModel(ListModel, Comparator, int)
	 */
	@SuppressWarnings("unchecked")
	public static <T> ListModel<T> toListSubModel(ListModel<T> model) {
		return new SubModel<T>(model, (model instanceof ListModelMap) ? MAP_COMPARATOR : STRING_COMPARATOR, 15);
	}

	/**
	 * Returns the maximal number of matched items the given model returns for a
	 * search: the {@code nRows} of a sub model created by {@link #toListSubModel},
	 * or {@link SimpleListModel#getMaxNumberInSubModel} of a {@link SimpleListModel}.
	 * Returns -1 for any other model.
	 * @param model the model to inspect
	 * @return the maximal number of matches, or -1 for any other model
	 * @since 11.0.0
	 */
	public static int getSubModelRows(ListModel<?> model) {
		if (model instanceof SubModel)
			return ((SubModel<?>) model)._nRows;
		if (model instanceof SimpleListModel)
			return ((SimpleListModel<?>) model).getMaxNumberInSubModel(-1);
		return -1;
	}

	private static class SubModel<E> implements ListModel<E>, ListSubModel<E>, Selectable<E>, java.io.Serializable {
		private final ListModel<E> _model;

		private final Comparator<E> _comparator;

		private final int _nRows;
		private final int _initRenderRows;

		public void setSelectionControl(SelectionControl ctrl) {
			if (_model instanceof Selectable)
				((Selectable) _model).setSelectionControl(ctrl);
		}

		public SelectionControl getSelectionControl() {
			if (_model instanceof Selectable)
				return ((Selectable) _model).getSelectionControl();
			return null;
		}

		private SubModel(ListModel<E> model, Comparator<E> comparator, int nRows) {
			this(model, comparator, nRows, 0);
		}

		private SubModel(ListModel<E> model, Comparator<E> comparator, int nRows, int initRenderRows) {
			_model = model;
			_comparator = comparator;
			_nRows = nRows;
			_initRenderRows = initRenderRows;
		}

		/**
		 * Returns a new {@link ListModelList} of the matching elements; see
		 * {@link ListModels#toListSubModel(ListModel, Comparator, int)}.
		 *
		 * @param value the typed text; null or empty matches every element
		 * @param nRows the maximum number of matches; negative for the
		 * wrapper's default
		 */
		@SuppressWarnings("unchecked")
		public ListModel<E> getSubModel(Object value, int nRows) {
			final List<E> data = new LinkedList<E>();
			final Set<E> selection = new LinkedHashSet<E>();
			boolean isValueEmpty = value == null || (value instanceof String && ((String) value).isEmpty());
			nRows = (isValueEmpty && _initRenderRows > 0) ? _initRenderRows : nRows < 0 ? _nRows : nRows;
			for (int i = 0, j = _model.getSize(); i < j; i++) {
				E o = _model.getElementAt(i);
				int match = isValueEmpty ? 0 : ((Comparator) _comparator).compare(value, o);
				if (match == 0) {
					data.add(o);
					if (_model instanceof Selectable && ((Selectable<?>) _model).isSelected(o)) {
						selection.add(o);
					}
					if (--nRows <= 0)
						break;
				}
			}
			final Selectable<E> subm = new ListModelList<E>(data, true);
			// may multiple selected item in subModel, sync the multiple state
			subm.setMultiple(((Selectable) _model).isMultiple());
			subm.setSelection(selection);
			return (ListModel<E>) subm;
		}

		public E getElementAt(int index) {
			return _model.getElementAt(index);
		}

		public int getSize() {
			return _model.getSize();
		}

		public void addListDataListener(ListDataListener l) {
			_model.addListDataListener(l);
		}

		public void removeListDataListener(ListDataListener l) {
			_model.removeListDataListener(l);
		}

		@SuppressWarnings("unchecked")
		private Selectable<E> getSelectModel() {
			return (Selectable<E>) _model;
		}

		public Set<E> getSelection() {
			return getSelectModel().getSelection();
		}

		public void setSelection(Collection<? extends E> selection) {
			getSelectModel().setSelection(selection);
		}

		public boolean isSelected(Object obj) {
			return getSelectModel().isSelected(obj);
		}

		public boolean isSelectionEmpty() {
			return getSelectModel().isSelectionEmpty();
		}

		public boolean addToSelection(E obj) {
			return getSelectModel().addToSelection(obj);
		}

		public boolean removeFromSelection(Object obj) {
			return getSelectModel().removeFromSelection(obj);
		}

		public void clearSelection() {
			getSelectModel().clearSelection();

		}

		public void setMultiple(boolean multiple) {
			getSelectModel().setMultiple(multiple);

		}

		public boolean isMultiple() {
			return getSelectModel().isMultiple();
		}
	}
}
