/* ForEach.java

	Purpose:
		
	Description:
		
	History:
		Tue Sep  6 15:33:11     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.web.servlet.dsp.action;

import java.io.IOException;
import java.io.StringWriter;
import java.util.Collection;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;

import org.zkoss.web.mesg.MWeb;
import org.zkoss.web.servlet.dsp.DspException;

/**
 * Iterates thru a collection/array of items, and renders the nested content
 * once per item.
 *
 * <p>The items can be an array, a Collection, a Map (each item is a
 * Map.Entry), an Iterator, an Enumeration or a String (the comma separated
 * values; for a String, the begin and end are character positions).
 * If no items are specified, it iterates thru the integers from
 * {@link #getBegin} to {@link #getEnd}, so {@link #setEnd} is required then.
 * Nothing is rendered if there is no nested content, if the items are
 * specified but null, or if the end is less than the begin.
 * A {@link DspException} is thrown if the items are of any other type.
 * The page-scope variables of {@link #setVar} and {@link #setVarStatus}
 * are restored to their previous values after the iteration.
 *
 * @author tomyeh
 */
public class ForEach extends AbstractAction {
	private String _var, _varStatus;
	private Object _items;
	private int _beg = 0, _end = Integer.MAX_VALUE;
	private boolean _trim;
	private boolean _endSpecified, _itemsSpecified;

	/** Returns the variable name used to iterate thru items.
	 * <p>Default: null (the current item is not exposed).
	 * @return the variable name of the current item, in the page scope
	 */
	public String getVar() {
		return _var;
	}

	/** Sets the variable name used to iterate thru items.
	 * @param var the variable name of the current item, in the page scope
	 * @see #getVar
	 */
	public void setVar(String var) {
		_var = var;
	}

	/** Returns the variable name used to hold the current iteration
	 * status, an instance of {@link LoopStatus}.
	 * <p>Default: null (the status is not exposed).
	 * @return the variable name of the status, in the page scope
	 */
	public String getVarStatus() {
		return _varStatus;
	}

	/** Sets the variable name used to hold the current iteration status.
	 * @param varStatus the variable name of the status, in the page scope
	 * @see #getVarStatus
	 */
	public void setVarStatus(String varStatus) {
		_varStatus = varStatus;
	}

	/** Returns the attribute items.
	 * <p>Default: null.
	 * @return the items to iterate thru
	 */
	public Object getItems() {
		return _items;
	}

	/** Sets the attribute items.
	 * @param items the items to iterate thru. Once it is set, nothing is rendered
	 * if it is null
	 * @see #getItems
	 */
	public void setItems(Object items) {
		_items = items;
		_itemsSpecified = true;
	}

	/** Returns the index of the item at which the iteration begins.
	 * <p>Default: 0.
	 * @return the begin index
	 */
	public int getBegin() {
		return _beg;
	}

	/** Sets the index of the item at which the iteration begins.
	 * @param beg the begin index, which must not be negative. For a String
	 * items, it is a character position
	 * @throws IllegalArgumentException if beg is negative
	 * @see #getBegin
	 */
	public void setBegin(int beg) {
		if (beg < 0)
			throw new IllegalArgumentException("Non-negative only");
		_beg = beg;
	}

	/** Returns the index of the item at which the iteration ends (inclusive).
	 * <p>Default: Integer.MAX_VALUE.
	 * @return the end index
	 */
	public int getEnd() {
		return _end;
	}

	/** Sets the index of the item at which the iteration ends (inclusive).
	 * @param end the end index. Nothing is rendered if it is less than the begin
	 * index. For a String items, it is a character position
	 * @see #getEnd
	 */
	public void setEnd(int end) {
		_end = end;
		_endSpecified = true;
	}

	/** Returns whether to trim the result, i.e., to remove the leading and
	 * trailing white spaces of the content rendered in each round.
	 * <p>Default: false.
	 * @return whether to trim the result
	 */
	public boolean isTrim() {
		return _trim;
	}

	/** Sets whether to trim the result.
	 * @param trim whether to trim the result
	 * @see #isTrim
	 */
	public void setTrim(boolean trim) {
		_trim = trim;
	}

