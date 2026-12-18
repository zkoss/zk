/* Cell.java

{{IS_NOTE
	Purpose:
		
	Description:
		
	History:
		Aug 31, 2009 4:24:00 PM , Created by jumperchen
}}IS_NOTE

Copyright (C) 2009 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
}}IS_RIGHT
*/
package org.zkoss.zul;

import org.zkoss.lang.Objects;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Page;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zul.impl.XulElement;

/**
 * A table cell (an HTML {@code <td>}) in a {@link Row}, {@link Hbox} or {@link Vbox},
 * used to control the alignment and the column or row span of its content.
 * It must be attached to such a parent before its page is attached.
 *
 * <pre>{@code
 * <row>
 *     <cell colspan="2" align="center"><label value="Spans two columns"/></cell>
 *     <label value="Third column"/>
 * </row>
 * }</pre>
 *
 * <p>Default {@link #getZclass}: "z-cell".
 * @author jumperchen
 * @since 5.0.0
 */
public class Cell extends XulElement {
	private AuxInfo _auxinf;

	/** Returns the horizontal alignment of the content, applied as the CSS
	 * {@code text-align} of the cell.
	 * <p>Default: null, which leaves it to CSS.
	 * @return the alignment, or null if it is left to CSS
	 * @see #setAlign
	 */
	public String getAlign() {
		return _auxinf != null ? _auxinf._align : null;
	}

	/** Sets the horizontal alignment of the content.
	 * @param align a CSS {@code text-align} value, such as "left", "right", "center"
	 * or "justify", or null to leave it to CSS. It is not validated.
	 * @see #getAlign
	 */
	public void setAlign(String align) {
		if (!Objects.equals(getAlign(), align)) {
			initAuxInfoForCell()._align = align;
			smartUpdate("align", getAlign());
		}
	}

	/** Returns the vertical alignment of the content, applied as the CSS
	 * {@code vertical-align} of the cell.
	 * <p>Default: null, which leaves it to CSS.
	 * @return the vertical alignment, or null if it is left to CSS
	 * @see #setValign
	 */
	public String getValign() {
		return _auxinf != null ? _auxinf._valign : null;
	}

	/** Sets the vertical alignment of the content.
	 * @param valign a CSS {@code vertical-align} value, such as "top", "middle",
	 * "bottom" or "baseline", or null to leave it to CSS. It is not validated.
	 * @see #getValign
	 */
	public void setValign(String valign) {
		if (!Objects.equals(getValign(), valign)) {
			initAuxInfoForCell()._valign = valign;
			smartUpdate("valign", getValign());
		}
	}

	/** Returns the number of columns the cell spans, like the {@code colspan}
	 * attribute of an HTML {@code <td>}.
	 * <p>Default: 1.
	 * @return the number of columns the cell spans
	 * @see #setColspan
	 */
	public int getColspan() {
		return _auxinf != null ? _auxinf._colspan : 1;
	}

	/** Sets the number of columns the cell spans.
	 * @param colspan a positive number
	 * @throws WrongValueException if colspan is zero or negative
	 * @see #getColspan
	 */
	public void setColspan(int colspan) throws WrongValueException {
		if (colspan <= 0)
			throw new WrongValueException("Positive only");
		if (getColspan() != colspan) {
			initAuxInfoForCell()._colspan = colspan;
			smartUpdate("colspan", getColspan());
		}
	}

	/** Returns the number of rows the cell spans, like the {@code rowspan}
	 * attribute of an HTML {@code <td>}.
	 * <p>Default: 1.
	 * @return the number of rows the cell spans
	 * @see #setRowspan
	 */
	public int getRowspan() {
		return _auxinf != null ? _auxinf._rowspan : 1;
	}

	/** Sets the number of rows the cell spans.
	 * @param rowspan a positive number
	 * @throws WrongValueException if rowspan is zero or negative
	 * @see #getRowspan
	 */
	public void setRowspan(int rowspan) throws WrongValueException {
		if (rowspan <= 0)
			throw new WrongValueException("Positive only");
		if (getRowspan() != rowspan) {
			initAuxInfoForCell()._rowspan = rowspan;
			smartUpdate("rowspan", getRowspan());
		}
	}

	public String getZclass() {
		return _zclass == null ? "z-cell" : _zclass;
	}

	public Object clone() {
		final Cell clone = (Cell) super.clone();
		if (_auxinf != null)
			clone._auxinf = (AuxInfo) _auxinf.clone();
		return clone;
	}

	/**
	 * Checks the new parent.
	 * @throws UiException if parent is not null and not a {@link Row}, {@link Hbox} or
	 * {@link Vbox}
	 */
	public void beforeParentChanged(Component parent) {
		if (parent != null)
			if (!(parent instanceof Row) && !(parent instanceof Hbox) && !(parent instanceof Vbox))
				throw new UiException("Unsupported parent for cell: " + parent);
		super.beforeParentChanged(parent);
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		if (getColspan() != 1)
			renderer.render("colspan", getColspan());
		if (getRowspan() != 1)
			renderer.render("rowspan", getRowspan());

		renderer.render("align", getAlign());
		renderer.render("valign", getValign());
	}

	/**
	 * Checks that the cell has a parent when it is attached to a page.
	 * @throws UiException if the cell has no parent
	 */
	public void onPageAttached(Page newPage, Page oldPage) {
		super.onPageAttached(newPage, oldPage);
		if (getParent() == null)
			throw new UiException("Cell must be a child of Row, Hbox or Vbox: " + this);
	}

	private AuxInfo initAuxInfoForCell() {
		if (_auxinf == null)
			_auxinf = new AuxInfo();
		return _auxinf;
	}

	@Override
	public boolean evalCSSFlex() {
		return false;
	}

	private static class AuxInfo implements java.io.Serializable, Cloneable {
		private String _align = null;
		private String _valign = null;
		private int _colspan = 1;
		private int _rowspan = 1;

		public Object clone() {
			try {
				return super.clone();
			} catch (CloneNotSupportedException e) {
				throw new InternalError();
			}
		}
	}
}