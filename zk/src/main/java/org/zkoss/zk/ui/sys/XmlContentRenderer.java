/* XmlContentRenderer.java

	Purpose:
		
	Description:
		
	History:
		Wed Oct  1 19:01:56     2008, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.sys;

import java.util.Date;
import java.util.Iterator;
import java.util.Map;

import org.zkoss.html.HTMLs;
import org.zkoss.lang.Objects;

/**
 * An implementation of {@link ContentRenderer} that renders
 * the content as a Xml attribute (i.e., name="value").
 * @author tomyeh
 * @since 5.0.0
 */
public class XmlContentRenderer implements ContentRenderer {
	private final StringBuffer _buf = new StringBuffer(128);

	/** Constructs a renderer with an empty buffer.
	 */
	public XmlContentRenderer() {
	}

	/** Returns the content being rendered.
	 *
	 * @return the buffer that holds the rendered attributes, each prefixed with a space
	 */
	public StringBuffer getBuffer() {
		return _buf;
	}

	/** Renders a String property.
	 * @param name the property name. Note: it must be a legal XML
	 * attribute name.
	 * @param value the value. It is encoded as an attribute value and an attribute
	 * is rendered even if it is null or empty (null is rendered as {@code "null"}).
	 */
	public void render(String name, String value) {
		HTMLs.appendAttribute(_buf, name, value, false);
	}

	/** Renders a Date property.
	 * @param name the property name. Note: it must be a legal XML
	 * attribute name.
	 * @param value the value, rendered by {@link Objects#toString(Object)} in the
	 * current locale's date-time format
	 */
	public void render(String name, Date value) {
		HTMLs.appendAttribute(_buf, name, Objects.toString(value), false);
	}

	/** Renders an Object property.
	 * @param name the property name. Note: it must be a legal XML
	 * attribute name.
	 * @param value the value, rendered by {@link Objects#toString(Object)}, which
	 * formats a {@code Date} in the current locale's date-time format
	 */
	public void render(String name, Object value) {
		HTMLs.appendAttribute(_buf, name, Objects.toString(value), false);
	}

	/** Renders an int property.
	 * @param name the property name. Note: it must be a legal XML
	 * attribute name.
	 * @param value the value
	 */
	public void render(String name, int value) {
		HTMLs.appendAttribute(_buf, name, value);
	}

	/** Renders a long property.
	 * @param name the property name. Note: it must be a legal XML
	 * attribute name.
	 * @param value the value
	 */
	public void render(String name, long value) {
		HTMLs.appendAttribute(_buf, name, value);
	}

	/** Renders a short property.
	 * @param name the property name. Note: it must be a legal XML
	 * attribute name.
	 * @param value the value
	 */
	public void render(String name, short value) {
		HTMLs.appendAttribute(_buf, name, value);
	}

	/** Renders a byte property.
	 * @param name the property name. Note: it must be a legal XML
	 * attribute name.
	 * @param value the value
	 */
	public void render(String name, byte value) {
		HTMLs.appendAttribute(_buf, name, value);
	}

	/** Renders a boolean property.
	 * @param name the property name. Note: it must be a legal XML
	 * attribute name.
	 * @param value the value
	 */
	public void render(String name, boolean value) {
		HTMLs.appendAttribute(_buf, name, value);
	}

	/** Renders a double property.
	 * @param name the property name. Note: it must be a legal XML
	 * attribute name.
	 * @param value the value
	 */
	public void render(String name, double value) {
		HTMLs.appendAttribute(_buf, name, value);
	}

	/** Renders a float property.
	 * @param name the property name. Note: it must be a legal XML
	 * attribute name.
	 * @param value the value
	 */
	public void render(String name, float value) {
		HTMLs.appendAttribute(_buf, name, value);
	}

	/** Renders a char property.
	 * @param name the property name. Note: it must be a legal XML
	 * attribute name.
	 * @param value the value
	 */
	public void render(String name, char value) {
		HTMLs.appendAttribute(_buf, name, "" + value);
	}

	/** Renders the value by converting it to string.
	 *
	 * @param name the property name. Note: it must be a legal XML
	 * attribute name.
	 * @param value the value
	 */
	public void renderDirectly(String name, Object value) {
		render(name, Objects.toString(value));
	}

	/** Renders every entry in listeners by use of {@link #render(String, Object)}.
	 *
	 * @param listeners the map of the property names to the values to render
	 */
	public void renderWidgetListeners(Map<String, String> listeners) {
		for (Iterator it = listeners.entrySet().iterator(); it.hasNext();) {
			final Map.Entry me = (Map.Entry) it.next();
			render((String) me.getKey(), me.getValue());
		}
	}

	/** Renders every entry in overrides by use of {@link #render(String, Object)}.
	 *
	 * @param overrides the map of the property names to the values to render
	 */
	public void renderWidgetOverrides(Map<String, String> overrides) {
		renderWidgetListeners(overrides);
	}

	/** Renders the client's DOM attributes for the peer widgets.
	 * It is the same as {@link #renderClientAttributes}.
	 *
	 * @param attrs the map of attributes (name to value)
	 */
	public void renderWidgetAttributes(Map<String, String> attrs) {
		renderClientAttributes(attrs);
	}

	public void renderClientAttributes(Map<String, String> attrs) {
		renderWidgetListeners(attrs);
	}
}
