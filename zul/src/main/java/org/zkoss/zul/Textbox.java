/* Textbox.java

	Purpose:
		
	Description:
		
	History:
		Tue Jun 14 15:48:28     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.util.HashMap;

import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zk.ui.sys.BooleanPropertyAccess;
import org.zkoss.zk.ui.sys.IntPropertyAccess;
import org.zkoss.zk.ui.sys.PropertyAccess;
import org.zkoss.zk.ui.sys.StringPropertyAccess;
import org.zkoss.zul.impl.InputElement;

/**
 * An input box for a text. It renders an HTML {@code input} element, or a
 * {@code textarea} if {@link #isMultiline} is true. The value is never null:
 * an empty input has the value {@code ""}.
 * <pre>{@code
 * <textbox constraint="no empty" placeholder="Name"/>
 * <textbox type="password"/>
 * <textbox rows="5" submitByEnter="true" onOK="@command('send')"/>
 * }</pre>
 *
 * <p>Default {@link #getZclass}: z-textbox. (since 3.5.0)
 * <p>When multiline is true, only default mold is available.
 * @author tomyeh
 */
public class Textbox extends InputElement {
	private AuxInfo _auxinf;

	/** Constructs a textbox with an empty value. */
	public Textbox() {
		setValueDirectly("");
	}

	/** Constructs a textbox with the given value.
	 * @param value the initial value; null is considered as empty
	 */
	public Textbox(String value) throws WrongValueException {
		setValue(value);
	}

	/** Returns the value.
	 * The same as {@link #getText}.
	 * <p>Default: "".
	 * @return the text, or an empty string if the input is empty
	 * @exception WrongValueException if user entered a wrong value
	 */
	public String getValue() throws WrongValueException {
		return getText();
	}

	/** Sets the value; the same as {@link #setText}. The constraint, if any,
	 * validates it first, unless the value is unchanged, already validated
	 * and no error message is shown.
	 *
	 * @param value the value; If null, it is considered as empty.
	 * @exception WrongValueException if the value is longer than
	 * {@link #getMaxlength}, or the constraint rejects it
	 * @see #getValue
	 */
	public void setValue(String value) throws WrongValueException {
		setText(value);
	}

	/** Coerces the value passed to {@link #setValue}.
	 *
	 * <p>Default: convert null to an empty string.
	 */
	protected Object coerceFromString(String value) throws WrongValueException {
		return value != null ? value : "";
	}

	/** Coerces the value to the string shown in the textbox.
	 *
	 * <p>Default: convert null to an empty string.
	 */
	protected String coerceToString(Object value) {
		return value != null ? (String) value : "";
	}

	/** Returns the type, which is rendered as the {@code type} attribute of
	 * the HTML {@code input} element.
	 * <p>Default: text.
	 */
	public String getType() {
		return _auxinf != null ? _auxinf.type : TEXT;
	}

	/** Sets the type, such as "text", "password", "tel", "email" or "url".
	 * The value is not restricted: it is sent to the client as the {@code type}
	 * attribute of the HTML {@code input} element. A multiline textbox renders a
	 * {@code textarea}, which has no type.
	 * @param type the type; not null
	 * @exception NullPointerException if {@code type} is null
	 * @see #getType
	 */
	public void setType(String type) throws WrongValueException {
		// ZK-5191: Remove type restriction from Textbox.

		if (!type.equals(_auxinf != null ? _auxinf.type : TEXT)) {
			initAuxInfoForTextbox().type = type;
			smartUpdate("type", getType());
		}
	}

	/** Returns the number of rows of a multiline textbox.
	 * <p>Default: 1.
	 * @return the number of rows
	 */
	public int getRows() {
		return _auxinf != null ? _auxinf.rows : 1;
	}

	/** Sets the number of rows of a multiline textbox. A value greater than 1
	 * also turns on {@link #setMultiline}; setting 1 does not turn it off.
	 * <p>
	 * Note: Not allowed to set rows and height/vflex at the same time.
	 * @param rows the number of rows, greater than 0
	 * @exception WrongValueException if {@code rows} is not greater than 0
	 * @exception UiException if {@link #getVflex} or {@link #getHeight} is set
	 * @see #getRows
	 */
	public void setRows(int rows) throws WrongValueException {
		checkBeforeSetRows();

		if (rows <= 0)
			throw new WrongValueException("Illegal rows: " + rows);

		if ((_auxinf != null ? _auxinf.rows : 1) != rows) {
			initAuxInfoForTextbox().rows = rows;
			if (rows > 1)
				setMultiline(true); //auto-enable
			smartUpdate("rows", getRows());
		}
	}

	/**
	 * Checks that neither vflex nor height is set; {@link #setRows} calls it first.
	 * @exception UiException if {@link #getVflex} or {@link #getHeight} is set
	 */
	protected void checkBeforeSetRows() throws UiException { //ZK-4296: Error indicating incorrect usage when using both vflex and rows
		if (this.getVflex() != null)
			throw new UiException("Not allowed to set rows and vflex at the same time");
		
		if (this.getHeight() != null)
			throw new UiException("Not allowed to set rows and height at the same time");
	}

	/** Returns whether it is multiline, i.e., rendered as an HTML
	 * {@code textarea} that accepts line breaks.
	 * <p>Default: false.
	 */
	public boolean isMultiline() {
		return _auxinf != null && _auxinf.multiline;
	}

	/** Sets whether it is multiline.
	 * @param multiline whether to render a {@code textarea}
	 * @see #isMultiline
	 */
	public void setMultiline(boolean multiline) {
		if ((_auxinf != null && _auxinf.multiline) != multiline) {
			initAuxInfoForTextbox().multiline = multiline;
			smartUpdate("multiline", isMultiline());
		}
	}

