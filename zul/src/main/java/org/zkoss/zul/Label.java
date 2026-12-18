/* Label.java

	Purpose:
		
	Description:
		
	History:
		Wed Jun  8 18:53:53     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
*/
package org.zkoss.zul;

import java.io.IOException;
import java.util.HashMap;

import org.zkoss.lang.Objects;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.sys.BooleanPropertyAccess;
import org.zkoss.zk.ui.sys.IntPropertyAccess;
import org.zkoss.zk.ui.sys.PropertyAccess;
import org.zkoss.zk.ui.sys.StringPropertyAccess;
import org.zkoss.zul.impl.XulElement;

/**
 * A label that shows a text. The text is escaped before it is shown, so
 * markup in the value is displayed literally.
 *
 * <p>Default {@link #getZclass}: z-label.
 *
 * @author tomyeh
 */
public class Label extends XulElement {
	private String _value = "";
	private AuxInfo _auxinf;

	/** Constructs a label with an empty value.
	 */
	public Label() {
	}

	/** Constructs a label with the given value.
	 * @param value the text to show. Null is treated as an empty string.
	 * @see #setValue
	 */
	public Label(String value) {
		setValue(value);
	}

	/** Returns the value.
	 * <p>Default: "".
	 * <p>Deriving class can override it to return whatever it wants
	 * other than null.
	 * @return the value, never null.
	 */
	public String getValue() {
		return _value;
	}

	/** Sets the value.
	 * <p>If the value changes, the client is updated.
	 * @param value the text to show. Null is treated as an empty string.
	 * @see #getValue
	 */
	public void setValue(String value) {
		if (value == null)
			value = "";
		if (!Objects.equals(_value, value)) {
			_value = value;
			smartUpdate("value", getValue());
			//allow deriving to override getValue()
		}
	}

	/** Returns the maximal length of the label.
	 * <p>Default: 0 (means no limitation)
	 * <p>If the text is longer, the client shows the leading characters followed
	 * by "...". It has no effect if {@link #isMultiline} or {@link #isPre}
	 * is true.
	 * @return the maximal length, or 0 if no limitation.
	 */
	public int getMaxlength() {
		return _auxinf != null ? _auxinf.maxlength : 0;
	}

	/** Sets the maximal length of the label.
	 * <p>If the value changes, the client is updated.
	 * @param maxlength the maximal length. A negative value is treated as 0
	 * (no limitation).
	 * @see #getMaxlength
	 */
	public void setMaxlength(int maxlength) {
		if (maxlength < 0)
			maxlength = 0;
		if ((_auxinf != null ? _auxinf.maxlength : 0) != maxlength) {
			initAuxInfoForLabel().maxlength = maxlength;
			smartUpdate("maxlength", getMaxlength());
		}
	}

	/** Returns whether to preserve the new lines.
	 * To preserve the other white spaces too, use {@link #setPre}.
	 * <p>Default: false.
	 * @return true if the new lines are preserved.
	 */
	public boolean isMultiline() {
		return _auxinf != null && _auxinf.multiline;
	}

	/** Sets whether to preserve the new lines.
	 * To preserve the other white spaces too, use {@link #setPre}.
	 * <p>If the value changes, the client is updated.
	 * @param multiline true to preserve the new lines.
	 * @see #isMultiline
	 */
	public void setMultiline(boolean multiline) {
		if ((_auxinf != null && _auxinf.multiline) != multiline) {
			initAuxInfoForLabel().multiline = multiline;
			smartUpdate("multiline", isMultiline());
		}
	}

	/** Returns whether to preserve the white spaces, such as space,
	 * tab and new line.
	 *
	 * <p>Note: the new line is preserved either {@link #isPre} or
	 * {@link #isMultiline} returns true.
	 * In other words, <code>pre</code> implies <code>multiline</code>
	 * <p>Default: false.
	 * @return true if the white spaces are preserved.
	 */
	public boolean isPre() {
		return _auxinf != null && _auxinf.pre;
	}

	/** Sets whether to preserve the white spaces, such as space,
	 * tab and new line.
	 * <p>If the value changes, the client is updated.
	 * @param pre true to preserve them.
	 * @see #isPre
	 */
	public void setPre(boolean pre) {
		if ((_auxinf != null && _auxinf.pre) != pre) {
			initAuxInfoForLabel().pre = pre;
			smartUpdate("pre", isPre());
		}
	}

	private static HashMap<String, PropertyAccess> _properties = new HashMap<String, PropertyAccess>(3);

	static {
		_properties.put("value", new StringPropertyAccess() {
			public void setValue(Component cmp, String value) {
				((Label) cmp).setValue(value);
			}

			public String getValue(Component cmp) {
				return ((Label) cmp).getValue();
			}
		});
		_properties.put("multiline", new BooleanPropertyAccess() {
			public void setValue(Component cmp, Boolean multiline) {
				((Label) cmp).setMultiline(multiline);
			}

			public Boolean getValue(Component cmp) {
				return ((Label) cmp).isMultiline();
			}
		});
		_properties.put("maxlength", new IntPropertyAccess() {
			public void setValue(Component cmp, Integer maxlength) {
				((Label) cmp).setMaxlength(maxlength);
			}

			public Integer getValue(Component cmp) {
				return ((Label) cmp).getMaxlength();
			}
		});
	}

	public PropertyAccess getPropertyAccess(String prop) {
		PropertyAccess pa = _properties.get(prop);
		if (pa != null)
			return pa;
		return super.getPropertyAccess(prop);
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws IOException {
		super.renderProperties(renderer);

		int v = getMaxlength();
		if (v > 0)
			renderer.render("maxlength", v);
		render(renderer, "multiline", isMultiline());
		render(renderer, "pre", isPre());

		final String val = getValue();
		//allow deriving to override getValue()
		render(renderer, "value", val);
		org.zkoss.zul.impl.Utils.renderCrawlableText(val);
	}

	public String getZclass() {
		return _zclass == null ? "z-label" : _zclass;
	}

	public Object clone() {
		final Label clone = (Label) super.clone();
		if (_auxinf != null)
			clone._auxinf = (AuxInfo) _auxinf.clone();
		return clone;
	}

	/** No child is allowed.
	 */
	protected boolean isChildable() {
		return false;
	}

	private AuxInfo initAuxInfoForLabel() {
		if (_auxinf == null)
			_auxinf = new AuxInfo();
		return _auxinf;
	}

	private static class AuxInfo implements java.io.Serializable, Cloneable {
		private int maxlength;
		private boolean multiline;
		private boolean pre;

		public Object clone() {
			try {
				return super.clone();
			} catch (CloneNotSupportedException e) {
				throw new InternalError();
			}
		}
	}
}
