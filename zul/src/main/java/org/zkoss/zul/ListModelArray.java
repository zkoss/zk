/* ListModelArray.java

	Purpose:
		
	Description:
		
	History:
		Mon Feb 26 17:02:14     2007, Created by henrichen

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import org.zkoss.lang.Objects;
import org.zkoss.util.ArraysX;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zul.event.ListDataEvent;
import org.zkoss.zul.ext.Selectable;
import org.zkoss.zul.ext.Sortable;

/**
 * A {@link ListModel} on top of an array, of fixed size. Changing an element
 * with {@link #set} fires a {@link ListDataEvent#CONTENTS_CHANGED} event, so
 * the components that use the model, such as {@link Listbox} and
 * {@link Grid}, update themselves. To add or remove elements, use
 * {@link ListModelList}.
 *
 * <p>It keeps the selection ({@link Selectable}, since 6.0.0) and supports
 * sorting ({@link Sortable}); the selection keeps the same elements after
 * sorting. Changing the array returned by {@link #getInnerArray} fires no
 * event.
 * 
 * @author Henri Chen
 * @see ListModel
 * @see ListModelList
 * @see ListModelMap
 */
public class ListModelArray<E> extends AbstractListModel<E> implements Sortable<E>, java.io.Serializable {
	private static final long serialVersionUID = 20070226L;

	/** The array that holds the elements; see {@link #getInnerArray}. */
	protected Object[] _array;

	private Comparator<E> _sorting;

	private boolean _sortDir;

	/**
	 * Creates a model on top of the given array, or of a copy of it.
	 *
	 * @param array the elements
	 * @param live true to use {@code array} directly, so {@link #set} and
	 * sorting change it; false to copy it. With {@code live} true, change the
	 * elements through this model only: changing {@code array} directly fires
	 * no event, so the components that use the model are not updated.
	 * @since 2.4.0
	 */
	public ListModelArray(E[] array, boolean live) {
		_array = live ? array : ArraysX.duplicate(array);
	}

	/**
	 * Creates a model with a copy of the given array. To use the array
	 * without copying it, use {@link #ListModelArray(Object[], boolean)} with
	 * {@code live} true.
	 * @param array the elements
	 */
	public ListModelArray(E[] array) {
		_array = ArraysX.duplicate(array);
	}

	/**
	 * Creates a model of the given size, with every element null.
	 * @param size the number of elements
	 * @throws NegativeArraySizeException if {@code size} is negative
	 */
	public ListModelArray(int size) {
		_array = new Object[size];
	}

	/**
	 * Creates a model with a copy of the elements of the given list.
	 * @param list the elements
	 * @throws NullPointerException if {@code list} is null
	 * @since 2.4.1
	 */
	public ListModelArray(List<? extends E> list) {
		_array = list.toArray(new Object[list.size()]);
	}

	/** Returns the element at the given index; the same as
	 * {@link #getElementAt}.
	 * @param index the index of the element
	 * @return the element at the index
	 * @throws ArrayIndexOutOfBoundsException if the index is out of range
	 */
	public E get(int index) {
		return getElementAt(index);
	}

	/** Replaces the element at the given index and fires a
	 * {@link ListDataEvent#CONTENTS_CHANGED} event. The replaced element is
	 * not removed from the selection.
	 * @param index the index of the element
	 * @param value the new element
	 * @throws ArrayIndexOutOfBoundsException if the index is out of range
	 */
	public void set(int index, E value) {
		_array[index] = value;
		fireEvent(ListDataEvent.CONTENTS_CHANGED, index, index);
	}

	/**
	 * Returns the array that holds the elements: the array given with
	 * {@code live} true, or the one this model created. Changing it directly
	 * fires no event, so the components that use this model are not updated.
	 * @return the array that holds the elements
	 * @since 2.4.0
	 */
	public Object[] getInnerArray() {
		return _array;
	}

	/** Returns the index of the first element equal to the given one, or -1
	 * if there is none.
	 * @param elm the element to look for; may be null
	 * @return the index of the element, or -1 if there is none
	 */
	public int indexOf(Object elm) {
		for (int j = 0; j < _array.length; ++j) {
			if (Objects.equals(elm, _array[j])) {
				return j;
			}
		}
		return -1;
	}

	/**
	 * Fires a {@link ListDataEvent#CONTENTS_CHANGED} event for the given
	 * element, so the components render it again after its content changed.
	 * Only the first occurrence, found with {@link #indexOf}, is notified.
	 * @param element the changed element
	 * @return true if the element is in this model; false if it is not, and
	 * no event is fired
	 * @since 8.0.0
	 */
	public boolean notifyChange(E element) {
		int i = indexOf(element);
		if (i >= 0) {
			fireEvent(ListDataEvent.CONTENTS_CHANGED, i, i);
			return true;
		}
		return false;
	}

	public int getSize() {
		return _array.length;
	}

	@SuppressWarnings("unchecked")
	public E getElementAt(int j) {
		return (E) _array[j];
	}

	/** Sorts the elements with the given comparator and fires a
	 * {@link ListDataEvent#STRUCTURE_CHANGED} event. The selection keeps the
	 * same elements.
	 *
	 * @param cmpr the comparator that decides the order
	 * @param ascending kept for {@link #getSortDirection}; the order comes
	 * from {@code cmpr}
	 */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public void sort(Comparator<E> cmpr, final boolean ascending) {
		_sorting = cmpr;
		_sortDir = ascending;
		Arrays.sort(_array, (Comparator) cmpr);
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

	/** Returns whether the given object is a {@code ListModelArray} with
	 * equal elements in the same order. The selection is not compared.
	 */
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o instanceof ListModelArray) {
			return Arrays.equals(_array, ((ListModelArray<?>) o)._array);
		}
		return false;
	}

	public int hashCode() {
		return Arrays.hashCode(_array);
	}

	public String toString() {
		return Objects.toString(_array);
	}

	/** Returns a copy of this model, as {@link AbstractListModel#clone} does,
	 * with a copy of the array.
	 * This class does not implement {@link Cloneable}, so it throws
	 * {@link InternalError} unless a subclass implements it.
	 */
	@SuppressWarnings("unchecked")
	public Object clone() {
		ListModelArray<E> clone = (ListModelArray<E>) super.clone();
		if (_array != null)
			clone._array = ArraysX.duplicate(_array);
		return clone;
	}

	/** Fires the {@link ListDataEvent#SELECTION_CHANGED} event with the index
	 * of the first occurrence of {@code e} as index0, or -1 if it is not in
	 * the array.
	 */
	protected void fireSelectionEvent(E e) {
		fireEvent(ListDataEvent.SELECTION_CHANGED, indexOf(e), -1);
	}
}
