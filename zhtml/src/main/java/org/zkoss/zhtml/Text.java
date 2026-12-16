/* Text.java

	Purpose:

	Description:

	History:
		Thu Nov 24 15:17:07     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zhtml;

import java.io.IOException;
import java.io.Writer;
import java.util.HashMap;

import org.owasp.encoder.Encode;

import org.zkoss.lang.Objects;
import org.zkoss.zhtml.impl.PageRenderer;
import org.zkoss.zhtml.impl.TagRenderContext;
import org.zkoss.zk.ui.AbstractComponent;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Execution;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.Page;
import org.zkoss.zk.ui.ext.Includer;
import org.zkoss.zk.ui.ext.RawId;
import org.zkoss.zk.ui.metainfo.LanguageDefinition;
import org.zkoss.zk.ui.sys.BooleanPropertyAccess;
import org.zkoss.zk.ui.sys.HtmlPageRenders;
import org.zkoss.zk.ui.sys.IntegerPropertyAccess;
import org.zkoss.zk.ui.sys.PropertyAccess;
import org.zkoss.zk.ui.sys.StringPropertyAccess;

/**
 * A piece of text in a ZHTML page, which ZK creates for the plain text between the tags.
 *
 * <p>The text is encoded unless {@link #setEncode} is called with {@code false}. When the page is
 * rendered as HTML, the text is written directly into its parent. It is wrapped in a
 * {@code <span>} element instead if it has an id, is not visible, or the language of the page
 * does not render labels as raw text (the {@code xhtml} language does). A text without its own
 * {@code <span>} is updated by redrawing its parent, unless the parent is an
 * {@link Includer}.
 *
 * @author tomyeh
 */
public class Text extends AbstractComponent implements RawId {
	private String _value = "";
	private boolean _encode = true;
	private Integer _tabindex;

	/**
	 * Creates an empty text.
	 */
	public Text() {
	}

	/**
	 * Creates a text with the given value.
	 * @param value the text; {@code null} is taken as an empty string
	 */
	public Text(String value) {
		setValue(value);
	}

	/**
	 * Returns the text.
	 * <p>Default: {@code ""}.
	 * @return the text, never {@code null}
	 */
	public String getValue() {
		return _value;
	}

	/**
	 * Sets the text. If the text is rendered without its own {@code <span>} element, the parent
	 * is redrawn, unless the parent is an {@link Includer}.
	 * @param value the text; {@code null} is taken as an empty string
	 * @see #getValue
	 */
	public void setValue(String value) {
		if (value == null)
			value = "";
		if (!Objects.equals(_value, value)) {
			_value = value;
			if (!invalidateParent())
				smartUpdate("value", _value);
			else
				invalidate();
		}
	}

	/**
	 * Returns the tab order of this text (the {@code tabindex} attribute), or {@code null} if it
	 * is not set.
	 * <p>Default: {@code null}.
	 * @return the tab order, or {@code null} if it is not set
	 * @since 8.0.2
	 */
	public Integer getTabindexInteger() {
		return _tabindex;
	}

	/**
	 * Sets the tab order of this text (the {@code tabindex} attribute).
	 * <p>The attribute is rendered only when the client renders the text in its own {@code <span>};
	 * a text the server writes directly into the page does not carry it.
	 * @param tabindex the tab order, or {@code null} to remove the attribute
	 * @see #getTabindexInteger
	 */
	public void setTabindex(Integer tabindex) {
		if (!Objects.equals(_tabindex, tabindex)) {
			_tabindex = tabindex;
			smartUpdate("tabindex", tabindex);
		}
	}

	private boolean isIdRequired() {
		final Page p = getPage();
		return p == null || !isVisible() || !getId().isEmpty() || !isRawLabel(p);
	}

	private static boolean isRawLabel(Page page) {
		final LanguageDefinition langdef = page.getLanguageDefinition();
		return langdef != null && langdef.isRawLabel();
	}

