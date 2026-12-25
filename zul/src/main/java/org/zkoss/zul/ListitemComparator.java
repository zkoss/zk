/* ListitemComparator.java

	Purpose:
		
	Description:
		
	History:
		Thu May 25 21:25:55     2006, Created by tomyeh

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.util.Comparator;
import java.util.List;

import de.thetaphi.forbiddenapis.SuppressForbidden;

/**
 * Compares the items of a {@link Listbox} by a column, for sorting.
 * The {@code sort="auto"} setting of a {@link Listheader} creates one.
 *
 * <p>What it compares depends on the objects passed to {@link #compare}:
 * <ul>
 * <li>{@link Listitem}s (a listbox without model): the label of the cells in
 * the column, or their value if it compares by value
 * ({@link Listcell#getValue}); with column index -1, the value of the item
 * ({@link Listitem#getValue}). An item with no cell at the index counts as
 * null.</li>
 * <li>Anything else (the data of a model): the objects themselves; the
 * column index and the by-value flag are ignored.</li>
 * </ul>
 * The compared values, other than null, must be {@link Comparable}. When
 * ignoring case, {@link String} and {@link Character} values are compared in
 * upper case.
 *
 * <p>A null value is placed first (or last, if null is treated as the
 * maximum) in both ascending and descending order.
 *
 * @author tomyeh
 */
public class ListitemComparator implements Comparator, java.io.Serializable {
	private final Listheader _header;
	private int _index;
	private final boolean _asc;
	private boolean _igcase;
	/** Compares by value (instead of label) */
	private boolean _byval;
	/** Whether to treat null as the maximum value. */
	private boolean _maxnull;

	/** Creates a comparator of the item values ({@link Listitem#getValue}),
	 * in ascending order and ignoring case.
	 */
	public ListitemComparator() {
		this(-1, true, true, false, false);
	}

	/** Creates a comparator of the cell labels of the column at the given
	 * index, in ascending order and ignoring case, with null first.
	 *
	 * @param index the index of the column, starting from 0, or -1 to compare
	 * the item values ({@link Listitem#getValue})
	 */
	public ListitemComparator(int index) {
		this(index, true, true, false, false);
	}

	/** Creates a comparator of the cell labels of the column at the given
	 * index, with null first.
	 *
	 * @param index the index of the column, starting from 0, or -1 to compare
	 * the item values ({@link Listitem#getValue})
	 * @param ascending true for ascending order, false for descending order
	 * @param ignoreCase whether to ignore case
	 */
	public ListitemComparator(int index, boolean ascending, boolean ignoreCase) {
		this(index, ascending, ignoreCase, false, false);
	}

	/** Creates a comparator of the column at the given index, with null
	 * first.
	 *
	 * @param index the index of the column, starting from 0, or -1 to compare
	 * the item values ({@link Listitem#getValue})
	 * @param ascending true for ascending order, false for descending order
	 * @param ignoreCase whether to ignore case
	 * @param byValue true to compare the cell values ({@link Listcell#getValue}),
	 * false to compare the cell labels ({@link Listcell#getLabel}).
	 * Ignored if {@code index} is -1.
	 */
	public ListitemComparator(int index, boolean ascending, boolean ignoreCase, boolean byValue) {
		this(index, ascending, ignoreCase, byValue, false);
	}

	/** Creates a comparator of the column at the given index.
	 *
	 * @param index the index of the column, starting from 0, or -1 to compare
	 * the item values ({@link Listitem#getValue})
	 * @param ascending true for ascending order, false for descending order
	 * @param ignoreCase whether to ignore case
	 * @param byValue true to compare the cell values ({@link Listcell#getValue}),
	 * false to compare the cell labels ({@link Listcell#getLabel}).
	 * Ignored if {@code index} is -1.
	 * @param nullAsMax true to place null last, false to place it first
	 */
	public ListitemComparator(int index, boolean ascending, boolean ignoreCase, boolean byValue, boolean nullAsMax) {
		_header = null;
		_index = index;
		_asc = ascending;
		_igcase = ignoreCase;
		_byval = byValue;
		_maxnull = nullAsMax;
	}

	/** Creates a comparator of the cell labels of the column of the given
	 * header, with null first.
	 *
	 * @param header the header whose column is compared. Its column index is
	 * read each time two items are compared.
	 * @param ascending true for ascending order, false for descending order
	 * @param ignoreCase whether to ignore case
	 */
	public ListitemComparator(Listheader header, boolean ascending, boolean ignoreCase) {
		this(header, ascending, ignoreCase, false, false);
	}

