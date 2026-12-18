/* ListModelList.java

{{IS_NOTE
	Purpose:
		
	Description:
		
	History:
		Thu Nov 23 17:43:13     2006, Created by Henri Chen
}}IS_NOTE

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Set;

import org.zkoss.lang.Objects;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zul.event.ListDataEvent;
import org.zkoss.zul.ext.Sortable;

/**
 * A {@link ListModel} that is also a {@link List}: changing it through the
 * {@code List} methods fires the matching {@link ListDataEvent}, so the
 * components that use it, such as {@link Listbox}, {@link Grid} and
 * {@link Combobox}, update themselves. It also keeps the selection
 * ({@link org.zkoss.zul.ext.Selectable}) and supports sorting
 * ({@link Sortable}).
 *
 * <pre>{@code
 * ListModelList<String> model = new ListModelList<>(List.of("Apple", "Orange"));
 * listbox.setModel(model);
 * model.add("Banana");             // INTERVAL_ADDED: a new item is shown
 * model.set(0, "Apricot");         // CONTENTS_CHANGED: the first item is rendered again
 * model.addToSelection("Banana");  // the item of "Banana" is selected
 * }</pre>
 *
 * <p>Removing an element also removes it from the selection. Changing the
 * list returned by {@link #getInnerList} fires no event.
 *
 * @author Henri Chen
 * @see ListModel
 * @see ListModelList
 * @see ListModelMap
 */
public class ListModelList<E> extends AbstractListModel<E> implements Sortable<E>, List<E>, java.io.Serializable {
	private static final long serialVersionUID = 20120206122641L;

	/** The list that holds the elements; see {@link #getInnerList}. */
	protected List<E> _list;

	private Comparator<E> _sorting;

	private boolean _sortDir;

	/**
	 * Creates a model on top of the given list, or of a copy of it.
	 *
	 * @param list the list of elements
	 * @param live true to use {@code list} directly, so changes made through
	 * this model change {@code list}; false to copy it into a new
	 * {@link ArrayList}. With {@code live} true, change the elements through
	 * this model only: changing {@code list} directly fires no event, so the
	 * components that use the model are not updated.
	 * @throws NullPointerException if {@code list} is null and {@code live}
	 * is false
	 * @since 2.4.0
	 */
	public ListModelList(List<E> list, boolean live) {
		_list = live ? list : new ArrayList<E>(list);
	}

	/**
	 * Creates an empty model backed by a new {@link ArrayList}.
	 */
	public ListModelList() {
		_list = new ArrayList<E>();
	}

	/**
	 * Creates a model with a copy of the given collection, in its iteration
	 * order. To use a list without copying it, use
	 * {@link #ListModelList(List, boolean)} with {@code live} true.
	 * @param c the elements
	 * @throws NullPointerException if {@code c} is null
	 */
	public ListModelList(Collection<? extends E> c) {
		_list = new ArrayList<E>(c);
	}

	/**
	 * Creates a model with a copy of the given array; changing the array later
	 * does not change the model.
	 * @param array the elements
	 * @throws NullPointerException if {@code array} is null
	 * @since 2.4.1
	 */
	public ListModelList(E[] array) {
		_list = new ArrayList<E>(array.length);
		for (int j = 0; j < array.length; ++j)
			_list.add(array[j]);
	}

	/**
	 * Creates an empty model backed by a new {@link ArrayList} of the given
	 * initial capacity.
	 * @param initialCapacity the initial capacity of the list
	 * @throws IllegalArgumentException if {@code initialCapacity} is negative
	 */
	public ListModelList(int initialCapacity) {
		_list = new ArrayList<E>(initialCapacity);
	}

