/* FieldComparator.java

	Purpose:
		
	Description:
		
	History:
		Jan 8, 2009 5:49:21 PM, Created by henrichen

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/

package org.zkoss.zul;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import de.thetaphi.forbiddenapis.SuppressForbidden;

import org.zkoss.lang.Strings;
import org.zkoss.lang.reflect.Fields;
import org.zkoss.util.CollectionsX;
import org.zkoss.zk.ui.UiException;

/**
 * Compares two objects by the values of their fields, listed in an
 * "ORDER BY" clause. The {@code sort="auto(field)"} setting of a
 * {@link Listheader}, {@link Column} or {@link Treecol} creates one.
 *
 * <p>The clause is a comma-separated list of fields, compared in that order
 * until one differs, for example {@code "lastName, firstName DESC"}.
 * Each item is one of:
 * <ul>
 * <li>{@code field}: a property name, or a compound one such as
 * {@code "address.city"}, read with {@link Fields#getByCompound} (a public
 * getter or field). If the object is a {@link Map}, the item is used as a
 * key of the map instead; if it is a {@link TreeNode}, its data is read.</li>
 * <li>{@code field ASC} or {@code field DESC} (case-insensitive, one space
 * before the keyword): ASC, the default, sorts in the order given by the
 * {@code ascending} argument of the constructor; DESC sorts in the
 * opposite order.</li>
 * <li>{@code UPPER(field)} or {@code LOWER(field)}: compares a
 * {@link String} or {@link Character} value in upper or lower case. A
 * direction keyword can follow the closing parenthesis only with no space
 * in between, such as {@code UPPER(name)DESC}.</li>
 * </ul>
 *
 * <p>The values must be {@link Comparable}. By default, null is smaller than
 * any other value; see {@link #FieldComparator(String, boolean, boolean)}.
 *
 * @author henrichen
 * @since 3.6.0
 */
public class FieldComparator implements Comparator, Serializable {
	private static final long serialVersionUID = 20090120111922L;
	private Collection<FieldInfo> _fieldnames;
	/** The cached field name string. */
	private transient String _orderBy;
	/** The original orderBy passed to the constructor. */
	private String _rawOrderBy;
	private boolean _maxnull;
	private boolean _ascending;

	/** Creates a comparator of the fields in the given "ORDER BY" clause, with
	 * null as the smallest value. It is the same as
	 * {@code FieldComparator(orderBy, ascending, false)}.
	 * An {@code UPPER(} or {@code LOWER(} without a closing parenthesis is not
	 * rejected with a {@link org.zkoss.zk.ui.UiException}; it fails with a
	 * {@link StringIndexOutOfBoundsException}.
	 *
	 * @param orderBy the "ORDER BY" clause, as described in the class
	 * documentation
	 * @param ascending true to sort the ASC fields in ascending order (and the
	 * DESC fields in descending order), false for the opposite
	 * @throws UiException if {@code orderBy} is null or blank, or has an
	 * unknown direction keyword, or an {@code UPPER()} or {@code LOWER()}
	 * with no field name
	 */
	public FieldComparator(String orderBy, boolean ascending) {
		this(orderBy, ascending, false);
	}

	/** Creates a comparator of the fields in the given "ORDER BY" clause.
	 * An {@code UPPER(} or {@code LOWER(} without a closing parenthesis is not
	 * rejected with a {@link org.zkoss.zk.ui.UiException}; it fails with a
	 * {@link StringIndexOutOfBoundsException}.
	 *
	 * @param orderBy the "ORDER BY" clause, as described in the class
	 * documentation
	 * @param ascending true to sort the ASC fields in ascending order (and the
	 * DESC fields in descending order), false for the opposite
	 * @param nullAsMax true to treat null as larger than any other value;
	 * false to treat it as smaller
	 * @throws UiException if {@code orderBy} is null or blank, or has an
	 * unknown direction keyword, or an {@code UPPER()} or {@code LOWER()}
	 * with no field name
	 */
	public FieldComparator(String orderBy, boolean ascending, boolean nullAsMax) {
		if (Strings.isBlank(orderBy)) {
			throw new UiException("Empty fieldnames: " + orderBy);
		}
		_fieldnames = parseFieldNames(orderBy, ascending);
		_maxnull = nullAsMax;
		_rawOrderBy = orderBy;
		_ascending = ascending;
	}

	/** Compares the fields of the two objects in the order of the clause and
	 * returns the first non-zero result, or 0 if all fields are equal.
	 * @throws UiException if a field cannot be found in an object
	 * @throws ClassCastException if a non-null value is not {@link Comparable}
	 */
	public int compare(Object o1, Object o2) {
		try {
			for (FieldInfo fi : _fieldnames) {
				final int res = compare0(o1, o2, fi.fieldname, fi.asc, fi.func);
				if (res != 0) {
					return res;
				}
			}
			return 0;
		} catch (NoSuchMethodException ex) {
			throw UiException.Aide.wrap(ex);
		}
	}

