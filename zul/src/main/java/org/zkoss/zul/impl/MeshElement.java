/* MeshElement.java

{{IS_NOTE
	Purpose:
		
	Description:
		
	History:
		Feb 11, 2011 5:48:26 PM, Created by henrichen
}}IS_NOTE

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/

package org.zkoss.zul.impl;

import org.zkoss.lang.Objects;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zul.Paging;
import org.zkoss.zul.ext.Paginal;
import org.zkoss.zul.ext.Paginated;

/**
 * The base class of the components that show their items in rows under a row of
 * column headers, such as {@link org.zkoss.zul.Grid}, {@link org.zkoss.zul.Listbox}
 * and {@link org.zkoss.zul.Tree}. It controls how the columns share the width
 * ({@link #setSpan(String)}, {@link #setSizedByContent}) and the paging of the
 * {@code paging} mold ({@link #setPageSize}, {@link #setAutopaging},
 * {@link #setPagingPosition}).
 *
 * @author henrichen
 * @since 5.0.6
 */
public abstract class MeshElement extends XulElement implements Paginated {
	private String _span;
	private boolean _sizedByContent;
	private boolean _autopaging;
	private String _pagingPosition = "bottom";

	/**
	 * Returns the column span hint of this component: which column, or with "true"
	 * every column, grows to fill the width that the columns leave empty.
	 * <p>Default: null (no column spans).
	 * @return the column span hint
	 * @since 5.0.6
	 * @see #setSpan(String)
	 */
	public String getSpan() {
		return _span;
	}

	/**
	 * Sets the column span hint of this component.
	 * <p>A number gives the 0-based index of the column that receives the width the
	 * columns leave empty: "0" gives it to the first column, "1" to the second, and
	 * so on. The spanning column grows to fill that width.</p>
	 * <p>"true" spans ALL columns, in proportion to their original widths, while
	 * null or "false" spans no column.</p>
	 * <p>Note that span matters only if the columns leave some width empty.</p>
	 *
	 * @param span the column span hint: a column index, "true", "false" or null
	 * @since 5.0.6
	 * @see #getSpan
	 * @see #setSpan(boolean)
	 */
	public void setSpan(String span) {
		if (!Objects.equals(_span, span)) {
			_span = span;
			smartUpdate("span", span);
		}
	}

	/**
	 * Sets whether to give the width the columns leave empty to ALL columns, in
	 * proportion to their widths. True sets {@link #getSpan} to "true"; false sets it
	 * to "false", unless it is null, which it leaves null. Either way {@link #isSpan}
	 * then returns the given value.
	 * <p>Note that span matters only if the columns leave some width empty.</p>
	 * @param span true to span all columns so they fill the whole width of the
	 * component; false to span no column
	 * @since 5.0.5
	 * @see #isSpan
	 */
	public void setSpan(boolean span) {
		if ((span && !"true".equals(_span)) || (!span && _span != null && !"false".equals(_span))) {
			_span = span ? "true" : "false";
			smartUpdate("span", span);
		}
	}

	/**
	 * Returns whether any column spans, that is, whether {@link #getSpan} is
	 * neither null nor "false".
	 * <p>Default: false.</p>
	 * @return whether a column receives the width the columns leave empty
	 * @since 5.0.5
	 * @see #getSpan
	 * @see #setSpan(boolean)
	 * @see #setSpan(String)
	 */
	public boolean isSpan() {
		return _span != null && !"false".equals(_span);
	}

	/**
	 * Sets whether each column is as wide as its content; it is the same as setting
	 * {@code hflex="min"} on each column.
	 * @param byContent true to size the columns by their content
	 * @since 5.0.0
	 * @see #isSizedByContent
	 */
	public void setSizedByContent(boolean byContent) {
		if (_sizedByContent != byContent) {
			_sizedByContent = byContent;
			smartUpdate("sizedByContent", byContent);
		}
	}

