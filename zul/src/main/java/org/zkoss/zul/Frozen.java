/* Frozen.java

{{IS_NOTE
	Purpose:
		
	Description:
		
	History:
		Sep 2, 2009 9:54:29 AM , Created by jumperchen
}}IS_NOTE

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.util.Map;

import org.zkoss.lang.Objects;
import org.zkoss.zk.au.AuRequests;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.impl.Utils;
import org.zkoss.zul.impl.XulElement;

/**
 * Freezes the leftmost columns ({@link #setColumns}) and, optionally, the
 * rightmost columns ({@link #setRightColumns}) of a {@link Grid}, {@link Listbox}
 * or {@link Tree}, so they stay in place when the user scrolls horizontally,
 * like frozen panes in a spreadsheet.
 *
 * <p>By default it scrolls smoothly, by pixels. Set the custom attribute
 * {@code org.zkoss.zul.frozen.smooth} to false to scroll by whole columns
 * instead, except on mobile devices, which always scroll smoothly; see
 * {@link #isSmooth}.
 *
 * <p>Default {@link #getZclass}: "z-frozen".
 * @author jumperchen
 * @since 5.0.0
 */
public class Frozen extends XulElement {
	static {
		addClientEvent(Frozen.class, Events.ON_SCROLL_POS, CE_DUPLICATE_IGNORE | CE_IMPORTANT); // only used in smooth mold
	}
	private int _columns;
	private int _start;
	/** maintain the number of the visible item in Paging mold. Only in smooth mold */
	private int _currentLeft = 0;
	private int _rightColumns;

	/**
	 * Sets the start position of the horizontal scrolling, in columns.
	 * @param start the column number
	 * @throws WrongValueException if start is negative
	 * @see #getStart
	 */
	public void setStart(int start) {
		if (start < 0)
			throw new WrongValueException("Positive only");
		if (_start != start) {
			_start = start;
			smartUpdate("start", _start);
		}
	}

	/**
	 * Returns the start position of the horizontal scrolling, in columns.
	 *
	 * <p>Default: 0.
	 * @return the start position, in columns
	 */
	public int getStart() {
		return _start;
	}

	/**
	 * Sets the number of columns to freeze, counted from the left.
	 * @param columns the number of columns; 0 for none
	 * @throws WrongValueException if columns is negative
	 * @see #getColumns
	 */
	public void setColumns(int columns) {
		if (columns < 0)
			throw new WrongValueException("Positive only");
		if (_columns != columns) {
			_columns = columns;
			smartUpdate("columns", _columns);
		}
	}

	/**
	 * Returns the number of columns to freeze, counted from the left.
	 *
	 * <p>Default: 0.
	 * @return the number of columns frozen on the left
	 */
	public int getColumns() {
		return _columns;
	}

	/**
	 * Not supported: freezing rows is not implemented.
	 * @param rows the number of rows
	 * @throws UnsupportedOperationException always
	 */
	public void setRows(int rows) {
		throw new UnsupportedOperationException("Unsupported yet!"); //B70-ZK-2879
	}

	/**
	 * Returns the number of rows to freeze. Freezing rows is not implemented,
	 * so it always returns 0.
	 * @return 0, always
	 */
	public int getRows() {
		return 0;
	}

	/**
	 * Returns the number of columns to freeze, counted from the right.
	 * It works only in smooth mode ({@link #isSmooth}).
	 *
	 * <p>Before 11.0.0, it was available only in ZK EE.
	 *
	 * <p>Default: 0.
	 * @return the number of columns frozen on the right
	 * @since 8.6.2
	 */
	public int getRightColumns() {
		return _rightColumns;
	}

	/**
	 * Sets the number of columns to freeze, counted from the right.
	 * It works only in smooth mode ({@link #isSmooth}).
	 *
	 * <p>Before 11.0.0, it was available only in ZK EE.
	 * @param rightColumns the number of columns; 0 for none
	 * @throws WrongValueException if rightColumns is negative
	 * @see #getRightColumns
	 * @since 8.6.2
	 */
	public void setRightColumns(int rightColumns) {
		if (rightColumns < 0)
			throw new WrongValueException("Positive only");
		if (_rightColumns != rightColumns) {
			_rightColumns = rightColumns;
			smartUpdate("rightColumns", _rightColumns);
		}
	}

	/**
	 * Returns whether the frozen columns scroll smoothly, by pixels, rather than by
	 * whole columns. It is set with the custom attribute
	 * {@code org.zkoss.zul.frozen.smooth} on this component or an ancestor, or with
	 * the library property of the same name. On mobile devices the columns always
	 * scroll smoothly, whatever this returns.
	 *
	 * <p>Default: true.
	 * @return true if the frozen columns scroll smoothly
	 * @since 8.5.0
	 */
	public boolean isSmooth() {
		return Utils.testAttribute(this, "org.zkoss.zul.frozen.smooth", true, true);
	}

	public String getZclass() {
		return _zclass == null ? "z-frozen" : _zclass;
	}

	protected void updateByClient(String name, Object value) {
		if ("start".equals(name)) {
			int start = value instanceof Number ? ((Number) value).intValue() : Integer.parseInt(Objects.toString(value));
			if (start < 0)
				throw new WrongValueException("Positive only");
			_start = start;
		} else
			super.updateByClient(name, value);
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);
		if (_columns > 0)
			renderer.render("columns", _columns);
		if (_columns > 0 && _start > 0)
			renderer.render("start", _start);

		//F85-ZK-3525: frozen support smooth mode
		if (!isSmooth()) {
			renderer.render("smooth", false);
		} else {
			renderer.render("currentLeft", _currentLeft);
		}
		if (_rightColumns > 0)
			renderer.render("rightColumns", _rightColumns);
	}

	/**
	 * Processes an AU request. In smooth mode, it handles onScrollPos to keep the
	 * scroll position; other requests are handled by the superclass.
	 */
	public void service(org.zkoss.zk.au.AuRequest request, boolean everError) {
		final String cmd = request.getCommand();
		if (isSmooth() && cmd.equals(Events.ON_SCROLL_POS)) {
			final Map<String, Object> data = request.getData();
			_currentLeft = AuRequests.getInt(data, "left", 0);
		} else
			super.service(request, everError);
	}
}
