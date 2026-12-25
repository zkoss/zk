/* Img.java

	Purpose:

	Description:

	History:
		Tue Sep 20 15:13:32     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.web.servlet.dsp.action.html;

import java.io.IOException;

import org.owasp.encoder.Encode;

import org.zkoss.web.mesg.MWeb;
import org.zkoss.web.servlet.dsp.DspException;
import org.zkoss.web.servlet.dsp.action.AbstractAction;
import org.zkoss.web.servlet.dsp.action.ActionContext;

/**
 * Generates the HTML &lt;img&gt; tag.
 *
 * <p>Nothing is generated if the src is null or empty. Otherwise, it throws
 * a DspException if it has nested content.
 *
 * @author tomyeh
 */
public class Img extends AbstractAction {
	private String _id, _onclick;
	private String _src, _height, _width, _border, _hspace, _vspace;
	private String _align, _title, _alt, _sclass, _style;

	/** Returns the id attribute.
	 * Default: null.
	 * @return the id attribute
	 */
	public String getId() {
		return _id;
	}

	/** Sets the id attribute.
	 * @param id the id attribute
	 * @see #getId
	 */
	public void setId(String id) {
		_id = id;
	}

	/** Returns the src (URL).
	 * Default: null.
	 * @return the src
	 */
	public String getSrc() {
		return _src;
	}

	/** Sets the src (URL).
	 * @param src the URL; it is encoded as {@link ActionContext#encodeURL} does
	 * @see #getSrc
	 */
	public void setSrc(String src) {
		_src = src;
	}

	/** Returns the alignment.
	 * Default: null.
	 * @return the alignment
	 */
	public String getAlign() {
		return _align;
	}

	/** Sets the alignment.
	 * @param align the alignment
	 * @see #getAlign
	 */
	public void setAlign(String align) {
		_align = align;
	}

	/** Returns the alt.
	 * Default: null.
	 * @return the alt
	 */
	public String getAlt() {
		return _alt;
	}

	/** Sets the alt.
	 * @param alt the alt text
	 * @see #getAlt
	 */
	public void setAlt(String alt) {
		_alt = alt;
	}

	/** Returns the border.
	 * Default: null.
	 * @return the border
	 */
	public String getBorder() {
		return _border;
	}

	/** Sets the border.
	 * @param border the border
	 * @see #getBorder
	 */
	public void setBorder(String border) {
		_border = border;
	}

	/** Returns the hspace.
	 * Default: null.
	 * @return the hspace
	 */
	public String getHspace() {
		return _hspace;
	}

	/** Sets the hspace.
	 * @param hspace the hspace
	 * @see #getHspace
	 */
	public void setHspace(String hspace) {
		_hspace = hspace;
	}

	/** Returns the vspace.
	 * Default: null.
	 * @return the vspace
	 */
	public String getVspace() {
		return _vspace;
	}

	/** Sets the vspace.
	 * @param vspace the vspace
	 * @see #getVspace
	 */
	public void setVspace(String vspace) {
		_vspace = vspace;
	}

	/** Returns the style class.
	 * Default: null.
	 * @return the style class
	 */
	public String getSclass() {
		return _sclass;
	}

	/** Sets the style class.
	 * @param sclass the style class, which is rendered as the class attribute
	 * @see #getSclass
	 */
	public void setSclass(String sclass) {
		_sclass = sclass;
	}

	/** Returns the style.
	 * Default: null.
	 * @return the style
	 */
	public String getStyle() {
		return _style;
	}

	/** Sets the style.
	 * @param style the style
	 * @see #getStyle
	 */
	public void setStyle(String style) {
		_style = style;
	}

	/** Returns the height.
	 * Default: null.
	 * @return the height
	 */
	public String getHeight() {
		return _height;
	}

	/** Sets the height.
	 * @param height the height
	 * @see #getHeight
	 */
	public void setHeight(String height) {
		_height = height;
	}

	/** Returns the width.
	 * Default: null.
	 * @return the width
	 */
	public String getWidth() {
		return _width;
	}

	/** Sets the width.
	 * @param width the width
	 * @see #getWidth
	 */
	public void setWidth(String width) {
		_width = width;
	}

	/** Returns the title.
	 * Default: null (no title at all).
	 * @return the title
	 */
	public String getTitle() {
		return _title;
	}

	/** Sets the title.
	 * @param title the title
	 * @see #getTitle
	 */
	public void setTitle(String title) {
		_title = title;
	}

	/** Returns the onclick.
	 * Default: null.
	 * @return the onclick
	 */
	public String getOnclick() {
		return _onclick;
	}

	/** Sets the onclick.
	 * @param onclick the onclick script
	 * @see #getOnclick
	 */
	public void setOnclick(String onclick) {
		_onclick = onclick;
	}

	public void render(ActionContext ac, boolean nested) throws DspException, IOException {
		if (!isEffective() || _src == null || _src.length() == 0)
			return;
		if (nested)
			throw new DspException(MWeb.DSP_NESTED_ACTION_NOT_ALLOWED,
					new Object[] { this, Integer.valueOf(ac.getLineNumber()) });

		final StringBuffer sb = new StringBuffer(64).append("<img src=\"").append(
				Encode.forHtmlAttribute(ac.encodeURL(_src))).append('"');
		append(sb, "id", _id);
		append(sb, "height", _height);
		append(sb, "width", _width);
		append(sb, "title", _title);
		append(sb, "align", _align);
		append(sb, "alt", _alt);
		append(sb, "class", _sclass);
		append(sb, "style", _style);
		append(sb, "border", _border);
		append(sb, "hspace", _hspace);
		append(sb, "vspace", _vspace);
		append(sb, "onclick", _onclick);
		sb.append("/>");
		ac.getOut().write(sb.toString());
	}

	public String toString() {
		return "image";
	}
}
