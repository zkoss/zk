/* TreeitemComparator.java

	Purpose:
		
	Description:
		
	History:
		Mon Jan 31 18:28:55     2011, Created by tomyeh

Copyright (C) 2011 Potix Corporation. All Rights Reserved.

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
 * Compares the items of a {@link Tree} by a column, for sorting.
 * The {@code sort="auto"} setting of a {@link Treecol} creates one.
 *
 * <p>What it compares depends on the objects passed to {@link #compare}:
 * <ul>
 * <li>{@link Treeitem}s (a tree without model): the label of the cells in
 * the column ({@link Treecell#getLabel}); with column index -1, the value of
 * the item ({@link Treeitem#getValue}). An item whose {@link Treerow} has no
 * cell at the index counts as null; the items must have a treerow.</li>
 * <li>Anything else (the nodes of a model): the objects themselves; the
 * column index and the by-value flag are ignored.</li>
 * </ul>
 * The compared values, other than null, must be {@link Comparable}. When
 * ignoring case, {@link String} and {@link Character} values are compared in
 * upper case.
 *
 * <p>When comparing by value with a column index, the current implementation
 * reads the value of the first item for both items, so two items that both
 * have a cell at the index compare as equal.
 *
 * <p>A null value is placed first (or last, if null is treated as the
 * maximum) in both ascending and descending order.
 *
 * @since 5.0.6
 * @author jimmy
 */
public class TreeitemComparator implements Comparator, java.io.Serializable {
	/** The Treecol (optional). */
	private final Treecol _treecol;
	private int _index;
	private final boolean _asc;
	private boolean _igcase;
	/** Compares by value (instead of label) */
	private boolean _byval;
	/** Whether to treat null as the maximum value. */
	private boolean _maxnull;

	/** Creates a comparator of the item values ({@link Treeitem#getValue}),
	 * in ascending order and ignoring case, with null first.
	 */
	public TreeitemComparator() {
		this(-1, true, true, false, false);
	}

	/** Creates a comparator of the cell labels of the column at the given
	 * index, in ascending order and ignoring case, with null first.
	 *
	 * @param index the index of the column, starting from 0, or -1 to compare
	 * the item values ({@link Treeitem#getValue})
	 */
	public TreeitemComparator(int index) {
		this(index, true, true, false, false);
	}

	/** Creates a comparator of the cell labels of the column at the given
	 * index, with null first.
	 *
	 * @param index the index of the column, starting from 0, or -1 to compare
	 * the item values ({@link Treeitem#getValue})
	 * @param ascending true for ascending order, false for descending order
	 * @param ignoreCase whether to ignore case
	 */
	public TreeitemComparator(int index, boolean ascending, boolean ignoreCase) {
		this(index, ascending, ignoreCase, false, false);
	}

	/** Creates a comparator of the column at the given index, with null first.
	 *
	 * @param index the index of the column, starting from 0, or -1 to compare
	 * the item values ({@link Treeitem#getValue})
	 * @param ascending true for ascending order, false for descending order
	 * @param ignoreCase whether to ignore case
	 * @param byValue true to compare the item values ({@link Treeitem#getValue})
	 * instead of the cell labels ({@link Treecell#getLabel}); see the class
	 * documentation for a limitation.
	 * Ignored if {@code index} is -1.
	 */
	public TreeitemComparator(int index, boolean ascending, boolean ignoreCase, boolean byValue) {
		this(index, ascending, ignoreCase, byValue, false);
	}

	/** Creates a comparator of the column at the given index.
	 *
	 * @param index the index of the column, starting from 0, or -1 to compare
	 * the item values ({@link Treeitem#getValue})
	 * @param ascending true for ascending order, false for descending order
	 * @param ignoreCase whether to ignore case
	 * @param byValue true to compare the item values ({@link Treeitem#getValue})
	 * instead of the cell labels ({@link Treecell#getLabel}); see the class
	 * documentation for a limitation.
	 * Ignored if {@code index} is -1.
	 * @param nullAsMax true to place null last, false to place it first
	 */
	public TreeitemComparator(int index, boolean ascending, boolean ignoreCase, boolean byValue, boolean nullAsMax) {
		_treecol = null;
		_index = index;
		_asc = ascending;
		_igcase = ignoreCase;
		_byval = byValue;
		_maxnull = nullAsMax;
	}

