/* Breadcrumb.java

	Purpose:

	Description:

	History:
		Wed Apr 22 2026, Created by yuehfeng

Copyright (C) 2026 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
package org.zkoss.zul;

import org.zkoss.lang.Objects;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zul.impl.XulElement;

/**
 * A breadcrumb navigation. Contains an ordered list of {@link Breadcrumbitem}.
 *
 * <p>Only {@link Breadcrumbitem} is accepted as a child. The component renders a
 * separator between adjacent items, and can collapse the middle items behind an
 * ellipsis button (see {@link #setMaxItems}).
 * Adding or removing a child re-renders the whole breadcrumb.
 *
 * <p>Default {@link #getZclass}: "z-breadcrumb".
 *
 * @author yuehfeng
 * @since 11.0.0
 */
public class Breadcrumb extends XulElement {
	private static final long serialVersionUID = 6240578539271280834L;
	private String _separator = "/";
	private int _maxItems = 0;

	/** Creates an empty breadcrumb.
	 */
	public Breadcrumb() {
	}

	/** Returns the separator between items.
	 * <p>Default: "/".
	 * @return the separator text, or an icon spec of the form {@code icon:<sclass>};
	 * never null or empty
	 * @see #setSeparator
	 */
	public String getSeparator() {
		return _separator;
	}

	/** Sets the separator.
	 * <p>The separator is also accepted in icon form, such as
	 * "icon:z-icon-chevron-right": the text after {@code icon:} is used as the
	 * CSS class of an {@code <i>} element rendered as the separator.
	 * Any other value is shown as plain text.
	 * <p>If the separator is changed, it is sent to the client with
	 * {@link #smartUpdate}, which re-renders the breadcrumb.
	 * @param separator the separator; null or an empty string resets it to "/"
	 * @see #getSeparator
	 */
	public void setSeparator(String separator) {
		if (separator == null || separator.isEmpty())
			separator = "/";
		if (!Objects.equals(_separator, separator)) {
			_separator = separator;
			smartUpdate("separator", _separator);
		}
	}

	/** Returns the maximum number of items to display before collapsing.
	 * <p>Default: 0 (no limit).
	 * @return the maximum number of items, or 0 if no limit
	 * @see #setMaxItems
	 */
	public int getMaxItems() {
		return _maxItems;
	}

	/** Sets the maximum number of items to display before collapsing.
	 * <p>If there are more items than this value, the client keeps the first
	 * item and the last {@code maxItems - 1} items, hides the ones in between and
	 * shows an ellipsis button instead. Clicking the button reveals all items
	 * until the breadcrumb is re-rendered.
	 * <p>Use {@code 0} to disable collapse (default). A non-zero value must
	 * be {@code >= 2} — the collapse always keeps the first and last item, so
	 * {@code maxItems = 1} cannot actually hide anything and is rejected.
	 * <p>If the value is changed, it is sent to the client with
	 * {@link #smartUpdate}, which re-renders the breadcrumb.
	 * @param maxItems the maximum number of items, or 0 for no limit
	 * @throws WrongValueException if {@code maxItems} is negative or equal to 1.
	 * @see #getMaxItems
	 */
	public void setMaxItems(int maxItems) {
		if (maxItems < 0)
			throw new WrongValueException("maxItems cannot be negative: " + maxItems);
		if (maxItems == 1)
			throw new WrongValueException(
					"maxItems must be 0 (unlimited) or >= 2 — got 1, "
					+ "which cannot collapse below the first+last pair");
		if (_maxItems != maxItems) {
			_maxItems = maxItems;
			smartUpdate("maxItems", _maxItems);
		}
	}

	@Override
	public String getZclass() {
		return _zclass == null ? "z-breadcrumb" : _zclass;
	}

	@Override
	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);
		if (!"/".equals(_separator))
			render(renderer, "separator", _separator);
		if (_maxItems != 0)
			render(renderer, "maxItems", _maxItems);
	}

	@Override
	public void beforeChildAdded(Component child, Component refChild) {
		if (!(child instanceof Breadcrumbitem))
			throw new UiException("Unsupported child for breadcrumb: " + child);
		super.beforeChildAdded(child, refChild);
	}

	@Override
	public void onChildAdded(Component child) {
		super.onChildAdded(child);
		// Re-render so the client _applyCollapse re-evaluates ellipsis placement
		// against the new item count.
		invalidate();
	}

	@Override
	public void onChildRemoved(Component child) {
		super.onChildRemoved(child);
		invalidate();
	}
}
