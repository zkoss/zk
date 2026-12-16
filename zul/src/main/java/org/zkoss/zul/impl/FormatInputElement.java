/* FormatInputElement.java

	Purpose:

	Description:

	History:
		Tue Jul  5 09:27:34     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul.impl;

import java.util.HashMap;

import org.zkoss.lang.Objects;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zk.ui.sys.PropertyAccess;
import org.zkoss.zk.ui.sys.StringPropertyAccess;

/**
 * A skeletal implementation of an input component that formats its value, such as
 * {@link org.zkoss.zul.Datebox} and {@link org.zkoss.zul.Decimalbox}.
 * A subclass decides which patterns {@link #setFormat} accepts.
 *
 * @author tomyeh
 */
public abstract class FormatInputElement extends InputElement {
	private String _format;

	/** Returns the format of this input.
	 * <p>Default: null, which means the subclass's default format is used.
	 * @return the format, or null for the subclass's default
	 * @see #setFormat
	 */
	public String getFormat() {
		return _format;
	}

	/** Sets the format of this input, and sends the format and the current value to
	 * the client again; the client shows the value in the new format.
	 * @param format the format, or null to use the default format;
	 * the accepted patterns depend on the subclass
	 * @throws WrongValueException if a subclass rejects the format
	 * @see #getFormat
	 */
	public void setFormat(String format) throws WrongValueException {
		if (!Objects.equals(_format, format)) {
			_format = format;
			smartUpdate("format", getRealFormat());
			smartUpdate("_value", marshall(_value));
			//Technically, it shall be independent of format, but it is
			//safer to send again (since some implementation might not good)
			//See also bug 2998196.
		}
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		render(renderer, "format", getRealFormat()); //value might depend on format (though it shall not)
		super.renderProperties(renderer);
	}

	/** Returns the format actually applied, which is the one sent to the client.
	 * <p>Default: {@link #getFormat}.
	 * A subclass overrides it to resolve a format alias. For example,
	 * {@link org.zkoss.zul.Datebox#setFormat} accepts {@code short} for the
	 * locale's short date format.
	 * @return the format actually applied
	 * @since 5.0.7
	 */
	protected String getRealFormat() {
		return _format;
	}

	private static HashMap<String, PropertyAccess> _properties = new HashMap<String, PropertyAccess>(1);

	static {
		_properties.put("format", new StringPropertyAccess() {
			public void setValue(Component cmp, String name) {
				((FormatInputElement) cmp).setFormat(name);
			}

			public String getValue(Component cmp) {
				return ((FormatInputElement) cmp).getFormat();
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