	/**
	 * Returns whether each column is as wide as its content.
	 * <p>Default: false.
	 * <p>For backward compatibility, the custom attribute {@code sized-by-content}, if
	 * present, decides instead ("true" means true), and otherwise the custom attribute
	 * {@code fixed-layout} ("true" means false).
	 * @return true if each column is as wide as its content
	 * @since 5.0.0
	 * @see #setSizedByContent
	 */
	public boolean isSizedByContent() {
		String s = (String) getAttribute("sized-by-content"); //backward-compatibility
		if (s == null) {
			s = (String) getAttribute("fixed-layout"); //backward-compatibility
			return s != null ? !"true".equalsIgnoreCase(s) : _sizedByContent;
		} else
			return "true".equalsIgnoreCase(s);
	}

	/**
	 * Sets whether the page size follows the height of this component in the
	 * {@code paging} mold.
	 * @param autopaging true to turn on auto-paging
	 * @since 5.0.2
	 * @see #isAutopaging
	 */
	public void setAutopaging(boolean autopaging) {
		if (_autopaging != autopaging) {
			_autopaging = autopaging;
			smartUpdate("autopaging", autopaging);
		}
	}

	/**
	 * Returns whether the page size follows the height of this component in the
	 * {@code paging} mold. If true, {@link #setPageSize} is ignored; the page size
	 * is computed from the height of this component, and computed again when the
	 * height changes.
	 * <p>Note: for performance, auto-paging does not support
	 * {@link org.zkoss.zul.Detail} components.
	 * <p>Default: false.
	 * @return whether auto-paging is turned on
	 * @since 5.0.2
	 * @see #setAutopaging
	 */
	public boolean isAutopaging() {
		return _autopaging;
	}

	/**
	 * Sets where the paging of this component is placed.
	 * It matters only in the {@code paging} mold.
	 * @param pagingPosition "bottom", "top" or "both"
	 * @throws WrongValueException if {@code pagingPosition} is null or none of the above
	 * @since 3.0.4
	 * @see #getPagingPosition
	 */
	public void setPagingPosition(String pagingPosition) {
		if (pagingPosition == null || (!pagingPosition.equals("top") && !pagingPosition.equals("bottom")
				&& !pagingPosition.equals("both")))
			throw new WrongValueException("Unsupported position : " + pagingPosition);
		if (!Objects.equals(_pagingPosition, pagingPosition)) {
			_pagingPosition = pagingPosition;
			smartUpdate("pagingPosition", pagingPosition);
		}
	}

	/** The paging child a mesh element creates in the {@code paging} mold. Internal use only.
	 * @hidden
	 */
	protected static class InternalPaging extends Paging {
		private boolean autohideModify = false;

		/** Creates a paging that follows {@link MeshElement#isAutohidePaging} until
		 * {@link #setAutohide} is called.
		 */
		public InternalPaging() {
		}

		public boolean isAutohide() {
			if (!autohideModify)
				return ((MeshElement) getParent()).isAutohidePaging();
			else
				return super.isAutohide();
		}

		public void setAutohide(boolean autohide) {
			autohideModify = true;
			super.setAutohide(autohide);
		}

		/** Returns whether {@link #setAutohide} has been called on this paging.
		 * @return true if this paging keeps its own autohide value
		 */
		public boolean isAutohideModify() {
			return autohideModify;
		}

	}

	/** Returns whether the paging this component creates hides itself when there is only one page,
	 * unless {@link Paging#setAutohide} was called on it.
	 * @return whether to hide the paging when there is only one page
	 */
	protected abstract boolean isAutohidePaging();

	/**
	 * Returns where the paging of this component is placed: "bottom", "top" or "both".
	 * It matters only in the {@code paging} mold.
	 * <p>Default: "bottom".
	 * @since 3.0.4
	 * @see #setPagingPosition
	 */
	public String getPagingPosition() {
		return _pagingPosition;
	}

	/** Returns the paginal that controls the paging of this component: the paging
	 * child in the {@code paging} mold, or the external paginal given to this component.
	 * @return the paginal (never null)
	 * @throws IllegalStateException if there is no paginal
	 */
	protected abstract Paginal pgi();

	/** Returns the page size, that is, the number of rows per page.
	 * @return the number of rows per page
	 * @exception IllegalStateException if there is no paginal, that is,
	 * the mold is not {@code paging} and no external paginal is given
	 * @see #setPageSize
	 */
	public int getPageSize() {
		return pgi().getPageSize();
	}

