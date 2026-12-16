/* Paging.java

{{IS_NOTE
	Purpose:
		
	Description:
		
	History:
		Thu Aug 17 15:26:06     2006, Created by tomyeh
}}IS_NOTE

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
}}IS_RIGHT
*/
package org.zkoss.zul;

import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.event.PagingEvent;
import org.zkoss.zul.event.ZulEvents;
import org.zkoss.zul.ext.Paginal;
import org.zkoss.zul.impl.XulElement;

/**
 * A paging control: it splits a number of items ({@link #setTotalSize}) into
 * pages of {@link #getPageSize} items, shows which page is active, and lets the
 * user move to another page, which sends an onPaging event
 * ({@link org.zkoss.zul.event.PagingEvent}).
 *
 * <p>A {@link Grid}, {@link Listbox} or {@link Tree} in the "paging" mold creates
 * its own paging control. To place the control elsewhere, or to share it, declare
 * a paging component and pass it to the mesh with {@code paginal}; the mesh then
 * keeps the total size and the active page up to date.
 *
 * <p>Example, where two grids share one paging control:
 * <pre>{@code
 * <paging id="pg" pageSize="4"/>
 * <grid mold="paging" paginal="${pg}">
 *   <columns>
 *     <column label="Left"/>
 *     <column label="Right"/>
 *   </columns>
 *   <rows>
 *     <row>
 *       <label value="Item 1.1"/>
 *       <label value="Item 1.2"/>
 *     </row>
 *   </rows>
 * </grid>
 * <grid mold="paging" paginal="${pg}"><!-- columns and rows --></grid>
 * }</pre>
 *
 * <p>Without a mesh, set the total size yourself and listen to onPaging to show
 * the items of the active page.
 *
 * <p>Available molds: "default" and "os".
 *
 * <p>Default {@link #getZclass}: "z-paging" (since 3.5.0).
 *
 * @author tomyeh
 * @see Grid#setPaginal
 * @see Listbox#setPaginal
 * @see Tree#setPaginal
 */
public class Paging extends XulElement implements Paginal {
	private int _pgsz = 20;
	private int _ttsz = 0;
	private int _npg = 1;
	private int _actpg = 0;
	/** # of page anchors are visible */
	private int _pginc = 10;
	/** Whether to hide automatically if only one page is available. */
	private boolean _autohide;
	private boolean _detailed;

	private boolean _disabled;

	static {
		addClientEvent(Paging.class, ZulEvents.ON_PAGING, CE_IMPORTANT);
	}

	/**
	 * Constructs a paging control with no items.
	 */
	public Paging() {
	}

	/**
	 * Constructs a paging control with the total number of items and the page size.
	 * @param totalsz the total number of items
	 * @param pagesz the number of items in each page
	 * @throws WrongValueException if totalsz is negative, or pagesz is 0 or negative
	 */
	public Paging(int totalsz, int pagesz) {
		this();
		setTotalSize(totalsz);
		setPageSize(pagesz);
	}

	/**
	 * Returns the number of items in each page.
	 *
	 * <p>Default: 20.
	 */
	public int getPageSize() {
		return _pgsz;
	}

	/**
	 * Sets the number of items in each page. The page count is recalculated, and
	 * the active page moves to the last page if it is now past the end.
	 * @param size the number of items in each page
	 * @throws WrongValueException if size is 0 or negative
	 * @see #getPageSize
	 */
	public void setPageSize(int size) throws WrongValueException {
		if (size <= 0)
			throw new WrongValueException("positive only");

		if (_pgsz != size) {
			_pgsz = size;
			smartUpdate("pageSize", _pgsz);
			updatePageNum();
			// B50-ZK-345: speed up onPagingImpl to surpass onInitRender
			Events.postEvent(10001, new PagingEvent("onPagingImpl", this, _actpg));
			//onPagingImpl is used for implementation purpose only
		}
	}

	/**
	 * Returns the total number of items.
	 *
	 * <p>Default: 0.
	 */
	public int getTotalSize() {
		return _ttsz;
	}

	/**
	 * Sets the total number of items. The page count is recalculated, and the
	 * active page moves to the last page if it is now past the end.
	 * @param size the total number of items
	 * @throws WrongValueException if size is negative
	 * @see #getTotalSize
	 */
	public void setTotalSize(int size) throws WrongValueException {
		if (size < 0)
			throw new WrongValueException("non-negative only");

		if (_ttsz != size) {
			_ttsz = size;
			smartUpdate("totalSize", _ttsz);
			updatePageNum();
		}
	}

	private void updatePageNum() {
		int v = (_ttsz - 1) / _pgsz + 1;
		if (v == 0)
			v = 1;
		if (v != _npg) {
			_npg = v;
			smartUpdate("pageCount", _npg);
			if (_actpg >= _npg) {
				_actpg = _npg - 1;
				smartUpdate("activePage", _actpg);
			}
		}
	}

	/**
	 * Returns the number of pages; it is at least 1.
	 */
	public int getPageCount() {
		return _npg;
	}