	/** Returns the parsed "ORDER BY" clause, with the effective direction of
	 * each field, such as {@code "category ASC,UPPER(name) DESC"} for the clause
	 * {@code "category, upper(name)DESC"} with {@code ascending} true.
	 * For the clause passed to the constructor, use {@link #getRawOrderBy}.
	 * @return the parsed "ORDER BY" clause
	 */
	public String getOrderBy() {
		if (_orderBy == null) {
			final StringBuffer sb = new StringBuffer(_fieldnames.size() * 16);
			final Iterator<FieldInfo> it = _fieldnames.iterator();
			if (it.hasNext()) {
				appendField(sb, it.next());
			}
			while (it.hasNext()) {
				sb.append(',');
				appendField(sb, it.next());
			}
			_orderBy = sb.toString();
		}
		return _orderBy;
	}

	/** Returns the "ORDER BY" clause passed to the constructor, such as
	 * {@code category} or {@code category.name}.
	 * <p>For a single field, you can read its value with
	 * {@link Fields#getByCompound}.
	 * @return the "ORDER BY" clause passed to the constructor
	 * @since 5.0.6
	 */
	public String getRawOrderBy() {
		return _rawOrderBy;
	}

	/** Returns the {@code ascending} argument passed to the constructor.
	 * @return true if {@code ascending} was true
	 * @since 5.0.6
	 */
	public boolean isAscending() {
		return _ascending;
	}

	private void appendField(StringBuffer sb, FieldInfo fi) {
		if (fi.func != null) {
			sb.append(fi.func).append('(').append(fi.fieldname).append(')');
		} else {
			sb.append(fi.fieldname);
		}
		sb.append(fi.asc ? " ASC" : " DESC");
	}

	@SuppressWarnings("unchecked")
	private int compare0(Object o1, Object o2, String fieldname, boolean asc, String func)
			throws NoSuchMethodException {
		// Bug B50-3183438: Access to bean shall be consistent
		final Object f1 = o1 instanceof Map ? ((Map) o1).get(fieldname)
				: Fields.getByCompound(getCompareObject(o1), fieldname);
		final Object f2 = o2 instanceof Map ? ((Map) o2).get(fieldname)
				: Fields.getByCompound(getCompareObject(o2), fieldname);
		final Object v1 = handleFunction(f1, func);
		final Object v2 = handleFunction(f2, func);

		if (v1 == null)
			return v2 == null ? 0 : (asc == _maxnull) ? 1 : -1;
		if (v2 == null)
			return (asc == _maxnull) ? -1 : 1;
		final int v = ((Comparable) v1).compareTo(v2);
		return asc ? v : -v;
	}

	private Object getCompareObject(Object o) {
		if (o instanceof TreeNode)
			return ((TreeNode) o).getData();
		return o;
	}

	@SuppressForbidden
	private Object handleFunction(Object c, String func) {
		if ("UPPER".equals(func)) {
			if (c instanceof String)
				return ((String) c).toUpperCase();
			if (c instanceof Character)
				return Character.valueOf(Character.toUpperCase(((Character) c).charValue()));
		} else if ("LOWER".equals(func)) {
			if (c instanceof String)
				return ((String) c).toLowerCase(java.util.Locale.ENGLISH);
			if (c instanceof Character)
				return Character.valueOf(Character.toLowerCase(((Character) c).charValue()));
		}
		return c;
	}

	@SuppressForbidden
	private Collection<FieldInfo> parseFieldNames(String fieldnames, boolean ascending) {
		final Collection<String> fields = CollectionsX.parse(new ArrayList<String>(), fieldnames, ',');
		final List<FieldInfo> results = new ArrayList<FieldInfo>(fields.size());
		for (final Iterator<String> it = fields.iterator(); it.hasNext();) {
			final String field = it.next().trim();
			String fieldname;
			String ascstr = "asc";
			//whether a String
			String func = null;
			final String ufn = field.toUpperCase();
			if (ufn.startsWith("UPPER(") || ufn.startsWith("LOWER(")) {
				final int k = field.lastIndexOf(')');
				if (k == 0) {
					throw new UiException("No closing function ')' mark: " + field);
				} else if (k == 6) {
					throw new UiException("No data inside function: " + field);
				} else {
					fieldname = field.substring(6, k);
					if ((k + 1) < field.length()) {
						ascstr = field.substring(k + 1);
						if (Strings.isBlank(ascstr)) {
							ascstr = "asc";
						}
					}
					func = ufn.substring(0, 5);
				}
			} else {
				final int j = field.indexOf(' ');
				if (j < 0) {
					fieldname = field;
				} else {
					fieldname = field.substring(0, j);
					ascstr = field.substring(j + 1);
				}
			}

			boolean asc;
			if ("asc".equalsIgnoreCase(ascstr)) {
				asc = ascending;
			} else if ("desc".equalsIgnoreCase(ascstr)) {
				asc = !ascending;
			} else {
				throw new UiException("field must be in the form of \"field ASC\" or \"field DESC\":" + ascstr);
			}

			results.add(new FieldInfo(fieldname, asc, func));
		}
		return results;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;
		FieldComparator that = (FieldComparator) o;
		return _maxnull == that._maxnull && _ascending == that._ascending && _rawOrderBy.equals(that._rawOrderBy);
	}

	@Override
	public int hashCode() {
		return Objects.hash(_rawOrderBy, _maxnull, _ascending);
	}

	private static class FieldInfo implements Serializable {
		private String fieldname;
		private boolean asc;
		private String func;

		public FieldInfo(String fieldname, boolean asc, String func) {
			this.fieldname = fieldname;
			this.asc = asc;
			this.func = func;
		}
	}
}