	/** Sets the page size, that is, the number of rows per page.
	 * @param pgsz the number of rows per page
	 * @exception WrongValueException if the paginal rejects {@code pgsz};
	 * {@link org.zkoss.zul.Paging} rejects a value that is not positive
	 * @exception IllegalStateException if there is no paginal, that is,
	 * the mold is not {@code paging} and no external paginal is given
	 * @see #getPageSize
	 */
	public void setPageSize(int pgsz) throws WrongValueException {
		pgi().setPageSize(pgsz);
	}

	/** Returns the number of pages.
	 * Note: there is at least one page, even with no item at all.
	 * @return the number of pages; at least one
	 * @exception IllegalStateException if there is no paginal
	 * @since 3.0.4
	 */
	public int getPageCount() {
		return pgi().getPageCount();
	}

	/** Returns the index of the active page, starting from 0.
	 * @return the index of the active page, starting from 0
	 * @exception IllegalStateException if there is no paginal
	 * @since 3.0.4
	 * @see #setActivePage
	 */
	public int getActivePage() {
		return pgi().getActivePage();
	}

	/** Sets the active page.
	 * @param pg the index of the page, starting from 0
	 * @exception WrongValueException if {@code pg} is negative or not less than {@link #getPageCount}
	 * @exception IllegalStateException if there is no paginal
	 * @since 3.0.4
	 * @see #getActivePage
	 */
	public void setActivePage(int pg) throws WrongValueException {
		pgi().setActivePage(pg);
	}

	boolean isNativeScrollbar() {
		// ZK-3311: Native scrollbar is not the default setting for mobile browsers
		return Utils.testAttribute(this, "org.zkoss.zul.nativebar", true, true);
	}

	/**
	 * Returns whether the paging of this component is disabled.
	 * <p>Default: false.
	 * @return whether the paging is disabled
	 * @exception IllegalStateException if there is no paginal
	 * @since 8.0.3
	 * @see #setPagingDisabled
	 */
	public boolean isPagingDisabled() {
		return pgi().isDisabled();
	}

	/**
	 * Sets whether the paging of this component is disabled.
	 * @param pagingDisabled true to disable the paging
	 * @exception IllegalStateException if there is no paginal
	 * @since 8.0.3
	 * @see #isPagingDisabled
	 */
	public void setPagingDisabled(boolean pagingDisabled) {
			pgi().setDisabled(pagingDisabled);
	}

	/**
	 * Checks that neither vflex nor height is set, before a subclass sets its rows.
	 * @throws UiException if vflex or height is set
	 */
	protected void checkBeforeSetRows() throws UiException { //ZK-4296: Error indicating incorrect usage when using both vflex and rows
		if (this.getVflex() != null)
			throw new UiException("Not allowed to set rows and vflex at the same time");
		
		if (this.getHeight() != null)
			throw new UiException("Not allowed to set rows and height at the same time");
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);
		if (isSizedByContent())
			renderer.render("sizedByContent", true);
		if (_span != null)
			renderer.render("span", _span);
		if (isAutopaging())
			renderer.render("autopaging", true);
		if (!"bottom".equals(_pagingPosition))
			render(renderer, "pagingPosition", _pagingPosition);

		if (!isNativeScrollbar())
			renderer.render("_nativebar", false);
	}

	/** The name of the attribute that, while present, turns off CSS flex for this
	 * component; an {@link org.zkoss.zul.Auxhead} sets it. Internal use only.
	 */
	public static final String CSS_FLEX_AUTO_DISABLED_COUNT = "org.zkoss.zul.css.flex.autoDisabledCount";

	/** Returns false while the attribute {@link #CSS_FLEX_AUTO_DISABLED_COUNT} is present;
	 * otherwise, as {@link org.zkoss.zk.ui.HtmlBasedComponent#evalCSSFlex} does.
	 */
	@Override
	public boolean evalCSSFlex() {
		if (this.hasAttribute(CSS_FLEX_AUTO_DISABLED_COUNT))
			return false;
		return super.evalCSSFlex();
	}
}