	/**
	 * Returns the index of the active page, starting at 0. The browser shows the
	 * page number starting at 1.
	 *
	 * <p>Default: 0.
	 */
	public int getActivePage() {
		return _actpg;
	}

	/**
	 * Sets the active page. The index starts at 0, while the browser shows the page
	 * number starting at 1. It does not send an onPaging event.
	 * @param pg the index of the page, starting at 0
	 * @throws WrongValueException if pg is negative or not less than {@link #getPageCount}
	 * @see #getActivePage
	 */
	public void setActivePage(int pg) throws WrongValueException {
		if (pg >= _npg || pg < 0)
			throw new WrongValueException("Unable to set active page to " + pg + " since only " + _npg + " pages");
		if (_actpg != pg) {
			_actpg = pg;
			smartUpdate("activePage", pg);
			Events.postEvent(new PagingEvent("onPagingImpl", this, _actpg));
			//onPagingImpl is used for implementation purpose only
		}
	}

	/**
	 * Returns the number of page links shown in the "os" mold.
	 *
	 * <p>Default: 10 (on mobile devices the browser shows 5 unless a value other than 10 is set).
	 */
	public int getPageIncrement() {
		return _pginc;
	}

	/**
	 * Sets the number of page links shown in the "os" mold.
	 * @param pginc the number of page links
	 * @throws WrongValueException if pginc is 0 or negative
	 * @see #getPageIncrement
	 */
	public void setPageIncrement(int pginc) throws WrongValueException {
		if (pginc <= 0)
			throw new WrongValueException("Nonpositive is not allowed: " + pginc);
		if (_pginc != pginc) {
			_pginc = pginc;
			smartUpdate("pageIncrement", pginc);
		}
	}

	/**
	 * Returns whether to show the total number of items and the range of items in
	 * the active page.
	 *
	 * <p>Default: false.
	 */
	public boolean isDetailed() {
		return _detailed;
	}

	/**
	 * Sets whether to show the total number of items and the range of items in
	 * the active page.
	 * @param detailed whether to show the details
	 * @see #isDetailed
	 */
	public void setDetailed(boolean detailed) {
		if (_detailed != detailed) {
			_detailed = detailed;
			smartUpdate("detailed", detailed);
		}
	}

	/**
	 * Returns whether to hide this component when there is only one page.
	 *
	 * <p>Default: false.
	 */
	public boolean isAutohide() {
		return _autohide;
	}

	/**
	 * Sets whether to hide this component when there is only one page.
	 * @param autohide whether to hide it with only one page
	 * @see #isAutohide
	 */
	public void setAutohide(boolean autohide) {
		if (_autohide != autohide) {
			_autohide = autohide;
			smartUpdate("autohide", autohide);
		}
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		if (_ttsz != 0)
			renderer.render("totalSize", _ttsz);
		if (_pgsz != 20)
			renderer.render("pageSize", _pgsz);
		if (_actpg != 0)
			renderer.render("activePage", _actpg);
		if (_npg != 1)
			renderer.render("pageCount", _npg);
		if (_pginc != 10)
			renderer.render("pageIncrement", _pginc);
		render(renderer, "detailed", _detailed);
		render(renderer, "autohide", isAutohide());
		render(renderer, "disabled", _disabled);
	}

	public String getZclass() {
		return _zclass == null ? "z-paging" : _zclass;
	}

	/**
	 * Returns whether this component is visible: false if it is hidden, or if
	 * {@link #isAutohide} is true and there is only one page.
	 */
	public boolean isVisible() {
		return super.isVisible() && (_npg > 1 || !_autohide);
	}

	protected boolean isChildable() {
		return false;
	}

	/**
	 * Processes an AU request.
	 *
	 * <p>Default: in addition to what {@link XulElement#service(org.zkoss.zk.au.AuRequest, boolean)}
	 * handles, it handles onPaging: it sets the active page and posts the
	 * {@link org.zkoss.zul.event.PagingEvent}.
	 * @since 5.0.0
	 */
	public void service(org.zkoss.zk.au.AuRequest request, boolean everError) {
		final String name = request.getCommand();
		if (name.equals(ZulEvents.ON_PAGING)) {
			PagingEvent evt = PagingEvent.getPagingEvent(request);
			setActivePage(evt.getActivePage());
			Events.postEvent(evt);
		} else
			super.service(request, everError);
	}

	/**
	 * Returns whether this component is disabled, so the user cannot change the page.
	 *
	 * <p>Default: false.
	 * @since 8.0.3
	 */
	public boolean isDisabled() {
		return _disabled;
	}

	/**
	 * Sets whether this component is disabled, so the user cannot change the page.
	 * @param disabled whether to disable it
	 * @see #isDisabled
	 * @since 8.0.3
	 */
	public void setDisabled(boolean disabled) {
		if (_disabled != disabled) {
			_disabled = disabled;
			smartUpdate("disabled", _disabled);
		}
	}
}