	/** Returns whether TAB is allowed.
	 * If true, the user can enter TAB in the textbox, rather than change
	 * focus.
	 * <p>Default: false.
	 * @return whether the TAB key inserts a tab character
	 * @since 3.6.0
	 */
	public boolean isTabbable() {
		return _auxinf != null && _auxinf.tabbable;
	}

	/** Sets whether TAB is allowed.
	 * If true, the user can enter TAB in the textbox, rather than change
	 * focus.
	 * @param tabbable whether the TAB key inserts a tab character
	 * @see #isTabbable
	 * @since 3.6.0
	 */
	public void setTabbable(boolean tabbable) {
		if ((_auxinf != null && _auxinf.tabbable) != tabbable) {
			initAuxInfoForTextbox().tabbable = tabbable;
			smartUpdate("tabbable", isTabbable());
		}
	}

	/** Returns whether pressing Enter in a multiline textbox submits it.
	 * If true, Enter sends the value (onChange) and fires onOK instead of
	 * starting a new line; Shift+Enter starts a new line. It has no effect
	 * unless {@link #isMultiline} is true.
	 * <p>Default: false.
	 * @return true if it is submitByEnter.
	 * @since 8.5.2
	 */
	public boolean isSubmitByEnter() {
		return _auxinf != null && _auxinf.submitByEnter;
	}

	/** Sets whether pressing Enter in a multiline textbox submits it.
	 * @param submitByEnter whether it is submitByEnter
	 * @see #isSubmitByEnter
	 * @since 8.5.2
	 */
	public void setSubmitByEnter(boolean submitByEnter) {
		if ((_auxinf != null && _auxinf.submitByEnter) != submitByEnter) {
			initAuxInfoForTextbox().submitByEnter = submitByEnter;
			smartUpdate("submitByEnter", isSubmitByEnter());
		}
	}

	/** {@inheritDoc}
	 * @exception UiException if {@link #getRows} is not 1
	 */
	@Override
	public void setVflex(String flex) { //ZK-4296: Error indicating incorrect usage when using both vflex and rows
		if (this.getRows() != 1)
			throw new UiException("Not allowed to set vflex and rows at the same time");

		super.setVflex(flex);
	}

	/** {@inheritDoc}
	 * @exception UiException if {@link #getRows} is not 1
	 */
	@Override
	public void setHeight(String height) { //ZK-4296: Error indicating incorrect usage when using both vflex and rows
		if (this.getRows() != 1)
			throw new UiException("Not allowed to set height and rows at the same time");
		
		super.setHeight(height);
	}

	public Object clone() {
		final Textbox clone = (Textbox) super.clone();
		if (_auxinf != null)
			clone._auxinf = (AuxInfo) _auxinf.clone();
		return clone;
	}

	private static HashMap<String, PropertyAccess> _properties = new HashMap<String, PropertyAccess>(5);

	static {
		_properties.put("value", new StringPropertyAccess() {
			public void setValue(Component cmp, String value) {
				((Textbox) cmp).setValue(value);
			}

			public String getValue(Component cmp) {
				return ((Textbox) cmp).getValue();
			}
		});
		_properties.put("type", new StringPropertyAccess() {
			public void setValue(Component cmp, String value) {
				((Textbox) cmp).setType(value);
			}

			public String getValue(Component cmp) {
				return ((Textbox) cmp).getType();
			}
		});
		_properties.put("tabbable", new BooleanPropertyAccess() {
			public void setValue(Component cmp, Boolean value) {
				((Textbox) cmp).setTabbable(value);
			}

			public Boolean getValue(Component cmp) {
				return ((Textbox) cmp).isTabbable();
			}
		});
		_properties.put("rows", new IntPropertyAccess() {
			public void setValue(Component cmp, Integer value) {
				((Textbox) cmp).setRows(value);
			}

			public Integer getValue(Component cmp) {
				return ((Textbox) cmp).getRows();
			}
		});
		_properties.put("multiline", new BooleanPropertyAccess() {
			public void setValue(Component cmp, Boolean multiline) {
				((Textbox) cmp).setMultiline(multiline);
			}

			public Boolean getValue(Component cmp) {
				return ((Textbox) cmp).isMultiline();
			}
		});
		_properties.put("submitByEnter", new BooleanPropertyAccess() {
			public void setValue(Component cmp, Boolean submitByEnter) {
				((Textbox) cmp).setSubmitByEnter(submitByEnter);
			}

			public Boolean getValue(Component cmp) {
				return ((Textbox) cmp).isSubmitByEnter();
			}
		});
	}

	public PropertyAccess getPropertyAccess(String prop) {
		PropertyAccess pa = _properties.get(prop);
		if (pa != null)
			return pa;
		return super.getPropertyAccess(prop);
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		render(renderer, "multiline", isMultiline());
		final int rows = getRows();
		if (rows > 1)
			renderer.render("rows", rows);
		render(renderer, "tabbable", isTabbable());
		final String type = getType();
		if (!TEXT.equals(type))
			renderer.render("type", type);
		render(renderer, "submitByEnter", isSubmitByEnter());
	}

	public String getZclass() {
		return _zclass != null ? _zclass : "z-textbox";
	}

	private static final String TEXT = "text";

	private AuxInfo initAuxInfoForTextbox() {
		if (_auxinf == null)
			_auxinf = new AuxInfo();
		return _auxinf;
	}

	private static class AuxInfo implements java.io.Serializable, Cloneable {
		private String type = TEXT;
		private int rows = 1;
		private boolean multiline;
		private boolean tabbable;
		private boolean submitByEnter;

		public Object clone() {
			try {
				return super.clone();
			} catch (CloneNotSupportedException e) {
				throw new InternalError();
			}
		}
	}
}
