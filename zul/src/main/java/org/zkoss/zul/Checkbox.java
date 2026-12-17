/* Checkbox.java

	Purpose:
		
	Description:
		
	History:
		Thu Jun 16 23:45:45     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul;

import org.zkoss.lang.Objects;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.event.CheckEvent;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.impl.LabelImageElement;

/**
 * A checkbox with an optional label and image. It cannot have children.
 *
 * <p>Molds: "default", a checkbox; "switch" and "toggle", which show it as a
 * switch and as a toggle button; and "tristate", where each click moves it
 * from unchecked to indeterminate, to checked and back to unchecked. Only the
 * "default" and "tristate" molds support the indeterminate state
 * ({@link #setIndeterminate}).
 *
 * <p>Events: onCheck, onFocus and onBlur. A
 * {@link org.zkoss.zk.ui.event.CheckEvent} is sent when the user checks or
 * unchecks it; {@link #isChecked} and {@link #isIndeterminate} are updated
 * before the event is posted. In the "tristate" mold,
 * {@link org.zkoss.zk.ui.event.CheckEvent#getState} is null for the indeterminate
 * state, and {@link org.zkoss.zk.ui.event.CheckEvent#isChecked} is then false.
 *
 * <p>Default {@link #getZclass}: "z-checkbox".
 *
 * @author tomyeh
 */
public class Checkbox extends LabelImageElement implements org.zkoss.zk.ui.ext.Disable {
	private Object _value;
	private String _name;
	boolean _checked;
	private boolean _disabled;
	private String _autodisable;
	private boolean _indeterminate;

	static {
		addClientEvent(Checkbox.class, Events.ON_CHECK, CE_IMPORTANT | CE_REPEAT_IGNORE);
		addClientEvent(Checkbox.class, Events.ON_FOCUS, CE_DUPLICATE_IGNORE);
		addClientEvent(Checkbox.class, Events.ON_BLUR, CE_DUPLICATE_IGNORE);
	}

	/**
	 * Constructs an unchecked checkbox with no label.
	 */
	public Checkbox() {
	}

	/**
	 * Constructs an unchecked checkbox with a label.
	 * @param label the label, see {@link #setLabel}
	 */
	public Checkbox(String label) {
		super(label);
	}

	/**
	 * Constructs an unchecked checkbox with a label and an image.
	 * @param label the label, see {@link #setLabel}
	 * @param image the URI of the image, see {@link #setImage}
	 */
	public Checkbox(String label, String image) {
		super(label, image);
	}

	/**
	 * Returns whether the checkbox is in the indeterminate state, which is shown
	 * instead of the checked or unchecked state.
	 *
	 * <p>Default: false.
	 * @return whether the checkbox is indeterminate
	 * @since 8.6.0
	 * @see #getState
	 */
	public boolean isIndeterminate() {
		return _indeterminate;
	}

	/**
	 * Sets whether the checkbox is in the indeterminate state. It does not change
	 * {@link #isChecked}. Once the checkbox has been rendered to the browser, checking or
	 * unchecking it ({@link #setChecked}) or a click by the user clears the
	 * indeterminate state, except that in the "tristate" mold a click moves to the
	 * next state.
	 * @param indeterminate whether the checkbox is indeterminate
	 * @throws UiException if the mold is "switch" or "toggle", even if
	 * indeterminate is false
	 * @since 8.6.0
	 * @see #isIndeterminate
	 */
	public void setIndeterminate(boolean indeterminate) {
		String mold = getMold();
		if ("switch".equals(mold) || "toggle".equals(mold))
			throw new UiException("Checkbox switch/toggle mold does not support indeterminate yet." + this);
		if (_indeterminate != indeterminate) {
			_indeterminate = indeterminate;
			smartUpdate("indeterminate", _indeterminate);
		}
	}

	/**
	 * Returns a comma-separated list of the IDs of the components to disable when
	 * the user clicks this checkbox.
	 *
	 * <p>Default: null.
	 * @return the comma-separated component IDs, or null if none
	 * @since 6.0.0
	 * @see #setAutodisable
	 */
	public String getAutodisable() {
		return _autodisable;
	}