	/**
	 * Removes the elements from {@code fromIndex} (inclusive) to
	 * {@code toIndex} (exclusive), stopping at the end of the list. It does
	 * nothing if the indexes are equal or {@code fromIndex} is the size of
	 * the list. Otherwise it fires one {@link ListDataEvent#INTERVAL_REMOVED}
	 * event for the removed range, then removes the removed elements from the
	 * selection.
	 * @param fromIndex the index of the first element to remove
	 * @param toIndex the index after the last element to remove
	 * @throws UiException if {@code fromIndex} is greater than {@code toIndex}
	 * @throws IndexOutOfBoundsException if {@code fromIndex} is negative or
	 * greater than the size of the list
	 */
	public void removeRange(int fromIndex, int toIndex) {
		if (fromIndex > toIndex) {
			throw new UiException(
					"fromIndex must less than toIndex: fromIndex: " + fromIndex + ", toIndex: " + toIndex);
		}
		if (fromIndex == toIndex) {
			return;
		}
		int sz = _list.size();
		if (sz == fromIndex) {
			return;
		}
		int index = fromIndex;
		//B70-ZK-2447 : IndexOutOfBound exception occurs when using ListModelList.removeRange(0, size) with all items selected
		Set<E> removedObjs = new HashSet<E>();
		for (final Iterator<E> it = _list.listIterator(fromIndex); it.hasNext() && index < toIndex; ++index) {
			final E obj = it.next();
			removedObjs.add(obj);
			it.remove();
		}
		fireEvent(ListDataEvent.INTERVAL_REMOVED, fromIndex, index - 1);
		for (E obj : removedObjs)
			removeFromSelection(obj);
	}

	/**
	 * Returns the list that holds the elements: the list given to
	 * {@link #ListModelList(List, boolean)} with {@code live} true, or the
	 * list this model created. Changing it directly fires no event, so the
	 * components that use this model are not updated.
	 * @return the list that holds the elements
	 */
	public List<E> getInnerList() {
		return _list;
	}

	public int getSize() {
		return _list.size();
	}

	public E getElementAt(int j) {
		return _list.get(j);
	}

	/** {@inheritDoc}
	 * <p>It fires a {@link ListDataEvent#INTERVAL_ADDED} event for the added
	 * element.
	 */
	public void add(int index, E element) {
		_list.add(index, element);
		fireEvent(ListDataEvent.INTERVAL_ADDED, index, index);
	}
	
	/** {@inheritDoc}
	 * <p>It fires a {@link ListDataEvent#INTERVAL_ADDED} event for the added
	 * element.
	 */
	public boolean add(E o) {
		int i1 = _list.size();
		boolean ret = _list.add(o);
		fireEvent(ListDataEvent.INTERVAL_ADDED, i1, i1);
		return ret;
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
		int i = _list.indexOf(element);
		if (i >= 0) {
			fireEvent(ListDataEvent.CONTENTS_CHANGED, i, i);
			return true;
		}
		return false;
	}

	/** {@inheritDoc}
	 * <p>It fires one {@link ListDataEvent#INTERVAL_ADDED} event for the added
	 * elements. It does nothing and returns false if {@code c} is empty.
	 */
	public boolean addAll(Collection<? extends E> c) {
		int sz = c.size();
		if (sz <= 0) {
			return false;
		}
		int i1 = _list.size();
		int i2 = i1 + sz - 1;
		boolean ret = _list.addAll(c);
		fireEvent(ListDataEvent.INTERVAL_ADDED, i1, i2);
		return ret;
	}

	/** {@inheritDoc}
	 * <p>It fires one {@link ListDataEvent#INTERVAL_ADDED} event for the added
	 * elements. It does nothing and returns false if {@code c} is empty.
	 */
	public boolean addAll(int index, Collection<? extends E> c) {
		int sz = c.size();
		if (sz <= 0) {
			return false;
		}
		int i2 = index + sz - 1;
		boolean ret = _list.addAll(index, c);
		fireEvent(ListDataEvent.INTERVAL_ADDED, index, i2);
		return ret;
	}

	/** {@inheritDoc}
	 * <p>If the list is not empty, it clears the selection, then fires a
	 * {@link ListDataEvent#INTERVAL_REMOVED} event for all elements.
	 */
	public void clear() {
		int i2 = _list.size() - 1;
		if (i2 < 0) {
			return;
		}
		clearSelection();
		_list.clear();
		fireEvent(ListDataEvent.INTERVAL_REMOVED, 0, i2);
	}

	public boolean contains(Object elem) {
		boolean ret = _list.contains(elem);
		return ret;
	}

	public boolean containsAll(Collection<?> c) {
		return _list.containsAll(c);
	}