	public void render(ActionContext ac, boolean nested) throws DspException, IOException {
		//at least items or end must be specified
		if (!nested || (_itemsSpecified && _items == null) || (_endSpecified && _end < _beg)
				|| (!_itemsSpecified && !_endSpecified) || !isEffective())
			return;

		final Object old1 = _var != null ? ac.getAttribute(_var, ActionContext.PAGE_SCOPE) : null;
		final Object old2;
		final Status st;
		if (_varStatus != null) {
			old2 = ac.getAttribute(_varStatus, ActionContext.PAGE_SCOPE);
			ac.setAttribute(_varStatus, st = new Status(), ActionContext.PAGE_SCOPE);
		} else {
			old2 = null;
			st = null;
		}

		if (_items == null) {
			renderWith(ac, st);
		} else if (_items.getClass().isArray()) {
			if (_items instanceof Object[])
				renderWith(ac, st, (Object[]) _items);
			else if (_items instanceof int[])
				renderWith(ac, st, (int[]) _items);
			else if (_items instanceof short[])
				renderWith(ac, st, (short[]) _items);
			else if (_items instanceof long[])
				renderWith(ac, st, (long[]) _items);
			else if (_items instanceof byte[])
				renderWith(ac, st, (byte[]) _items);
			else if (_items instanceof char[])
				renderWith(ac, st, (char[]) _items);
			else if (_items instanceof double[])
				renderWith(ac, st, (double[]) _items);
			else if (_items instanceof float[])
				renderWith(ac, st, (float[]) _items);
			else
				throw new InternalError("Unknown " + _items.getClass());
		} else if (_beg > 0 && (_items instanceof List)) {
			final List l = (List) _items;
			final int size = l.size();
			renderWith(ac, st, l.listIterator(_beg > size ? size : _beg));
		} else if (_items instanceof Collection) {
			renderWith(ac, st, ((Collection) _items).iterator());
		} else if (_items instanceof Map) {
			renderWith(ac, st, ((Map) _items).entrySet().iterator());
		} else if (_items instanceof Iterator) {
			renderWith(ac, st, (Iterator) _items);
		} else if (_items instanceof Enumeration) {
			renderWith(ac, st, (Enumeration) _items);
		} else if (_items instanceof String) {
			renderWith(ac, st, (String) _items);
		} else {
			throw new DspException(MWeb.DSP_UNKNOWN_ATTRIBUTE_VALUE,
					new Object[] { this, "items", Integer.valueOf(ac.getLineNumber()) });
		}

		if (_var != null)
			ac.setAttribute(_var, old1, ActionContext.PAGE_SCOPE);
		if (_varStatus != null)
			ac.setAttribute(_varStatus, old2, ActionContext.PAGE_SCOPE);
	}

	private void renderWith(ActionContext ac, Status st) throws DspException, IOException {
		final StringWriter out = getFragmentOut(ac, _trim);
		for (int j = _beg; j <= _end; ++j) {
			final Object val = Integer.valueOf(j);
			if (_var != null)
				ac.setAttribute(_var, val, ActionContext.PAGE_SCOPE);
			if (st != null)
				st.update(j, val);
			renderFragment(ac, out, _trim);
		}
		if (out != null)
			ac.getOut().write(out.toString());
	}

	private void renderWith(ActionContext ac, Status st, ListIterator it) throws DspException, IOException {
		final StringWriter out = getFragmentOut(ac, _trim);
		for (int j = 0, cnt = _end - _beg + 1; it.hasNext() && --cnt >= 0; ++j) {
			final Object val = it.next();
			if (_var != null)
				ac.setAttribute(_var, val, ActionContext.PAGE_SCOPE);
			if (st != null)
				st.update(j, val);
			renderFragment(ac, out, _trim);
		}
		if (out != null)
			ac.getOut().write(out.toString());
	}

	private void renderWith(ActionContext ac, Status st, Iterator it) throws DspException, IOException {
		final StringWriter out = getFragmentOut(ac, _trim);

		for (int j = 0; ++j <= _beg && it.hasNext();)
			it.next();

		for (int j = 0, cnt = _end - _beg + 1; it.hasNext() && --cnt >= 0; ++j) {
			final Object val = it.next();
			if (_var != null)
				ac.setAttribute(_var, val, ActionContext.PAGE_SCOPE);
			if (st != null)
				st.update(j, val);
			renderFragment(ac, out, _trim);
		}
		if (out != null)
			ac.getOut().write(out.toString());
	}

	private void renderWith(ActionContext ac, Status st, Enumeration enm) throws DspException, IOException {
		final StringWriter out = getFragmentOut(ac, _trim);

		for (int j = 0; ++j <= _beg && enm.hasMoreElements();)
			enm.nextElement();

		for (int j = 0, cnt = _end - _beg + 1; enm.hasMoreElements() && --cnt >= 0; ++j) {
			final Object val = enm.nextElement();
			if (_var != null)
				ac.setAttribute(_var, val, ActionContext.PAGE_SCOPE);
			if (st != null)
				st.update(j, val);
			renderFragment(ac, out, _trim);
		}
		if (out != null)
			ac.getOut().write(out.toString());
	}

	private void renderWith(ActionContext ac, Status st, Object[] ary) throws DspException, IOException {
		final StringWriter out = getFragmentOut(ac, _trim);
		for (int j = _beg; j < ary.length && j <= _end; ++j) {
			final Object val = ary[j];
			if (_var != null)
				ac.setAttribute(_var, val, ActionContext.PAGE_SCOPE);
			if (st != null)
				st.update(j, val);
			renderFragment(ac, out, _trim);
		}
		if (out != null)
			ac.getOut().write(out.toString());
	}

	private void renderWith(ActionContext ac, Status st, int[] ary) throws DspException, IOException {
		final StringWriter out = getFragmentOut(ac, _trim);
		for (int j = _beg; j < ary.length && j <= _end; ++j) {
			final Object val = Integer.valueOf(ary[j]);
			if (_var != null)
				ac.setAttribute(_var, val, ActionContext.PAGE_SCOPE);
			if (st != null)
				st.update(j, val);
			renderFragment(ac, out, _trim);
		}
		if (out != null)
			ac.getOut().write(out.toString());
	}