	/**
	 * Sets a comma-separated list of the IDs of the components to disable when the
	 * user clicks this checkbox. The IDs are resolved in the ID space of this
	 * checkbox, and "self" stands for the checkbox itself: for example,
	 * {@code <checkbox id="ok" autodisable="self,cancel"/>} is the same as
	 * {@code <checkbox id="ok" autodisable="ok,cancel"/>} and disables both when
	 * the user clicks it.
	 *
	 * <p>The browser enables them again when it receives the response to the
	 * onClick event if the checkbox has a non-deferrable onClick listener on the
	 * server (see {@link org.zkoss.zk.ui.event.Deferrable}); otherwise it enables
	 * them about 800 ms after the click. The server never notices that they were
	 * disabled. To keep a component disabled until you enable it, prefix its ID
	 * with "+", as in
	 * {@code autodisable="+self,+cancel"}: the server is told that it is disabled,
	 * and you enable it later with {@code setDisabled(false)}.
	 * @param autodisable the list of IDs; null is the same as ""
	 * @since 5.0.0
	 * @see #getAutodisable
	 */
	public void setAutodisable(String autodisable) {
		if (autodisable == null)
			autodisable = "";
		if (!Objects.equals(_autodisable, autodisable)) {
			_autodisable = autodisable;
			smartUpdate("autodisable", _autodisable);
		}
	}

	/**
	 * Returns whether this checkbox is disabled, so the user cannot change it.
	 *
	 * <p>Default: false.
	 */
	public boolean isDisabled() {
		return _disabled;
	}

	/**
	 * Sets whether this checkbox is disabled, so the user cannot change it in the
	 * browser. Methods called on the server, such as {@link #setChecked}, still work.
	 * @param disabled whether to disable the checkbox
	 * @see #isDisabled
	 */
	public void setDisabled(boolean disabled) {
		if (_disabled != disabled) {
			_disabled = disabled;
			smartUpdate("disabled", _disabled);
		}
	}

	/**
	 * Returns whether the checkbox is checked.
	 *
	 * <p>Default: false.
	 * @return whether the checkbox is checked
	 * @see #getState
	 */
	public boolean isChecked() {
		return _checked;
	}

	/**
	 * Sets whether the checkbox is checked. No onCheck event is sent. Once the
	 * checkbox has been rendered to the browser, a change also clears the
	 * indeterminate state ({@link #isIndeterminate}); before it is rendered, for example
	 * from the attributes in a ZUL page or in doAfterCompose, the indeterminate state is
	 * kept.
	 * @param checked whether to check the checkbox
	 * @see #isChecked
	 */
	public void setChecked(boolean checked) {
		if (_checked != checked) {
			_checked = checked;
			smartUpdate("checked", _checked);
			if (isInitialized() && _indeterminate) {
				setIndeterminate(false);
			}
		}
	}
	
	/**
	 * Returns the state of the checkbox: {@link State#INDETERMINATE} if
	 * {@link #isIndeterminate} is true, or else {@link State#CHECKED} or
	 * {@link State#UNCHECKED} as {@link #isChecked} tells.
	 * @return the state, never null
	 * @since 9.0.0
	 */
	public State getState() {
		if (isIndeterminate())
			return State.INDETERMINATE;
		else
			return isChecked() ? State.CHECKED : State.UNCHECKED;
	}

	/**
	 * Returns the value of this checkbox. It can be any object you want; it is
	 * sent to the browser, where it is the value of the HTML input element that is
	 * submitted with an HTML form ({@link #getName}). For a form, use a String: how
	 * another object becomes the value of the input element depends on its type.
	 *
	 * <p>Default: null (since 6.5.0).
	 * @param <T> the type of the value; it is cast without a check
	 * @return the value, or null if none is set
	 * @since 5.0.4
	 */
	@SuppressWarnings("unchecked")
	public <T> T getValue() {
		return (T) _value;
	}

