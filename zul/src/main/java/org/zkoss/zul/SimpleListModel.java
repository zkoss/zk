/* SimpleListModel.java

	Purpose:
		
	Description:
		
	History:
		Thu Aug 18 15:40:14     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

import org.zkoss.lang.Objects;
import org.zkoss.util.ArraysX;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zul.event.ListDataEvent;
import org.zkoss.zul.ext.Sortable;

/**
 * A read-only {@link ListModel} on top of an array. It offers no method to
 * change the elements and fires no event when the array changes; for data
 * that changes, use {@link ListModelList} or {@link ListModelArray}. A
 * {@link List} given to the constructor is copied into an array.
 *
 * <p>It supports sorting ({@link Sortable}) and keeps the selection
 * ({@link org.zkoss.zul.ext.Selectable}).
 *
 * <p>It also implements {@link ListSubModel} (since 3.0.2): a
 * {@link Combobox} that uses it shows only the elements whose string form
 * starts with the text the user typed, at most 15 by default; see
 * {@link #getSubModel}.
 * <pre>{@code
 * combobox.setModel(new SimpleListModel<>(new String[] {"Apple", "Apricot", "Banana"}));
 * }</pre>
 * 
 * @author tomyeh
 * @see ListModelArray
 * @see ListModelSet
 * @see ListModelList
 * @see ListModelMap
 * @see ListSubModel (since 3.0.2)
 */