	/** Creates a comparator of the column of the given header, with null first.
	 *
	 * @param header the header whose column is compared. Its column index is
	 * read each time two items are compared.
	 * @param ascending true for ascending order, false for descending order
	 * @param ignoreCase whether to ignore case
	 * @param byValue true to compare the cell values ({@link Listcell#getValue}),
	 * false to compare the cell labels ({@link Listcell#getLabel})
	 */
	public ListitemComparator(Listheader header, boolean ascending, boolean ignoreCase, boolean byValue) {
		this(header, ascending, ignoreCase, byValue, false);
	}

	/** Creates a comparator of the column of the given header.
	 *
	 * @param header the header whose column is compared. Its column index is
	 * read each time two items are compared.
	 * @param ascending true for ascending order, false for descending order
	 * @param ignoreCase whether to ignore case
	 * @param byValue true to compare the cell values ({@link Listcell#getValue}),
	 * false to compare the cell labels ({@link Listcell#getLabel})
	 * @param nullAsMax true to place null last, false to place it first
	 */
	public ListitemComparator(Listheader header, boolean ascending, boolean ignoreCase, boolean byValue,
			boolean nullAsMax) {
		_header = header;
		_index = -1; //not decided yet
		_asc = ascending;
		_igcase = ignoreCase;
		_byval = byValue;
		_maxnull = nullAsMax;
	}

	/** Returns the list header this comparator is associated with, or null
	 * if it was created with a column index.
	 * @return the header, or null if this comparator was created with a column index
	 */
	public Listheader getListheader() {
		return _header;
	}

	/** Returns whether the order is ascending.
	 * @return true if the order is ascending
	 */
	public boolean isAscending() {
		return _asc;
	}

	/** Returns whether case is ignored.
	 * @return true if case is ignored
	 */
	public boolean shallIgnoreCase() {
		return _igcase;
	}

	/** Returns whether it compares the cell values ({@link Listcell#getValue})
	 * instead of the cell labels.
	 * @return true if it compares values rather than labels
	 */
	public boolean byValue() {
		return _byval;
	}

	/** Compares two list items, or two elements of a model, as described in
	 * the class documentation.
	 * @throws ClassCastException if a non-null value is not {@link Comparable},
	 * or if {@code o1} is a {@link Listitem} and {@code o2} is a non-null object of
	 * another type, or if the two values cannot be compared with each other
	 */
	public int compare(Object o1, Object o2) {
		final int index = _index < 0 && _header != null ? _header.getColumnIndex() : _index;

		Object v1, v2;
		if (o1 instanceof Listitem) { //not live data
			final Listitem li1 = (Listitem) o1, li2 = (Listitem) o2;
			if (index < 0) {
				v1 = handleCase((Comparable) li1.getValue());
				v2 = handleCase((Comparable) li2.getValue());
			} else {
				List lcs1 = li1.getChildren();
				if (index >= lcs1.size())
					v1 = null;
				else {
					final Listcell lc = (Listcell) lcs1.get(index);
					v1 = handleCase(_byval ? lc.getValue() : lc.getLabel());
				}
				List lcs2 = li2.getChildren();
				if (index >= lcs2.size())
					v2 = null;
				else {
					final Listcell lc = (Listcell) lcs2.get(index);
					v2 = handleCase(_byval ? lc.getValue() : lc.getLabel());
				}
			}
		} else { //live data
			v1 = handleCase(o1);
			v2 = handleCase(o2);
		}

		if (v1 == null)
			return v2 == null ? 0 : _maxnull ? 1 : -1;
		if (v2 == null)
			return _maxnull ? -1 : 1;
		final int v = compareTo((Comparable) v1, v2);
		return _asc ? v : -v;
	}

	@SuppressWarnings("unchecked")
	private static int compareTo(Comparable v1, Object v2) {
		return v1.compareTo(v2);
	}

	@SuppressForbidden
	private Object handleCase(Object c) {
		if (_igcase) {
			if (c instanceof String)
				return ((String) c).toUpperCase();
			if (c instanceof Character)
				return Character.valueOf(Character.toUpperCase(((Character) c).charValue()));
		}
		return c;
	}

	/** Returns whether the given object is a {@code ListitemComparator} with
	 * the same column index, order and case handling. The header, the
	 * by-value flag and the null handling are not compared, so two
	 * comparators created for different headers with the same order and case
	 * handling are equal.
	 */
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (!(o instanceof ListitemComparator))
			return false;
		final ListitemComparator c = (ListitemComparator) o;
		return c._index == _index && c._asc == _asc && c._igcase == _igcase;
	}

	public int hashCode() {
		return _index ^ (_asc ? 1 : 5) ^ (_igcase ? 9 : 3);
	}

	public String toString() {
		return "[Comparator " + _index + "-th col, asc:" + _asc + ']';
	}
}