	private void renderWith(ActionContext ac, Status st, short[] ary) throws DspException, IOException {
		final StringWriter out = getFragmentOut(ac, _trim);
		for (int j = _beg; j < ary.length && j <= _end; ++j) {
			final Object val = Short.valueOf(ary[j]);
			if (_var != null)
				ac.setAttribute(_var, val, ActionContext.PAGE_SCOPE);
			if (st != null)
				st.update(j, val);
			renderFragment(ac, out, _trim);
		}
		if (out != null)
			ac.getOut().write(out.toString());
	}

	private void renderWith(ActionContext ac, Status st, long[] ary) throws DspException, IOException {
		final StringWriter out = getFragmentOut(ac, _trim);
		for (int j = _beg; j < ary.length && j <= _end; ++j) {
			final Object val = Long.valueOf(ary[j]);
			if (_var != null)
				ac.setAttribute(_var, val, ActionContext.PAGE_SCOPE);
			if (st != null)
				st.update(j, val);
			renderFragment(ac, out, _trim);
		}
		if (out != null)
			ac.getOut().write(out.toString());
	}

	private void renderWith(ActionContext ac, Status st, char[] ary) throws DspException, IOException {
		final StringWriter out = getFragmentOut(ac, _trim);
		for (int j = _beg; j < ary.length && j <= _end; ++j) {
			final Object val = Character.valueOf(ary[j]);
			if (_var != null)
				ac.setAttribute(_var, val, ActionContext.PAGE_SCOPE);
			if (st != null)
				st.update(j, val);
			renderFragment(ac, out, _trim);
		}
		if (out != null)
			ac.getOut().write(out.toString());
	}

	private void renderWith(ActionContext ac, Status st, byte[] ary) throws DspException, IOException {
		final StringWriter out = getFragmentOut(ac, _trim);
		for (int j = _beg; j < ary.length && j <= _end; ++j) {
			final Object val = Byte.valueOf(ary[j]);
			if (_var != null)
				ac.setAttribute(_var, val, ActionContext.PAGE_SCOPE);
			if (st != null)
				st.update(j, val);
			renderFragment(ac, out, _trim);
		}
		if (out != null)
			ac.getOut().write(out.toString());
	}

	private void renderWith(ActionContext ac, Status st, float[] ary) throws DspException, IOException {
		final StringWriter out = getFragmentOut(ac, _trim);
		for (int j = _beg; j < ary.length && j <= _end; ++j) {
			final Object val = Float.valueOf(ary[j]);
			if (_var != null)
				ac.setAttribute(_var, val, ActionContext.PAGE_SCOPE);
			if (st != null)
				st.update(j, val);
			renderFragment(ac, out, _trim);
		}
		if (out != null)
			ac.getOut().write(out.toString());
	}

	private void renderWith(ActionContext ac, Status st, double[] ary) throws DspException, IOException {
		final StringWriter out = getFragmentOut(ac, _trim);
		for (int j = _beg; j < ary.length && j <= _end; ++j) {
			final Object val = Double.valueOf(ary[j]);
			if (_var != null)
				ac.setAttribute(_var, val, ActionContext.PAGE_SCOPE);
			if (st != null)
				st.update(j, val);
			renderFragment(ac, out, _trim);
		}
		if (out != null)
			ac.getOut().write(out.toString());
	}

	private void renderWith(ActionContext ac, Status st, String txt) throws DspException, IOException {
		final StringBuffer sb = new StringBuffer();
		int idx = 0;
		final StringWriter out = getFragmentOut(ac, _trim);
		for (int j = _beg, len = txt.length(); j < len && j <= _end; ++j) {
			char cc = txt.charAt(j);
			if (cc == ',') {
				final Object val = sb.toString();
				if (_var != null)
					ac.setAttribute(_var, val, ActionContext.PAGE_SCOPE);
				if (st != null)
					st.update(idx++, val);
				renderFragment(ac, out, _trim);
				sb.setLength(0);
			} else if (cc == '\\' && j + 1 < len) {
				cc = txt.charAt(j + 1);
				switch (cc) {
				case 'n':
					cc = '\n';
					break;
				case 'r':
					cc = '\r';
					break;
				case 't':
					cc = '\t';
					break;
				case 'b':
					cc = '\b';
					break;
				}
			}
			sb.append(cc);
		}
		if (sb.length() > 0) {
			final Object val = sb.toString();
			if (_var != null)
				ac.setAttribute(_var, val, ActionContext.PAGE_SCOPE);
			if (st != null)
				st.update(idx++, val);
			renderFragment(ac, out, _trim);
		}
		if (out != null)
			ac.getOut().write(out.toString());
	}

	public String toString() {
		return "forEach";
	}

	private static class Status implements LoopStatus {
		private int _j;
		private Object _cur;

		public int getIndex() {
			return _j;
		}

		public Object getCurrent() {
			return _cur;
		}

		private void update(int j, Object cur) {
			_j = j;
			_cur = cur;
		}
	}
}
