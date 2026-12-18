/* ColSizeEvent.java

	Purpose:

	Description:

	History:
		Thu Dec  7 10:25:43     2006, Created by tomyeh

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul.event;

import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.zkoss.zk.au.AuRequest;
import org.zkoss.zk.au.AuRequests;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.HtmlBasedComponent;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.MouseEvent;

/**
 * Used to notify that the width of a column is changed.
 *
 * <p>When a user drags the border of a sizable column, only the width of the
 * column itself is changed, other columns are not affected.
 *
 * <p>The event is sent to the parent (e.g., {@link org.zkoss.zul.Columns}
 * and {@link org.zkoss.zul.Treecols}).
 *
 * @author tomyeh
 */
public class ColSizeEvent extends Event {
	private final Component _col;
	private final int _icol, _keys;
	private final String _width;
	private final String _oldWd;
	private final String[] _widths;
	private final String[] _oldWds;

	/** Indicates whether the Alt key is pressed.
	 * It might be returned as part of {@link #getKeys}.
	 */
	public static final int ALT_KEY = MouseEvent.ALT_KEY;
	/** Indicates whether the Ctrl key is pressed.
	 * It might be returned as part of {@link #getKeys}.
	 */
	public static final int CTRL_KEY = MouseEvent.CTRL_KEY;
	/** Indicates whether the Shift key is pressed.
	 * It might be returned as part of {@link #getKeys}.
	 */
	public static final int SHIFT_KEY = MouseEvent.SHIFT_KEY;

	/** Converts an AU request to a size event.
	 * <p>If the request carries the widths of all columns, the returned event
	 * provides them (see {@link #getWidth(int)}); otherwise it holds only the
	 * width of the resized column.
	 * @param request the AU request of the onColSize command
	 * @return the size event
	 * @since 5.0.0
	 */
	@SuppressWarnings("unchecked")
	public static final ColSizeEvent getColSizeEvent(AuRequest request) {
		final Map<String, Object> data = request.getData();
		final List<String> wdlist = (List<String>) data.get("widths");
		return wdlist == null
				? new ColSizeEvent(request.getCommand(), request.getComponent(), AuRequests.getInt(data, "index", 0),
						request.getDesktop().getComponentByUuid((String) data.get("column")),
						(String) data.get("width"), AuRequests.parseKeys(data))
				: new ColSizeEvent(request.getCommand(), request.getComponent(), //since 5.0.6, to support fix width of multiple columns
						AuRequests.getInt(data, "index", 0),
						request.getDesktop().getComponentByUuid((String) data.get("column")),
						wdlist.toArray(new String[wdlist.size()]), AuRequests.parseKeys(data));
	}

	/** Constructs an instance of {@link ColSizeEvent} without a new width.
	 * {@link #getWidth()} returns null.
	 *
	 * @param evtnm the event name
	 * @param target the event target, usually the parent of the columns
	 * @param icol the index of the column whose width is changed
	 * @param col the component of the column
	 * @param keys a combination of {@link #CTRL_KEY}, {@link #SHIFT_KEY}
	 * and {@link #ALT_KEY}, or 0
	 * @see #ColSizeEvent(String, Component, int, Component, String, int)
	 */
	public ColSizeEvent(String evtnm, Component target, int icol, Component col, int keys) {
		this(evtnm, target, icol, col, (String) null, keys);
	}

	/**
	 * Constructs an instance of {@link ColSizeEvent}.
	 * <p>The previous width is the width of <code>col</code> when this event
	 * is constructed, or null if it is not an {@link HtmlBasedComponent}.
	 * @param evtnm the event name
	 * @param target the event target, usually the parent of the columns
	 * @param icol the index of the first column whose width is changed.
	 * @param col the component of the column
	 * @param width the width of the column that trigger this event.
	 * @param keys a combination of {@link #CTRL_KEY}, {@link #SHIFT_KEY}
	 * and {@link #ALT_KEY}, or 0
	 * @since 5.0.0
	 */
	public ColSizeEvent(String evtnm, Component target, int icol, Component col, String width, int keys) {
		super(evtnm, target);
		_icol = icol;
		_col = col;
		_keys = keys;
		_width = width;
		_oldWd = col instanceof HtmlBasedComponent ? ((HtmlBasedComponent) col).getWidth() : null;
		_widths = null;
		_oldWds = null;
	}

	/**
	 * Constructs an instance of {@link ColSizeEvent} that provide width of all columns.
	 * <p>The previous widths are those of the children of <code>target</code>
	 * when this event is constructed.
	 * @param evtnm the event name
	 * @param target the event target, usually the parent of the columns
	 * @param icol the index of the column whose width is changed and trigger this event.
	 * @param col the component of the column
	 * @param widths the width of all columns. Its length must be larger than
	 * <code>icol</code> and not smaller than the number of children of
	 * <code>target</code>.
	 * @param keys a combination of {@link #CTRL_KEY}, {@link #SHIFT_KEY}
	 * and {@link #ALT_KEY}, or 0
	 * @since 5.0.6
	 */
	public ColSizeEvent(String evtnm, Component target, int icol, Component col, String[] widths, int keys) {
		super(evtnm, target);
		_icol = icol;
		_col = col;
		_widths = widths;
		_oldWds = new String[_widths.length];
		int j = 0;
		for (Iterator it = target.getChildren().iterator(); it.hasNext(); ++j) {
			final Object header = it.next();
			_oldWds[j] = header instanceof HtmlBasedComponent ? ((HtmlBasedComponent) header).getWidth() : null;
		}
		_width = _widths[icol];
		_oldWd = _oldWds[icol];
		_keys = keys;
	}

	/**
	 * Returns the new width of the column ({@link #getColumn}).
	 * @return the width, or null if the event was constructed without a width
	 * @since 5.0.0
	 */
	public String getWidth() {
		return _width;
	}

	/**
	 * Returns the new width of the specified column index.
	 * <p>It is available only if the event provides the widths of all columns.
	 * @param col the column index
	 * @return the width of the column
	 * @since 5.0.6
	 */
	public String getWidth(int col) {
		return _widths[col];
	}

	/**
	 * Returns the previous width of the column ({@link #getColumn}), i.e. the
	 * width before the new one is applied.
	 * @return the previous width, or null if the column has no width or is not
	 * an {@link HtmlBasedComponent}
	 * @since 5.0.4
	 */
	public String getPreviousWidth() {
		return _oldWd;
	}

	/**
	 * Returns the previous width of the specified column index.
	 * <p>It is available only if the event provides the widths of all columns.
	 * @param col the column index
	 * @return the previous width of the column
	 * @since 5.0.6
	 */
	public String getPreviousWidth(int col) {
		return _oldWds[col];
	}

	/** Returns the index (starting from 0) of the column whose width is changed,
	 * i.e. the index of {@link #getColumn}.
	 * @return the column index
	 */
	public int getColIndex() {
		return _icol;
	}

	/** Returns the column whose width is changed.
	 * @return the column component
	 * @since 3.0.0
	 */
	public Component getColumn() {
		return _col;
	}

	/** Returns what keys were pressed when the column is resized, or 0 if
	 * none of them was pressed.
	 * It is a combination of {@link #CTRL_KEY}, {@link #SHIFT_KEY}
	 * and {@link #ALT_KEY}.
	 * @return the pressed keys, or 0
	 */
	public final int getKeys() {
		return _keys;
	}
}
