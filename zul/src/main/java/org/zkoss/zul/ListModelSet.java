/* ListModelSet.java

{{IS_NOTE
	Purpose:
		
	Description:
		
	History:
		Fri Dec 01 14:38:43     2006, Created by Henri Chen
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
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.SortedSet;

import org.zkoss.lang.Objects;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zul.event.ListDataEvent;
import org.zkoss.zul.ext.Sortable;

/**
 * A {@link ListModel} that is also a {@link Set}. Adding or removing
 * elements through this model fires {@link ListDataEvent}s, so the
 * components that use it, such as {@link Listbox} and {@link Grid}, update
 * themselves. The index of an element is its position in the iteration order
 * of the inner set, so {@link #getElementAt} and {@link #indexOf} take linear
 * time.
 *
 * <p>The constructors that copy create a {@link LinkedHashSet}, which keeps
 * the insertion order. With an inner set of another kind, given with
 * {@code live} true, the events are coarser: a {@link SortedSet} gets the
 * same events at the element's sorted position, except for {@link #addAll},
 * which fires a {@link ListDataEvent#CONTENTS_CHANGED} event with both
 * indexes -1, while any other set fires that event for each addition or
 * removal, except {@link #clear}, which fires a
 * {@link ListDataEvent#INTERVAL_REMOVED} event for all elements, so the
 * components render all elements again.
 *
 * <p>It keeps the selection ({@link org.zkoss.zul.ext.Selectable}): removing
 * an element also removes it from the selection. Changing the set returned by
 * {@link #getInnerSet} fires no event.
 *
 * @author Henri Chen
 * @see ListModel
 * @see ListModelList
 * @see ListModelMap
 */
public class ListModelSet<E> extends AbstractListModel<E> implements Sortable<E>, Set<E>, java.io.Serializable {
	private static final long serialVersionUID = 20120206122849L;

	/** The set that holds the elements; see {@link #getInnerSet}. */
	protected Set<E> _set;

	private Comparator<E> _sorting;

	private boolean _sortDir;

	/**
	 * Creates a model on top of the given set, or of a copy of it.
	 *
	 * @param set the elements
	 * @param live true to use {@code set} directly, so changes through this
	 * model change it; false to copy it into a {@link LinkedHashSet}. With
	 * {@code live} true, change the elements through this model only:
	 * changing {@code set} directly fires no event, so the components that
	 * use the model are not updated.
	 * @throws NullPointerException if {@code live} is false and {@code set}
	 * is null
	 * @since 2.4.0
	 */
	public ListModelSet(Set<E> set, boolean live) {
		_set = live ? set : new LinkedHashSet<E>(set);
	}

	/**
	 * Creates an empty model backed by a {@link LinkedHashSet}.
	 */
	public ListModelSet() {
		_set = new LinkedHashSet<E>();
	}

	/**
	 * Creates a model with a copy of the given collection, in its iteration
	 * order and without duplicates. To use a set without copying it, use
	 * {@link #ListModelSet(Set, boolean)} with {@code live} true.
	 * @param c the elements
	 * @throws NullPointerException if {@code c} is null
	 */
	public ListModelSet(Collection<? extends E> c) {
		_set = new LinkedHashSet<E>(c);
	}

	/**
	 * Creates a model with the elements of the given array, in order and
	 * without duplicates.
	 * @param array the elements
	 * @throws NullPointerException if {@code array} is null
	 * @since 2.4.1
	 */
	public ListModelSet(E[] array) {
		_set = new LinkedHashSet<E>(array.length);
		for (int j = 0; j < array.length; ++j)
			_set.add(array[j]);
	}

	/**
	 * Creates an empty model backed by a {@link LinkedHashSet} of the given
	 * initial capacity.
	 * @param initialCapacity the initial capacity of the inner set
	 * @throws IllegalArgumentException if {@code initialCapacity} is negative
	 */
	public ListModelSet(int initialCapacity) {
		_set = new LinkedHashSet<E>(initialCapacity);
	}