	/** Returns whether the given object is a list with the same elements in
	 * the same order, as {@link List#equals} defines. The selection is not
	 * compared.
	 */
	public boolean equals(Object o) {
		if (this == o)
			return true;
		return _list.equals(o instanceof ListModelList<?> ? ((ListModelList<?>) o)._list : o);
	}

	public E get(int index) {
		return _list.get(index);
	}

	public int hashCode() {
		return _list.hashCode();
	}

	public String toString() {
		return _list.toString();
	}

	public int indexOf(Object elem) {
		return _list.indexOf(elem);
	}

	public boolean isEmpty() {
		return _list.isEmpty();
	}

	/** {@inheritDoc}
	 * <p>The iterator's {@code remove} removes the element from the selection
	 * and fires a {@link ListDataEvent#INTERVAL_REMOVED} event.
	 */
	public Iterator<E> iterator() {
		return new Iterator<E>() {
			private Iterator<E> _it = _list.iterator();
			private E _current = null;
			private int _nextIndex;

			public boolean hasNext() {
				return _it.hasNext();
			}

			public E next() {
				_current = _it.next();
				++_nextIndex;
				return _current;
			}

			public void remove() {
				removeFromSelection(_current);
				_it.remove();
				--_nextIndex;
				fireEvent(ListDataEvent.INTERVAL_REMOVED, _nextIndex, _nextIndex);
			}
		};
	}

	public int lastIndexOf(Object elem) {
		return _list.lastIndexOf(elem);
	}

	public ListIterator<E> listIterator() {
		return listIterator(0);
	}

	/** {@inheritDoc}
	 * <p>The iterator fires the matching event for {@code add}
	 * ({@link ListDataEvent#INTERVAL_ADDED}), {@code remove}
	 * ({@link ListDataEvent#INTERVAL_REMOVED}, after removing the element from
	 * the selection) and {@code set} ({@link ListDataEvent#CONTENTS_CHANGED}).
	 */
	public ListIterator<E> listIterator(final int index) {
		return new ListIterator<E>() {
			private ListIterator<E> _it = _list.listIterator(index);
			private E _current = null;

			public boolean hasNext() {
				return _it.hasNext();
			}

			public E next() {
				_current = _it.next();
				return _current;
			}

			public void remove() {
				removeFromSelection(_current);
				_it.remove();
				final int index = _it.nextIndex();
				fireEvent(ListDataEvent.INTERVAL_REMOVED, index, index);
			}

			public void add(E arg0) {
				final int index = _it.nextIndex();
				_it.add(arg0);
				fireEvent(ListDataEvent.INTERVAL_ADDED, index, index);
			}

			public boolean hasPrevious() {
				return _it.hasPrevious();
			}

			public int nextIndex() {
				return _it.nextIndex();
			}

			public E previous() {
				_current = _it.previous();
				return _current;
			}

			public int previousIndex() {
				return _it.previousIndex();
			}

			public void set(E arg0) {
				_it.set(arg0);
				final int index = _it.nextIndex() - 1;
				fireEvent(ListDataEvent.CONTENTS_CHANGED, index, index);
			}
		};
	}

	/** {@inheritDoc}
	 * <p>It removes the element from the selection, then fires a
	 * {@link ListDataEvent#INTERVAL_REMOVED} event.
	 */
	public E remove(int index) {
		E ret = _list.get(index);
		removeFromSelection(ret);
		//Bug ZK-1428: should remove the object after removeFromSelection
		//since Listbox.doSelectionChanged will try to get the object again
		_list.remove(index);
		fireEvent(ListDataEvent.INTERVAL_REMOVED, index, index);
		return ret;
	}

	/** {@inheritDoc}
	 * <p>It removes the first occurrence as {@link #remove(int)} does.
	 */
	public boolean remove(Object o) {
		int index = indexOf(o);
		if (index >= 0) {
			remove(index);
			return true;
		}
		return false;
	}

	/** {@inheritDoc}
	 * <p>It fires a {@link ListDataEvent#INTERVAL_REMOVED} event for each run
	 * of consecutive removed elements, and removes them from the selection.
	 * If {@code c} is this model or its inner list, it clears the selection
	 * and the list as {@link #clear} does.
	 */
	public boolean removeAll(Collection<?> c) {
		if (_list == c || this == c) {
			clearSelection();
			clear();
			return true;
		}
		return removePartial(c, true);
	}