	/**
	 * Sets the value of this checkbox.
	 * @param <T> the type of the value
	 * @param value the value
	 * @since 5.0.4
	 * @see #getValue
	 */
	public <T> void setValue(T value) {
		if (!Objects.equals(_value, value)) {
			_value = value;
			smartUpdate("value", _value);
		}
	}

	/**
	 * Returns the name of the HTML input element, which is needed only when the
	 * checkbox is submitted with an HTML form to an application that reads the
	 * request directly, such as a servlet. An application based on ZK events does
	 * not need it.
	 *
	 * <p>Default: null.
	 * @return the name, or null if none is set
	 */
	public String getName() {
		return _name;
	}

	/**
	 * Sets the name of the HTML input element, for submitting with an HTML form.
	 * @param name the name; "" is the same as null
	 * @see #getName
	 */
	public void setName(String name) {
		if (name != null && name.length() == 0)
			name = null;
		if (!Objects.equals(_name, name)) {
			_name = name;
			smartUpdate("name", _name);
		}
	}

	/**
	 * Returns false: a checkbox cannot have children.
	 */
	protected boolean isChildable() {
		return false;
	}

	/**
	 * Sets the mold: "default", "switch", "toggle" or "tristate".
	 *
	 * <p>Default: "default", unless a library property changes it
	 * ({@link org.zkoss.zk.ui.Component#getMold}).
	 * @param mold the mold; null or "" is the same as "default"
	 * @throws UiException if the mold is not defined for this component, or if it is
	 * "switch" or "toggle" while the checkbox is indeterminate
	 */
	public void setMold(String mold) {
		if (this._indeterminate && ("switch".equals(mold) || "toggle".equals(mold)))
			throw new UiException("Checkbox switch/toggle mold does not support indeterminate yet." + this);
		super.setMold(mold);
	}

	/**
	 * Returns the ZK Cascading Style class of this checkbox.
	 *
	 * <p>Default: "z-checkbox" (since 3.5.1).
	 */
	public String getZclass() {
		return _zclass == null ? "z-checkbox" : _zclass;
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);
		if (_value != null)
			render(renderer, "value", _value);
		if (_autodisable != null)
			render(renderer, "autodisable", _autodisable);

		render(renderer, "disabled", _disabled);
		render(renderer, "name", _name);
		render(renderer, "indeterminate", _indeterminate);
		if (_checked)
			render(renderer, "checked", _checked);
	}

	/**
	 * Processes an AU request. In addition to what {@link LabelImageElement#service}
	 * handles, it handles onCheck: it updates {@link #isChecked} and
	 * {@link #isIndeterminate} from the request and posts the
	 * {@link CheckEvent}.
	 * @since 5.0.0
	 */
	public void service(org.zkoss.zk.au.AuRequest request, boolean everError) {
		final String cmd = request.getCommand();
		if (cmd.equals(Events.ON_CHECK)) {
			CheckEvent evt = CheckEvent.getCheckEvent(request);
			if ("tristate".equals(getMold())) {
				Boolean state = evt.getState();
				_checked = (state != null) && state;
				_indeterminate = state == null;
			} else {
				_checked = evt.isChecked();
				_indeterminate = false;
			}
			Events.postEvent(evt);
		} else
			super.service(request, everError);
	}

	protected void updateByClient(String name, Object value) {
		if ("disabled".equals(name))
			setDisabled(value instanceof Boolean ? ((Boolean) value).booleanValue()
					: "true".equals(Objects.toString(value)));
		else
			super.updateByClient(name, value);
	}

	/**
	 * The state of a checkbox, as returned by {@link Checkbox#getState()}:
	 * CHECKED or UNCHECKED when the checkbox is not indeterminate, as
	 * {@link Checkbox#isChecked} tells, and INDETERMINATE when it is indeterminate,
	 * whether checked or not.
	 *
	 * @see #getState()
	 * @since 9.0.0
	 */
	public enum State {
		/** The checkbox is checked and not indeterminate. */
		CHECKED,
		/** The checkbox is unchecked and not indeterminate. */
		UNCHECKED,
		/** The checkbox is indeterminate, whether checked or not. */
		INDETERMINATE
	}
}
