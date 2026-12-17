/* Comboitem.java

	Purpose:
		
	Description:
		
	History:
		Thu Dec 15 17:33:35     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import java.io.Serializable;

import org.zkoss.lang.Objects;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zul.impl.LabelImageElement;

/**
 * An item in the drop-down list of a {@link Combobox}. Its parent must be a
 * {@link Combobox}, and it cannot have children. Besides a label and an image, it
 * can show a description ({@link #setDescription}) and HTML content
 * ({@link #setContent}). Picking it sets the value of the combobox to its label.
 *
 * <p>Default {@link #getZclass}: "z-comboitem" (since 5.0.0).
 *
 * @author tomyeh
 * @see Combobox
 */
public class Comboitem extends LabelImageElement implements org.zkoss.zk.ui.ext.Disable {
	private String _desc = "";
	private transient Object _value;
	private String _content = "";
	private boolean _disabled;
	private transient int _index;

	/**
	 * Constructs an item with no label.
	 */
	public Comboitem() {
	}

	/**
	 * Constructs an item with a label.
	 * @param label the label, see {@link #setLabel}
	 */
	public Comboitem(String label) {
		super(label);
	}

	/**
	 * Constructs an item with a label and an image.
	 * @param label the label, see {@link #setLabel}
	 * @param image the URI of the image, see {@link #setImage}
	 */
	public Comboitem(String label, String image) {
		super(label, image);
	}

	/**
	 * Sets whether this item is disabled, so the user cannot pick it.
	 * @param disabled whether to disable the item
	 * @since 3.0.1
	 * @see #isDisabled
	 */
	public void setDisabled(boolean disabled) {
		if (_disabled != disabled) {
			_disabled = disabled;
			smartUpdate("disabled", disabled);
		}
	}

	/**
	 * Returns whether this item is disabled, so the user cannot pick it from the
	 * list or reach it with the Up and Down keys.
	 *
	 * <p>Default: false.
	 * @since 3.0.1
	 */
	public boolean isDisabled() {
		return _disabled;
	}

	/**
	 * Returns the description, a line of plain text shown below the label to help
	 * the user choose; never null. A subclass can override it to return any
	 * non-null text, which is what is rendered.
	 *
	 * <p>Default: "".
	 * @return the description, never null
	 */
	public String getDescription() {
		return _desc;
	}

	/**
	 * Sets the description shown below the label.
	 * @param desc the description; null is the same as ""
	 * @see #getDescription
	 */
	public void setDescription(String desc) {
		if (desc == null)
			desc = "";
		if (!_desc.equals(desc)) {
			_desc = desc;
			smartUpdate("description", getDescription()); //allow overriding
		}
	}

	/**
	 * Returns the HTML content shown after the description; never null. A subclass
	 * can override it to return any non-null content, which is what is rendered.
	 *
	 * <p>Default: "".
	 * @return the HTML content, never null
	 * @see #getDescription
	 * @since 3.0.0
	 */
	public String getContent() {
		return _content;
	}

	/**
	 * Sets the HTML content shown after the description, to show it in a richer
	 * way than plain text.
	 *
	 * <p>Security note: unlike the label and the description, the content is HTML
	 * and is not escaped. Since 10.0.0 the browser sanitizes it before showing it,
	 * which removes scripts, so it cannot carry JavaScript; still, avoid putting
	 * text the user entered in it.
	 * @param content the HTML content; null is the same as ""
	 * @see #getContent
	 * @see #setDescription
	 * @since 3.0.0
	 */
	public void setContent(String content) {
		if (content == null)
			content = "";
		if (!Objects.equals(_content, content)) {
			_content = content;
			smartUpdate("content", getContent()); //allow overriding getContent()
		}
	}

	/**
	 * Returns the value of this item. It can be any object you want, and is
	 * usually read from the selected item:
	 * {@code combobox.getSelectedItem().getValue()}. When the combobox renders the
	 * item from its model without a renderer, the value is the element of the model.
	 *
	 * <p>A String value is sent to the browser when the item is rendered; a later
	 * change is not sent.
	 *
	 * <p>Default: null.
	 * @param <T> the type of the value; it is cast without a check
	 * @return the value, or null if none is set
	 * @see Combobox#getSelectedItem
	 * @see #setValue
	 * @since 2.4.0
	 */
	@SuppressWarnings("unchecked")
	public <T> T getValue() {
		return (T) _value;
	}

	/**
	 * Sets the value of this item. It can be any object you want.
	 * @param <T> the type of the value
	 * @param value the value
	 * @see #getValue
	 * @since 2.4.0
	 */
	public <T> void setValue(T value) {
		_value = value;
	}

	/**
	 * Returns the index of this item in its combobox, starting at 0. The result is
	 * not meaningful if the item is not in a combobox.
	 * @return the index of this item, starting at 0
	 * @since 6.0.0
	 */
	public int getIndex() {
		final Combobox cb = (Combobox) getParent();
		if (cb != null)
			cb.syncItemIndices();
		return _index;
	}

	void setIndexDirectly(int index) { //called by Combobox
		_index = index;
	}

	public String getZclass() {
		return _zclass == null ? "z-comboitem" : _zclass;
	}

	/**
	 * Sets the label. If this item is the selected item of its combobox, the
	 * value of the combobox follows: with a {@link SimpleConstraint} that has the
	 * {@link SimpleConstraint#STRICT} flag, the value is set to the new label at
	 * once; otherwise the selected item is looked up again from the value when it
	 * is next read ({@link Combobox#getSelectedItem}).
	 * @param label the label
	 */
	public void setLabel(String label) {
		final String old = getLabel();
		if (!Objects.equals(old, label)) {
			final Combobox cb = (Combobox) getParent();
			final boolean syncValueToSelection = cb != null && cb.getSelectedItemDirectly() == this;

			super.setLabel(label);

			if (syncValueToSelection) {
				final Constraint constr = cb.getConstraint();
				if (constr != null && constr instanceof SimpleConstraint
						&& (((SimpleConstraint) constr).getFlags() & SimpleConstraint.STRICT) != 0) {
					cb.setValue(label);
				} else {
					cb.schedSyncValueToSelection();
				}
			}
		}
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		render(renderer, "disabled", _disabled);
		render(renderer, "description", getDescription()); //allow overriding getDescription()
		render(renderer, "content", getContent()); //allow overriding getContent()

		if (_value instanceof String) {
			render(renderer, "value", _value);
		}
	}

	/**
	 * Checks that the new parent is a {@link Combobox}.
	 * @throws UiException if parent is neither null nor a {@link Combobox}
	 */
	public void beforeParentChanged(Component parent) {
		if (parent != null && !(parent instanceof Combobox))
			throw new UiException("Comboitem's parent must be Combobox");
		super.beforeParentChanged(parent);
	}

	/**
	 * Returns false: a comboitem cannot have children.
	 */
	protected boolean isChildable() {
		return false;
	}

	private synchronized void writeObject(java.io.ObjectOutputStream s) throws java.io.IOException {
		s.defaultWriteObject();

		if (_value instanceof Serializable) {
			s.writeBoolean(true);
			s.writeObject(_value);
		} else {
			s.writeBoolean(false);
		}
	}

	private void readObject(java.io.ObjectInputStream s) throws java.io.IOException, ClassNotFoundException {
		s.defaultReadObject();
		if (s.readBoolean())
			_value = s.readObject();
	}

	public Object clone() {
		final Comboitem clone = (Comboitem) super.clone();
		clone._index = 0;
		return clone;
	}
}