	/**
	 * Creates an empty model backed by a {@link LinkedHashSet} of the given
	 * initial capacity and load factor.
	 * @param initialCapacity the initial capacity of the inner set
	 * @param loadFactor the load factor of the inner set
	 * @throws IllegalArgumentException if {@code initialCapacity} is negative
	 * or {@code loadFactor} is not positive
	 */
	public ListModelSet(int initialCapacity, float loadFactor) {
		_set = new LinkedHashSet<E>(initialCapacity, loadFactor);
	}

	/**
	 * Returns the set that holds the elements: the set given with
	 * {@code live} true, or the one this model created. Changing it directly
	 * fires no event, so the components that use this model are not updated.
	 * @return the set that holds the elements
	 */
	public Set<E> getInnerSet() {
		return _set;
	}

	public int getSize() {
		return _set.size();
	}

	/** {@inheritDoc}
	 * <p>It walks the inner set, so it takes linear time.
	 * @throws IndexOutOfBoundsException if {@code j} is out of range
	 */
	public E getElementAt(int j) {
		if (j < 0 || j >= _set.size())
			throw new IndexOutOfBoundsException("" + j);

		for (Iterator<E> it = _set.iterator();;) {
			final E o = it.next();
			if (--j < 0)
				return o;
		}
	}

	/**
	 * Fires a {@link ListDataEvent#CONTENTS_CHANGED} event for the given
	 * element, so the components render it again after its content changed.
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

	/**
	 * Adds the element if it is not in the set yet and fires an event:
	 * {@link ListDataEvent#INTERVAL_ADDED} at the last index for a
	 * {@link LinkedHashSet}, at the element's index for a {@link SortedSet},
	 * otherwise {@link ListDataEvent#CONTENTS_CHANGED} with both indexes -1.
	 * Nothing is fired if the element is already in the set.
	 * @param o the element to add
	 * @return true if the element was added
	 */
	public boolean add(E o) {
		if (!_set.contains(o)) {
			boolean ret = _set.add(o);
			//After add, the position can change if not LinkedHashSet
			//bug #1819318 Problem while using SortedSet with Databinding
			//bug #1839634 Problem while using HashSet with Databinding
			if (_set instanceof LinkedHashSet) {
				//bug  1870996 Exception when use ListModelSet with SimpleListModelSharer
				//java.lang.IndexOutOfBoundsException: 1, interval added index should be _set.size() - 1
				final int i1 = _set.size() - 1;
				fireEvent(ListDataEvent.INTERVAL_ADDED, i1, i1);
			} else if (_set instanceof SortedSet) {
				final int i1 = indexOf(o);
				fireEvent(ListDataEvent.INTERVAL_ADDED, i1, i1);
			} else { //bug #1839634, HashSet, not sure the iteration sequence 
					//of the HashSet, must resync
				fireEvent(ListDataEvent.CONTENTS_CHANGED, -1, -1);
			}
			return ret;
		}
		return false;
	}

	/**
	 * Adds the elements that are not in the set yet. For a
	 * {@link LinkedHashSet} it fires one {@link ListDataEvent#INTERVAL_ADDED}
	 * event for the added elements, or none if none was added. For any other
	 * set it fires {@link ListDataEvent#CONTENTS_CHANGED} with both indexes
	 * -1, even if nothing was added.
	 * @param c the elements to add
	 * @return true if the set changed
	 * @throws NullPointerException if {@code c} is null
	 */
	public boolean addAll(Collection<? extends E> c) {
		if (_set instanceof LinkedHashSet) {
			int begin = _set.size();
			int added = 0;
			for (final Iterator<? extends E> it = c.iterator(); it.hasNext();) {
				E o = it.next();
				if (_set.contains(o)) {
					continue;
				}
				_set.add(o);
				++added;
			}
			if (added > 0) {
				fireEvent(ListDataEvent.INTERVAL_ADDED, begin, begin + added - 1);
				return true;
			}
			return false;
		} else { //bug #1819318 Problem while using SortedSet with Databinding
				//bug #1839634 Problem while using HashSet with Databinding
			final boolean ret = _set.addAll(c);
			fireEvent(ListDataEvent.CONTENTS_CHANGED, -1, -1);
			return ret;
		}
	}