public class SimpleListModel<E> extends AbstractListModel<E>
		implements Sortable<E>, ListSubModel<E>, java.io.Serializable {
	private static final long serialVersionUID = 20060707L;

	private Object[] _data;

	private Comparator<E> _sorting;

	private boolean _sortDir;

	/** Creates a model on top of the given array, or of a copy of it.
	 *
	 * @param data the elements
	 * @param live true to use {@code data} directly, so sorting reorders it;
	 * false to copy it. With {@code live} true, do not change {@code data}
	 * afterwards: no event is fired, so the components that use the model
	 * are not updated.
	 * @throws NullPointerException if {@code live} is false and {@code data}
	 * is null
	 * @since 2.4.1
	 */
	public SimpleListModel(E[] data, boolean live) {
		_data = live ? data : ArraysX.duplicate(data);
	}

	/** Creates a model with a copy of the given array. To use the array
	 * without copying it, use {@link #SimpleListModel(Object[], boolean)} with
	 * {@code live} true.
	 * @param data the elements
	 * @throws NullPointerException if {@code data} is null
	 */
	public SimpleListModel(E[] data) {
		this(data, false);
	}

	/** Creates a model with the elements of the given list, copied into an
	 * array; for a large list, {@link ListModelList} avoids the copy.
	 * @param data the elements
	 * @throws NullPointerException if {@code data} is null
	 * @since 2.4.1
	 */
	public SimpleListModel(List<? extends E> data) {
		_data = data.toArray();
	}

	public int getSize() {
		return _data.length;
	}

	/** {@inheritDoc}
	 * @throws ArrayIndexOutOfBoundsException if {@code j} is out of range
	 */
	@SuppressWarnings("unchecked")
	public E getElementAt(int j) {
		return (E) _data[j];
	}

	/** Sorts the elements with the given comparator and fires a
	 * {@link ListDataEvent#STRUCTURE_CHANGED} event. The selection keeps the
	 * same elements.
	 *
	 * @param cmpr the comparator that decides the order
	 * @param ascending kept for {@link #getSortDirection}; the order comes
	 * from {@code cmpr}
	 */
	@SuppressWarnings("unchecked")
	public void sort(Comparator<E> cmpr, final boolean ascending) {
		_sorting = cmpr;
		_sortDir = ascending;
		Arrays.sort(_data, (Comparator) cmpr);
		fireEvent(ListDataEvent.STRUCTURE_CHANGED, -1, -1);
	}

	/** Sorts again with the comparator and direction of the last
	 * {@link #sort(Comparator, boolean)}.
	 * @throws UiException if no comparator is set, that is,
	 * {@link #sort(Comparator, boolean)} was never called or was last called
	 * with null
	 */
	public void sort() {
		if (_sorting == null)
			throw new UiException("The sorting comparator is not assigned, please use sort(Comparator cmpr, final boolean ascending)");
		sort(_sorting, _sortDir);
	}

	/** Returns "ascending" or "descending" if {@code cmpr} equals the
	 * comparator of the last {@link #sort(Comparator, boolean)}, according to
	 * its {@code ascending} argument; otherwise "natural".
	 */
	public String getSortDirection(Comparator<E> cmpr) {
		if (Objects.equals(_sorting, cmpr))
			return _sortDir ? "ascending" : "descending";
		return "natural";
	}

	/**
	 * Returns a new {@code SimpleListModel} with the elements, in order, for
	 * which {@link #inSubModel} returns true, up to the number that
	 * {@link #getMaxNumberInSubModel} returns for {@code nRows}. The returned
	 * model has no selection and no listeners.
	 *
	 * <p>The search stops after a match brings the remaining count to zero
	 * or below, so an {@code nRows} of 0 still returns the first match.
	 *
	 * @param value the text the user typed; passed to {@link #inSubModel} as
	 * its key
	 * @param nRows the maximum number of matches; negative for the default of
	 * {@link #getMaxNumberInSubModel}
	 * @see #inSubModel
	 * @see #getMaxNumberInSubModel
	 * @since 3.0.2
	 */
	@SuppressWarnings("unchecked")
	public ListModel<E> getSubModel(Object value, int nRows) {
		final List<E> data = new LinkedList<E>();
		nRows = getMaxNumberInSubModel(nRows);
		for (int i = 0; i < _data.length; i++) {
			if (inSubModel(value, _data[i])) {
				data.add((E) _data[i]);
				if (--nRows <= 0)
					break;
			}
		}
		return new SimpleListModel<E>(data);
	}

	/** Returns the maximum number of matches in the model that
	 * {@link #getSubModel} returns. Override it to change the limit.
	 * <p>Default: 15 if {@code nRows} is negative, otherwise {@code nRows}.
	 * @param nRows the {@code nRows} argument of {@link #getSubModel}
	 * @return the maximum number of matches
	 * @since 5.0.4
	 */
	protected int getMaxNumberInSubModel(int nRows) {
		return nRows < 0 ? 15 : nRows;
	}

	/** Returns whether the given element belongs to the model that
	 * {@link #getSubModel} returns for the given key. Override it to match
	 * differently, such as ignoring case.
	 * <p>Default: true if the string form of {@code value} starts with the
	 * string form of {@code key}, case-sensitively; a null value counts as
	 * the empty string. A null or empty key matches nothing.
	 * @param key the text the user typed
	 * @param value an element of this model; may be null
	 * @return true if the element belongs to the returned model
	 * @see #getSubModel
	 * @since 5.0.4
	 */
	protected boolean inSubModel(Object key, Object value) {
		String idx = Optional.ofNullable(key).orElse("").toString();
		return !idx.isEmpty() && Optional.ofNullable(value).orElse("").toString().startsWith(idx);
	}

	/** Returns a copy of this model, as {@link AbstractListModel#clone} does,
	 * with a copy of the array.
	 * This class does not implement {@link Cloneable}, so it throws
	 * {@link InternalError} unless a subclass implements it.
	 */
	@SuppressWarnings("unchecked")
	public Object clone() {
		SimpleListModel clone = (SimpleListModel) super.clone();
		if (_data != null)
			clone._data = ArraysX.duplicate(_data);
		return clone;
	}

	/** Fires the {@link ListDataEvent#SELECTION_CHANGED} event with the index
	 * of the first occurrence of {@code e} as index0. If {@code e} is not in
	 * the array, index0 is the last index, or -1 if the model is empty.
	 */
	protected void fireSelectionEvent(E e) {
		int index = -1;
		for (int j = 0; j < _data.length; ++j) {
			index++;
			if (Objects.equals(e, _data[j])) {
				break;
			}
		}
		fireEvent(ListDataEvent.SELECTION_CHANGED, index, -1);
	}
}
