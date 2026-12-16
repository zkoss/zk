/* Textarea.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec 13 15:05:13     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zhtml;

import org.zkoss.lang.Objects;
import org.zkoss.zhtml.impl.PageRenderer;
import org.zkoss.zhtml.impl.TagRenderContext;
import org.zkoss.zk.ui.Execution;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.ext.AfterCompose;

/**
 * The {@code <textarea>} element: a multi-line plain-text editing control.
 *
 * <p>The text is the value ({@link #getValue}), rendered as the content of the element rather
 * than as an attribute. In a ZUL page, write the text as the content of the element, which
 * {@link #afterCompose} moves to the value. When you create a {@link Textarea} in Java, call
 * {@link #setValue} to set the text and do not add children to it.
 *
 * @author tomyeh
 */
public class Textarea extends Input implements AfterCompose {
	private String _value = "";

	static {
		addClientEvent(Textarea.class, Events.ON_CHANGE, 0);
		// don't declare as CE_IMPORTANT since it is not applicable
		// (all zhtml components share the same widget class)
	}

	/**
	 * Creates a {@code <textarea>} element.
	 */
	public Textarea() {
		super("textarea");
	}

	/**
	 * Creates a text area with the given text.
	 * @param value the text; {@code null} is taken as an empty string
	 */
	public Textarea(String value) {
		super("textarea");
		_value = value != null ? value : "";
	}

	/**
	 * Returns the {@code cols} attribute, the visible width of the text area, in average character
	 * widths.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public Integer getCols() {
		return (Integer) getDynamicProperty("cols");
	}

	/**
	 * Sets the {@code cols} attribute.
	 * @param cols the value, or {@code null} to remove the attribute
	 * @see #getCols
	 * @since 8.0.3
	 */
	public void setCols(Integer cols) throws WrongValueException {
		setDynamicProperty("cols", cols);
	}
	/**
	 * Returns the {@code rows} attribute, the number of visible text lines.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public Integer getRows() {
		return (Integer) getDynamicProperty("rows");
	}

	/**
	 * Sets the {@code rows} attribute.
	 * @param rows the value, or {@code null} to remove the attribute
	 * @see #getRows
	 * @since 8.0.3
	 */
	public void setRows(Integer rows) throws WrongValueException {
		setDynamicProperty("rows", rows);
	}
	/**
	 * Returns the {@code wrap} attribute, how the text is wrapped when the form is submitted:
	 * {@code "soft"}, {@code "hard"} or {@code "off"}.
	 * <p>Default: {@code null}.
	 * @return the attribute value, or {@code null} if it is not set
	 * @since 8.0.3
	 */
	public String getWrap() {
		return (String) getDynamicProperty("wrap");
	}

	/**
	 * Sets the {@code wrap} attribute.
	 * <p>The attribute is rendered as is, whether or not the browser supports it.
	 * @param wrap the value, or {@code null} to remove the attribute
	 * @see #getWrap
	 * @since 8.0.3
	 */
	public void setWrap(String wrap) throws WrongValueException {
		setDynamicProperty("wrap", wrap);
	}

	/**
	 * Moves the children, if any, to the value: their content becomes the text and the children
	 * are removed.
	 * @throws org.zkoss.zk.ui.UiException if a child is not a ZHTML component
	 */
	public void afterCompose() {
		String content = PageRenderer.childrenToContent(this);
		if (content != null)
			setValue(content);
	}

	/**
	 * Sets the given attribute. The {@code value} attribute is kept as the text of the element:
	 * {@code null} is taken as an empty string, and the change is not sent to the client.
	 */
	public void setDynamicProperty(String name, java.lang.Object value) throws WrongValueException {
		if ("value".equals(name)) {
			_value = Objects.toString(value);
			if (_value == null)
				_value = "";
		} else {
			super.setDynamicProperty(name, value);
		}
	}

	/**
	 * Returns the value of the given attribute; for {@code value}, the text of the element, which
	 * is never {@code null}.
	 */
	public java.lang.Object getDynamicProperty(String name) {
		return "value".equals(name) ? _value : super.getDynamicProperty(name);
	}

	/**
	 * Returns the widget class, {@code "zhtml.Input"}.
	 *
	 * @since 8.0.0
	 */
	public String getWidgetClass() {
		return "zhtml.Input";
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer)
			throws java.io.IOException {
		super.renderProperties(renderer);
		render(renderer, "value", _value);
	}

	protected void redrawChildrenDirectly(TagRenderContext rc, Execution exec, java.io.Writer out)
			throws java.io.IOException {
		out.write(_value);
		super.redrawChildrenDirectly(rc, exec, out);
	}
}