	/** Removes all elements, clears the selection and fires
	 * {@link ListDataEvent#INTERVAL_REMOVED}; nothing happens if the model is
	 * already empty.
	 */
	public void clear() {
		int i2 = _set.size() - 1;
		if (i2 < 0) {
			return;
		}
		clearSelection();
		_set.clear();
		fireEvent(ListDataEvent.INTERVAL_REMOVED, 0, i2);
	}

	public boolean contains(Object elem) {
		return _set.contains(elem);
	}

	public boolean containsAll(Collection<?> c) {
		return _set.containsAll(c);
	}

	/** Returns whether the inner set equals the given set, or the inner set
	 * of the given {@code ListModelSet}, as {@link Set#equals} defines it. The
	 * selection is not compared.
	 */
	public boolean equals(Object o) {
		if (this == o)
			return true;
		return _set.equals(o instanceof ListModelSet ? ((ListModelSet<?>) o)._set : o);
	}

	public int hashCode() {
		return _set.hashCode();
	}

	public boolean isEmpty() {
		return _set.isEmpty();
	}

	public String toString() {
		return _set.toString();
	}

	/** {@inheritDoc}
	 * <p>Removing through the returned iterator removes the element from the
	 * selection and fires {@link ListDataEvent#INTERVAL_REMOVED} for a
	 * {@link LinkedHashSet} or {@link SortedSet}. For any other set it calls
	 * the inner iterator's {@code remove} twice, which throws
	 * {@link IllegalStateException} after removing the element.
	 */
	public Iterator<E> iterator() {
		return new Iterator<E>() {
			private Iterator<E> _it = _set.iterator();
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
				_it.remove();
				removeFromSelection(_current);
				--_nextIndex;
				//bug #1819318 Problem while using SortedSet with Databinding
				if (_set instanceof LinkedHashSet || _set instanceof SortedSet) {
					fireEvent(ListDataEvent.INTERVAL_REMOVED, _nextIndex, _nextIndex);
				} else { //bug #1839634 Problem while using HashSet with Databinding
					_it.remove();
					fireEvent(ListDataEvent.CONTENTS_CHANGED, -1, -1);
				}
			}
		};
	}

	/** Removes the element and its selection, and fires
	 * {@link ListDataEvent#INTERVAL_REMOVED} for a {@link LinkedHashSet} or
	 * {@link SortedSet}, otherwise {@link ListDataEvent#CONTENTS_CHANGED} with
	 * both indexes -1. Nothing is fired if the element is not in the set.
	 * @param o the element to remove
	 * @return true if the element was removed
	 */
	public boolean remove(Object o) {
		boolean ret = false;
		if (_set.contains(o)) {
			//bug #1819318 Problem while using SortedSet with Databinding
			removeFromSelection(o);
			if (_set instanceof LinkedHashSet || _set instanceof SortedSet) {
				final int index = indexOf(o);
				ret = _set.remove(o);
				fireEvent(ListDataEvent.INTERVAL_REMOVED, index, index);
			} else { //bug #1839634 Problem while using HashSet with Databinding
				ret = _set.remove(o);
				fireEvent(ListDataEvent.CONTENTS_CHANGED, -1, -1);
			}
		}
		return ret;
	}

	/** Returns the position of the given element in the iteration order of
	 * the inner set, or -1 if it is not in the set. It takes linear time.
	 * @param o the element to look for; may be null
	 * @return the position of the element, or -1 if it is not in the set
	 */
	public int indexOf(Object o) {
		int j = 0;
		for (Iterator<E> it = _set.iterator(); it.hasNext(); ++j) {
			if (Objects.equals(o, it.next()))
				return j;
		}
		return -1;
	}

	/** Removes the elements that are in {@code c} from the set and from
	 * the selection. For a {@link LinkedHashSet} or {@link SortedSet} it fires one
	 * {@link ListDataEvent#INTERVAL_REMOVED} event per run of removed
	 * elements; for any other set, one {@link ListDataEvent#CONTENTS_CHANGED}
	 * event with both indexes -1 if the set changed. If {@code c} is this
	 * model or its inner set, it calls {@link #clear} and returns true.
	 * @param c the elements to remove
	 * @return true if the set changed
	 */
	public boolean removeAll(Collection<?> c) {
		if (_set == c || this == c) {
			clear();
			return true;
		}
		//bug #1819318 Problem while using SortedSet with Databinding
		if (_set instanceof LinkedHashSet || _set instanceof SortedSet) {
			// B60-ZK-1126.zul
			// Remove all items may cause exception
			return removePartial(c, true);
		} else { //bug #1839634 Problem while using HashSet with Databinding
			removeAllSelection(c);
			final boolean ret = _set.removeAll(c);
			if (ret) {
				fireEvent(ListDataEvent.CONTENTS_CHANGED, -1, -1);
			}
			return ret;
		}
	}

	/** Removes the elements that are not in {@code c} from the set and
	 * from the selection, firing events as {@link #removeAll} does. If {@code c} is
	 * this model or its inner set, nothing changes. For a {@link LinkedHashSet}
	 * or {@link SortedSet} inner set, it stops once it has kept as many
	 * elements as {@code c} holds, so later elements that are not in {@code c}
	 * can remain.
	 * @param c the elements to keep
	 * @return true if the set changed
	 */
	public boolean retainAll(Collection<?> c) {
		if (_set == c || this == c) {
			return false;
		}
		//bug #1819318 Problem while using SortedSet with Databinding
		if (_set instanceof LinkedHashSet || _set instanceof SortedSet) {
			return removePartial(c, false);
		} else { //bug #1839634 Problem while using HashSet with Databinding
			retainAllSelection(c);
			final boolean ret = _set.retainAll(c);
			if (ret) {
				fireEvent(ListDataEvent.CONTENTS_CHANGED, -1, -1);
			}
			return ret;
		}
	}

	private boolean removePartial(Collection<?> c, boolean isRemove) {
		int sz = c.size();
		int removed = 0;
		int retained = 0;
		int index = 0;
		int begin = -1;
		// B60-ZK-1126.zul
		// Remember the selections to be cleared
		List<E> selected = new ArrayList<E>();
		for (final Iterator<E> it = _set.iterator(); it.hasNext() && (!isRemove || removed < sz)
				&& (isRemove || retained < sz); ++index) {
			E item = it.next();
			if (c.contains(item) == isRemove) {
				if (begin < 0) {
					begin = index;
				}
				++removed;
				it.remove();
				// B60-ZK-1126.zul
				// Removed item has been selected; remember and remove the selection later
				if (_selection.contains(item)) {
					selected.add(item);
				}
			} else {
				++retained;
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

		return removed > 0;
	}

	public int size() {
		return _set.size();
	}

	public Object[] toArray() {
		return _set.toArray();
	}

	public <T> T[] toArray(T[] a) {
		return _set.toArray(a);
	}

	/** Sorts the elements with the given comparator, by clearing the inner
	 * set and adding them back in sorted order, and fires a
	 * {@link ListDataEvent#STRUCTURE_CHANGED} event. The resulting order is
	 * the sorted one only if the inner set keeps the insertion order, as a
	 * {@link LinkedHashSet} does; a {@link SortedSet} keeps its own order.
	 *
	 * @param cmpr the comparator that decides the order
	 * @param ascending kept for {@link #getSortDirection}; the order comes
	 * from {@code cmpr}
	 */
	public void sort(Comparator<E> cmpr, final boolean ascending) {
		final List<E> copy = new ArrayList<E>(_set);
		_sorting = cmpr;
		_sortDir = ascending;
		Collections.sort(copy, cmpr);
		_set.clear();
		_set.addAll(copy);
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
	 * with a copy of the elements in a new {@link LinkedHashSet}.
	 * This class does not implement {@link Cloneable}, so it throws
	 * {@link InternalError} unless a subclass implements it.
	 */
	@SuppressWarnings("unchecked")
	public Object clone() {
		ListModelSet<E> clone = (ListModelSet<E>) super.clone();
		if (_set != null)
			clone._set = new LinkedHashSet<E>(_set);
		return clone;
	}

	/** Fires the {@link ListDataEvent#SELECTION_CHANGED} event with the
	 * position of {@code e} as index0, or -1 if it is not in the set.
	 */
	protected void fireSelectionEvent(E e) {
		fireEvent(ListDataEvent.SELECTION_CHANGED, indexOf(e), -1);
	}

}