	/** {@inheritDoc}
	 * <p>It fires a {@link ListDataEvent#INTERVAL_REMOVED} event for each run
	 * of consecutive removed elements, and removes them from the selection.
	 * If {@code c} is this model or its inner list, it does nothing and
	 * returns false.
	 */
	public boolean retainAll(Collection<?> c) {
		if (_list == c || this == c) {
			return false;
		}
		return removePartial(c, false);
	}

	private boolean removePartial(Collection<?> c, boolean exclude) {
		boolean removed = false;
		int index = 0;
		int begin = -1;
		// B60-ZK-1126.zul
		// Remember the selections to be cleared
		List<E> selected = new ArrayList<E>();
		for (final Iterator<E> it = _list.iterator(); it.hasNext(); ++index) {
			E item = it.next();
			if (c.contains(item) == exclude) {
				if (begin < 0) {
					begin = index;
				}
				removed = true;
				it.remove();
				// B60-ZK-1126.zul
				// Removed item has been selected; remember and remove the selection later
				if (_selection.contains(item)) {
					selected.add(item);
				}
			} else {
				if (begin >= 0) {
					fireEvent(ListDataEvent.INTERVAL_REMOVED, begin, index - 1);
					index = begin; //this range removed, the index is reset to begin
					begin = -1;
				}
			}
		}
		// B60-ZK-1126.zul
		// Clear the selected items that were removed
		if (!selected.isEmpty()) {
			removeAllSelection(selected);
		}
		if (begin >= 0) {
			fireEvent(ListDataEvent.INTERVAL_REMOVED, begin, index - 1);
		}

		return removed;
	}

	/** {@inheritDoc}
	 * <p>It fires a {@link ListDataEvent#CONTENTS_CHANGED} event. The replaced
	 * element is not removed from the selection.
	 */
	public E set(int index, E element) {
		E ret = _list.set(index, element);
		fireEvent(ListDataEvent.CONTENTS_CHANGED, index, index);
		return ret;
	}

	public int size() {
		return _list.size();
	}

	/** {@inheritDoc}
	 * <p>It returns a new {@code ListModelList} on top of the sub-list, so
	 * changes through it change this model's elements. Its events go to the
	 * listeners of the returned model, not to those of this model, and its
	 * selection is separate.
	 */
	public List<E> subList(int fromIndex, int toIndex) {
		List<E> list = _list.subList(fromIndex, toIndex);
		//bug 2448987: sublist must be live
		return new ListModelList<E>(list, true);
	}

	public Object[] toArray() {
		return _list.toArray();
	}

	public <T> T[] toArray(T[] a) {
		return _list.toArray(a);
	}

	/** Sorts the elements with the given comparator and fires a
	 * {@link ListDataEvent#STRUCTURE_CHANGED} event. The selection keeps the
	 * same elements.
	 *
	 * @param cmpr the comparator that decides the order
	 * @param ascending kept for {@link #getSortDirection}; the order comes
	 * from {@code cmpr}
	 */
	public void sort(Comparator<E> cmpr, final boolean ascending) {
		_sorting = cmpr;
		_sortDir = ascending;
		Collections.sort(_list, cmpr);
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

	/** Returns a copy of this model, as {@link AbstractListModel#clone} does,
	 * with a copy of the elements in a new {@link ArrayList}.
	 * This class does not implement {@link Cloneable}, so it throws
	 * {@link InternalError} unless a subclass implements it.
	 */
	@SuppressWarnings("unchecked")
	public Object clone() {
		ListModelList<E> clone = (ListModelList<E>) super.clone();
		if (_list != null)
			clone._list = new ArrayList<E>(_list);
		return clone;
	}

	/** Fires the {@link ListDataEvent#SELECTION_CHANGED} event with the index
	 * of the first occurrence of {@code e} as index0, or -1 if it is not in
	 * the list.
	 */
	protected void fireSelectionEvent(E e) {
		fireEvent(ListDataEvent.SELECTION_CHANGED, indexOf(e), -1);
	}
}