	/** Creates a comparator of the cell labels of the column of the given
	 * header, with null first.
	 *
	 * @param treecol the header whose column is compared. Its column index is
	 * read each time two items are compared.
	 * @param ascending true for ascending order, false for descending order
	 * @param ignoreCase whether to ignore case
	 */
	public TreeitemComparator(Treecol treecol, boolean ascending, boolean ignoreCase) {
		this(treecol, ascending, ignoreCase, false, false);
	}

	/** Creates a comparator of the column of the given header, with null first.
	 *
	 * @param treecol the header whose column is compared. Its column index is
	 * read each time two items are compared.
	 * @param ascending true for ascending order, false for descending order
	 * @param ignoreCase whether to ignore case
	 * @param byValue true to compare the item values ({@link Treeitem#getValue})
	 * instead of the cell labels ({@link Treecell#getLabel}); see the class
	 * documentation for a limitation
	 */
	public TreeitemComparator(Treecol treecol, boolean ascending, boolean ignoreCase, boolean byValue) {
		this(treecol, ascending, ignoreCase, byValue, false);
	}

	/** Creates a comparator of the column of the given header.
	 *
	 * @param treecol the header whose column is compared. Its column index is
	 * read each time two items are compared.
	 * @param ascending true for ascending order, false for descending order
	 * @param ignoreCase whether to ignore case
	 * @param byValue true to compare the item values ({@link Treeitem#getValue})
	 * instead of the cell labels ({@link Treecell#getLabel}); see the class
	 * documentation for a limitation
	 * @param nullAsMax true to place null last, false to place it first
	 */
	public TreeitemComparator(Treecol treecol, boolean ascending, boolean ignoreCase, boolean byValue,
			boolean nullAsMax) {
		_treecol = treecol;
		_index = -1; //not decided yet
		_asc = ascending;
		_igcase = ignoreCase;
		_byval = byValue;
		_maxnull = nullAsMax;
	}

	/** Returns the tree column this comparator is associated with, or null
	 * if it was created with a column index.
	 * @return the column, or null if this comparator was created with a column index
	 */
	public Treecol getTreecol() {
		return _treecol;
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

	/** Returns whether it compares the item values ({@link Treeitem#getValue})
	 * instead of the cell labels.
	 * @return true if it compares values rather than labels
	 */
	public boolean byValue() {
		return _byval;
	}

	/** Compares two tree items, or two nodes of a model, as described in the
	 * class documentation.
	 * @throws ClassCastException if a non-null value is not {@link Comparable},
	 * or if {@code o1} is a {@link Treeitem} and {@code o2} is a non-null object of
	 * another type, or if the two values cannot be compared with each other
	 */
	@SuppressWarnings("unchecked")
	public int compare(Object o1, Object o2) {
		final int index = _index < 0 && _treecol != null ? _treecol.getColumnIndex() : _index;

		Object v1, v2;
		if (o1 instanceof Treeitem) { //not live data
			final Treeitem ti1 = (Treeitem) o1, ti2 = (Treeitem) o2;
			if (index < 0) {
				v1 = handleCase((Comparable) ti1.getValue());
				v2 = handleCase((Comparable) ti2.getValue());
			} else {
				List tcs1 = ti1.getTreerow().getChildren();
				if (index >= tcs1.size())
					v1 = null;
				else {
					final Treecell tc = (Treecell) tcs1.get(index);
					v1 = handleCase(_byval ? ti1.getValue() : tc.getLabel());
				}
				List lcs2 = ti2.getTreerow().getChildren();
				if (index >= lcs2.size())
					v2 = null;
				else {
					final Treecell lc = (Treecell) lcs2.get(index);
					v2 = handleCase(_byval ? ti1.getValue() : lc.getLabel());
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
		final int v = ((Comparable) v1).compareTo(v2);
		return _asc ? v : -v;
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

	/** Returns whether the given object is a {@code TreeitemComparator} with
	 * the same column index, order and case handling. The tree column, the
	 * by-value flag and the null handling are not compared, so two
	 * comparators created for different tree columns with the same order and
	 * case handling are equal.
	 */
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (!(o instanceof TreeitemComparator))
			return false;
		final TreeitemComparator c = (TreeitemComparator) o;
		return c._index == _index && c._asc == _asc && c._igcase == _igcase;
	}

	public int hashCode() {
		return _index ^ (_asc ? 1 : 5) ^ (_igcase ? 9 : 3);
	}

	public String toString() {
		return "[Comparator " + _index + "-th col, asc:" + _asc + ']';
	}
}
