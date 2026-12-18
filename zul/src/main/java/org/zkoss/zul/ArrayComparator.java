/* ArrayComparator.java

	Purpose:
		
	Description:
		
	History:
		Fri Dec 31 10:44:45 TST 2010, Created by tomyeh

Copyright (C) 2010 Potix Corporation. All Rights Reserved.

*/
package org.zkoss.zul;

import java.lang.reflect.Array;
import java.util.Comparator;
import java.util.Objects;

/**
 * Compares two arrays by their items at a given index, such as the rows of a
 * two-dimensional array shown in a {@link Grid} or {@link Listbox}.
 *
 * <p>The items at the index must implement {@link Comparable}. If an object
 * passed to {@link #compare} is a {@link TreeNode}, its
 * {@link TreeNode#getData data} is compared instead, so it also works with
 * the nodes of a {@link DefaultTreeModel}.
 *
 * @author tomyeh
 * @since 5.0.6
 */
public class ArrayComparator<E> implements Comparator<E>, java.io.Serializable {
	private final int _index;
	private final boolean _ascending;

	/** Creates a comparator of the items at the given index.
	 * @param index the index of the item to compare in each array
	 * @param ascending true to sort in ascending order, false to sort in
	 * descending order
	 */
	public ArrayComparator(int index, boolean ascending) {
		_index = index;
		_ascending = ascending;
	}

	/** Compares the items at {@link #getIndex} of the two arrays, reversing
	 * the result if the order is descending.
	 * @throws IllegalArgumentException if an object is not an array
	 * @throws ArrayIndexOutOfBoundsException if an array is too short
	 * @throws ClassCastException if the item of {@code o1} is not
	 * {@link Comparable}
	 * @throws NullPointerException if an object, or the item of {@code o1}, is null
	 */
	@SuppressWarnings("unchecked")
	public int compare(E o1, E o2) {
		int v = ((Comparable) Array.get(getCompareObject(o1), _index))
				.compareTo(Array.get(getCompareObject(o2), _index));
		return _ascending ? v : -v;
	}

	private Object getCompareObject(Object o) {
		if (o instanceof TreeNode)
			return ((TreeNode) o).getData();
		return o;
	}

	/** Returns the index of the item compared in each array.
	 * @return the index of the item compared in each array
	 */
	public int getIndex() {
		return _index;
	}

	/** Returns whether the order is ascending.
	 * @return true if the order is ascending
	 */
	public boolean isAscending() {
		return _ascending;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		ArrayComparator<?> that = (ArrayComparator<?>) o;
		return _index == that._index && _ascending == that._ascending;
	}

	@Override
	public int hashCode() {
		return Objects.hash(_index, _ascending);
	}
}