	/**
	 * Returns whether to encode the text when it is rendered, such as converting {@code <} to
	 * {@code &lt;}.
	 * <p>Default: {@code true}.
	 *
	 * @return {@code true} if the text is encoded when it is rendered
	 * @since 5.0.8
	 */
	public boolean isEncode() {
		return _encode;
	}

	/**
	 * Sets whether to encode the text when it is rendered. It does not update a text already
	 * rendered at the client; the setting applies the next time the text is rendered.
	 * @param encode {@code false} to render the text as HTML
	 * @see #isEncode
	 * @since 5.0.8
	 */
	public void setEncode(boolean encode) {
		_encode = encode;
	}

	/**
	 * Returns the widget class, {@code "zhtml.Text"}.
	 *
	 * @since 5.0.0
	 */
	@Override
	public String getWidgetClass() {
		return "zhtml.Text";
	}

	private boolean invalidateParent() {
		return !(getParent() instanceof Includer) && !isIdRequired();
	}

	@Override
	public void setParent(Component parent) {
		final Component old = getParent();
		if (old != null && old != parent && invalidateParent())
			old.invalidate();

		super.setParent(parent);

		// avoid Includer to invalidate itself in an infinite loop
		if (parent != null && old != parent && invalidateParent())
			parent.invalidate();
	}

	@Override
	public void invalidate() {
		if (!invalidateParent())
			super.invalidate();
		else if (getParent() != null)
			getParent().invalidate();
	}

	@Override
	public void redraw(Writer out) throws IOException {
		final Execution exec = Executions.getCurrent();
		if (!HtmlPageRenders.isDirectContent(exec)) {
			super.redraw(out);
			return;
		}

		final boolean idRequired = isIdRequired();
		if (idRequired) {
			out.write("<span id=\"");
			out.write(getUuid());
			out.write("\">");
		}

		out.write(_encode ? Encode.forHtmlContent(_value) : _value);

		if (idRequired)
			out.write("</span>");

		final TagRenderContext rc = PageRenderer.getTagRenderContext(exec);
		if (rc != null) {
			rc.renderBegin(this, getClientEvents(), getSpecialRendererOutput(this), false);
			rc.renderEnd(this);
		}
	}

	@Override
	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer)
			throws IOException {
		super.renderProperties(renderer);

		render(renderer, "value", _value);
		render(renderer, "idRequired", isIdRequired());
		if (!_encode)
			renderer.render("encode", false);
		if (_tabindex != null)
			renderer.render("tabindex", _tabindex);
	}

	@Override
	protected boolean isChildable() {
		return false;
	}

	public java.lang.Object getExtraCtrl() {
		return new ExtraCtrl();
	}

	/**
	 * The extra controls of this component, returned by {@link #getExtraCtrl}. It implements
	 * {@link org.zkoss.zk.ui.ext.render.DirectContent}, so a parent ZHTML component renders this
	 * text directly.
	 */
	protected class ExtraCtrl implements org.zkoss.zk.ui.ext.render.DirectContent {
	}

	private static HashMap<String, PropertyAccess> _properties = new HashMap<String, PropertyAccess>(
			2);

	static {
		_properties.put("encode", new BooleanPropertyAccess() {
			public void setValue(Component cmp, Boolean value) {
				((Text) cmp).setEncode(value);
			}

			public Boolean getValue(Component cmp) {
				return ((Text) cmp).isEncode();
			}
		});
		_properties.put("value", new StringPropertyAccess() {
			public void setValue(Component cmp, String value) {
				((Text) cmp).setValue(value);
			}

			public String getValue(Component cmp) {
				return ((Text) cmp).getValue();
			}
		});
		_properties.put("tabindex", new IntegerPropertyAccess() {
			public void setValue(Component cmp, Integer value) {
				((Text) cmp).setTabindex(value);
			}

			public Integer getValue(Component cmp) {
				return ((Text) cmp).getTabindexInteger();
			}
		});
	}

	public PropertyAccess getPropertyAccess(String prop) {
		PropertyAccess pa = _properties.get(prop);
		if (pa != null)
			return pa;
		return super.getPropertyAccess(prop);
	}
}
