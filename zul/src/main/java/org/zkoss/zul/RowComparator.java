/* RowComparator.java

	Purpose:
		
	Description:
		
	History:
		Fri Jan 23 09:38:24     2009, Created by jumperchen

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
package org.zkoss.zul;

import java.util.Comparator;
import java.util.List;

import de.thetaphi.forbiddenapis.SuppressForbidden;

/**
 * Compares the rows of a {@link Grid} by a column, for sorting.
 * The {@code sort="auto"} setting of a {@link Column} creates one.
 *
 * <p>What it compares depends on the objects passed to {@link #compare}:
 * <ul>
 * <li>{@link Row}s (a grid without model): the child of each row in the
 * column, which is the value of a {@link Label} ({@link Label#getValue}) or
 * otherwise the child component itself; with column index -1, the value of
 * the row ({@link Row#getValue}). A row with no child at the index counts as
 * null.</li>
 * <li>Anything else (the data of a model): the objects themselves; the
 * column index is ignored.</li>
 * </ul>
 * The compared values, other than null, must be {@link Comparable}. When
 * ignoring case, {@link String} and {@link Character} values are compared in
 * upper case.
 *
 * <p>A null value is placed first (or last, if null is treated as the
 * maximum) in both ascending and descending order.
 *
 * @author jumperchen
 * @since 3.6.0
 */
public class RowComparator implements Comparator<Object>, java.io.Serializable {

	private final Column _column;
	private int _index;
	private final boolean _asc;
	private boolean _igcase;
	/** Whether to treat null as the maximum value. */
	private boolean _maxnull;

	/** Creates a comparator of the row values ({@link Row#getValue}), in
	 * ascending order and ignoring case, with null first.
	 */
	public RowComparator() {
		this(-1, true, true, false);
	}

	/** Creates a comparator of the column at the given index, in ascending
	 * order and ignoring case, with null first.
	 *
	 * @param index the index of the column, starting from 0, or -1 to compare
	 * the row values ({@link Row#getValue})
	 */
	public RowComparator(int index) {
		this(index, true, true, false);
	}

	/** Creates a comparator of the column at the given index, with null first.
	 *
	 * @param index the index of the column, starting from 0, or -1 to compare
	 * the row values ({@link Row#getValue})
	 * @param ascending true for ascending order, false for descending order
	 * @param ignoreCase whether to ignore case
	 */
	public RowComparator(int index, boolean ascending, boolean ignoreCase) {
		this(index, ascending, ignoreCase, false);
	}

	/** Creates a comparator of the column at the given index.
	 *
	 * @param index the index of the column, starting from 0, or -1 to compare
	 * the row values ({@link Row#getValue})
	 * @param ascending true for ascending order, false for descending order
	 * @param ignoreCase whether to ignore case
	 * @param nullAsMax true to place null last, false to place it first
	 */
	public RowComparator(int index, boolean ascending, boolean ignoreCase, boolean nullAsMax) {
		_column = null;
		_index = index;
		_asc = ascending;
		_igcase = ignoreCase;
		_maxnull = nullAsMax;
	}

	/** Creates a comparator of the column of the given header.
	 *
	 * @param header the column whose cells are compared. Its index among the
	 * columns is looked up at the first comparison and kept afterwards.
	 * @param ascending true for ascending order, false for descending order
	 * @param ignoreCase whether to ignore case
	 * @param nullAsMax true to place null last, false to place it first
	 */
	public RowComparator(Column header, boolean ascending, boolean ignoreCase, boolean nullAsMax) {
		_column = header;
		_index = -1; //not decided yet
		_asc = ascending;
		_igcase = ignoreCase;
		_maxnull = nullAsMax;
	}

	/** Returns the column this comparator is associated with, or null
	 * if it was created with a column index.
	 * @return the column, or null if this comparator was created with a column index
	 */
	public Column getColumn() {
		return _column;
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

	/** Compares two rows, or two elements of a model, as described in the
	 * class documentation.
	 * @throws ClassCastException if a non-null value is not {@link Comparable},
	 * or if {@code o1} is a {@link Row} and {@code o2} is a non-null object of
	 * another type, or if the two values cannot be compared with each other
	 */
	public int compare(Object o1, Object o2) {
		if (_index < 0 && _column != null)
			_index = _column.getParent().getChildren().indexOf(_column);

		Object v1, v2;
		if (o1 instanceof Row) { //not live data
			final Row r1 = (Row) o1, r2 = (Row) o2;
			if (_index < 0) {
				v1 = handleCase(r1.getValue());
				v2 = handleCase(r2.getValue());
			} else {
				List rcs1 = r1.getChildren();
				if (_index >= rcs1.size())
					v1 = null;
				else {
					v1 = handleCase(rcs1.get(_index));
				}
				List rcs2 = r2.getChildren();
				if (_index >= rcs2.size())
					v2 = null;
				else {
					v2 = handleCase(rcs2.get(_index));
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
		if (c instanceof Label)
			c = ((Label) c).getValue();
		if (_igcase) {
			if (c instanceof String)
				return ((String) c).toUpperCase();
			if (c instanceof Character)
				return Character.valueOf(Character.toUpperCase(((Character) c).charValue()));
		}
		return c;
	}

	/** Returns whether the given object is a {@code RowComparator} with the
	 * same column index, order and case handling. The column and the null
	 * handling are not compared. The index of a comparator created with a
	 * {@link Column} is -1 until its first comparison.
	 */
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (!(o instanceof RowComparator))
			return false;
		final RowComparator c = (RowComparator) o;
		return c._index == _index && c._asc == _asc && c._igcase == _igcase;
	}

	public int hashCode() {
		return _index ^ (_asc ? 1 : 5) ^ (_igcase ? 9 : 3);
	}

	public String toString() {
		return "[Compare " + (_index < 0 ? "value" : _index + "-th column") + ']';
	}
}
