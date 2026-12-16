/* XulElement.java

	Purpose:
		
	Description:
		
	History:
		Mon Jun 20 16:01:40     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul.impl;

import java.io.Serializable;
import java.util.HashMap;

import org.zkoss.lang.Objects;
import org.zkoss.zk.au.DeferredValue;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.HtmlBasedComponent;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.sys.ObjectPropertyAccess;
import org.zkoss.zk.ui.sys.PropertyAccess;
import org.zkoss.zk.ui.sys.StringPropertyAccess;
import org.zkoss.zul.Popup;

/**
 * The base class of most ZUL components. In addition to {@link HtmlBasedComponent},
 * it lets a component open a {@link Popup} on a click ({@link #setPopup}), on a
 * right click ({@link #setContext}) or on hover ({@link #setTooltip}), and fire
 * {@code onCtrlKey} on the keystrokes given to {@link #setCtrlKeys}.
 *
 * @author tomyeh
 */
public abstract class XulElement extends HtmlBasedComponent {
	/** AuxInfo: use a class (rather than multiple member) to save footprint */
	private AuxInfo _auxinf;

	/** Returns the keystrokes to intercept; each of them fires {@code onCtrlKey}
	 * ({@link org.zkoss.zk.ui.event.KeyEvent}).
	 * <p>Default: null.
	 * @return the keystrokes, or null if none
	 * @since 3.0.6
	 * @see #setCtrlKeys
	 */
	public String getCtrlKeys() {
		return _auxinf != null ? _auxinf.ctrlKeys : null;
	}

	/** Sets the keystrokes to intercept; each of them fires {@code onCtrlKey}
	 * ({@link org.zkoss.zk.ui.event.KeyEvent}).
	 *
	 * <p>The string is a sequence of the following:
	 * <dl>
	 * <dt>^k</dt>
	 * <dd>Ctrl+k, where k is a letter a~z, a digit 0~9 or one of the #-keys below, such as #f1</dd>
	 * <dt>@k</dt>
	 * <dd>Alt+k, where k is a letter a~z, a digit 0~9 or one of the #-keys below</dd>
	 * <dt>$n</dt>
	 * <dd>Shift+n, where n is one of the #-keys below.
	 * Note: $a ~ $z are not supported.</dd>
	 * <dt>#home</dt>
	 * <dd>Home</dd>
	 * <dt>#end</dt>
	 * <dd>End</dd>
	 * <dt>#ins</dt>
	 * <dd>Insert</dd>
	 * <dt>#del</dt>
	 * <dd>Delete</dd>
	 * <dt>#bak</dt>
	 * <dd>Backspace</dd> 
	 * <dt>#left</dt>
	 * <dd>Left arrow</dd>
	 * <dt>#right</dt>
	 * <dd>Right arrow</dd>
	 * <dt>#up</dt>
	 * <dd>Up arrow</dd>
	 * <dt>#down</dt>
	 * <dd>Down arrow</dd>
	 * <dt>#pgup</dt>
	 * <dd>PageUp</dd>
	 * <dt>#pgdn</dt>
	 * <dd>PageDown</dd>
	 * <dt>#f1 #f2 ... #f12</dt>
	 * <dd>The function keys F1, F2, ... F12</dd>
	 * <dt>%k</dt>
	 * <dd>Command(⌘)+k on Mac, where k is a letter a~z, a digit 0~9 or one of the #-keys (since 8.5.0)</dd>
	 * <dt>#tab</dt>
	 * <dd>Tab (since 9.5.1)</dd>
	 * <dt>#space</dt>
	 * <dd>Space (since 10.0.0)</dd>
	 * </dl>
	 *
	 * <p>Since 8.0.1, modifiers can be combined, such as {@code ^@k} for Ctrl+Alt+K
	 * and {@code ^$#f1} for Ctrl+Shift+F1.
	 *
	 * <p>For example,
	 * <dl>
	 * <dt>^a^d@c#f10#left#right</dt>
	 * <dd>It means you want to intercept Ctrl+A, Ctrl+D, Alt+C, F10,
	 * Left and Right.</dd>
	 * <dt>^#left</dt>
	 * <dd>It means Ctrl+Left.</dd>
	 * <dt>^#f1</dt>
	 * <dd>It means Ctrl+F1.</dd>
	 * <dt>@#f3</dt>
	 * <dd>It means Alt+F3.</dd>
	 * </dl>
	 *
	 * @param ctrlKeys the keystrokes to intercept; "" is converted to null, and null
	 * intercepts none. A string the client cannot parse is reported in the browser
	 * with an error message, and the keys set before it stay in effect at the client,
	 * although {@link #getCtrlKeys} returns the new string.
	 * @since 3.0.6
	 * @see #getCtrlKeys
	 */
	public void setCtrlKeys(String ctrlKeys) throws UiException {
		if (ctrlKeys != null && ctrlKeys.length() == 0)
			ctrlKeys = null;
		if (!Objects.equals(_auxinf != null ? _auxinf.ctrlKeys : null, ctrlKeys)) {
			initAuxInfo().ctrlKeys = ctrlKeys;
			smartUpdate("ctrlKeys", getCtrlKeys());
		}
	}

	/** Returns the ID of the popup ({@link Popup}), with its parameters, that appears
	 * when the user right-clicks on this component (the context menu), as given to
	 * {@link #setContext(String)}.
	 * After {@link #setContext(Popup)}, it is {@code uuid(<popup's UUID>)} followed by
	 * the parameters, if any.
	 *
	 * <p>Default: null (no context menu).
	 * @return the popup ID with its parameters, or null if no context menu
	 * @see #setContext(String)
	 */
	public String getContext() {
		return _auxinf != null && _auxinf.context != null ? (String) _auxinf.context.getValue() : null;
	}

	/** Sets the ID of the popup ({@link Popup}) that appears when the user
	 * right-clicks on this component (the context menu).
	 *
	 * <p>An {@code onOpen} event is sent to the context menu before it appears,
	 * so you can change it dynamically (for example, based on
	 * {@link org.zkoss.zk.ui.event.OpenEvent#getReference}) by listening to {@code onOpen}.
	 *
	 * <p>Note: to simplify the use, the client looks the ID up not only in the ID
	 * space of this component but in all ID spaces: first its own ID space, and then
	 * the other ID spaces in the same browser window (which might have one or
	 * multiple desktops).
	 *
	 * <p>(since 3.0.2) If two components have the same ID (in
	 * different ID spaces), specify the UUID with the format
	 * {@code uuid(comp_uuid)}. For example,
	 * <pre>{@code
	 * <label context="some"/>
	 * <label context="uuid(${some.uuid})"/>
	 * }</pre>
	 * Both reference a component whose ID is "some".
	 * If there are several components with that ID, the first label might
	 * reference any of them, while the second one references the component in
	 * its own ID space.
	 *
	 * <p>(since 3.6.3) The context menu can be opened at a position, as
	 * {@link Popup#open(org.zkoss.zk.ui.Component, String)} accepts, or at the
	 * coordinates {@code x} and {@code y}, with one of the following formats:
	 * <ul>
	 * <li>{@code id, position}</li>
	 * <li>{@code id, position=before_start}</li>
	 * <li>{@code id, x=15, y=20}</li>
	 * <li>{@code uuid(comp_uuid), position}</li>
	 * <li>{@code uuid(comp_uuid), x=15, y=20}</li>
	 * </ul>
	 * For example,
	 * <pre>{@code
	 * <button label="show" context="id, start_before"/>
	 * }</pre>
	 * <p>(since 6.5.2) The coordinates can also be JavaScript expressions
	 * enclosed in parentheses, for example,
	 * <pre>{@code
	 * <button label="show" context="id, x=(zk.currentPointer[0] + 10), y=(zk.currentPointer[1] - 10)"/>
	 * }</pre>
	 * <p>(since 7.0.0) With the parameter {@code type=toggle}, such as
	 * {@code context="id, type=toggle"}, a right click on this component while the
	 * context menu is open closes it instead of opening it again.
	 * @param context the ID or UUID of the popup, with optional parameters as above;
	 * null for no context menu
	 * @see #getContext
	 * @see #setContext(Popup)
	 */
	public void setContext(String context) {
		if (!Objects.equals(_auxinf != null ? _auxinf.context : null, context)) {
			initAuxInfo().context = new DeferedUuid(context);
			smartUpdate("context", _auxinf.context);
		}
	}

	/** Sets the popup that appears when the user right-clicks on this
	 * component (the context menu).
	 *
	 * <p>It is the same as {@code setContext("uuid(" + popup.getUuid() + ")")}, except
	 * the UUID is read when it is sent to the client, so the popup may get its
	 * UUID later, for example, when it is attached.
	 * @param popup the popup, or null for no context menu
	 * @since 3.0.2
	 * @see #setContext(String)
	 * @see Popup#open(org.zkoss.zk.ui.Component, String)
	 */
	public void setContext(Popup popup) {
		if (!Objects.equals(_auxinf != null ? _auxinf.context : null, popup)) {
			initAuxInfo().context = new DeferedUuid(popup);
			smartUpdate("context", _auxinf.context);
		}
	}

	/**
	 * Sets the context menu with its parameters, as {@link #setContext(String)}
	 * describes.
	 *
	 * <p>Note that the coordinates are ignored if a position is given.
	 *
	 * @param popup the popup, or null for no context menu
	 * @param position the position, such as "after_start", or null
	 * @param x the x coordinate, such as "50" or "(zk.currentPointer[0] + 10)", or null
	 * @param y the y coordinate, such as "50" or "(zk.currentPointer[1] + 10)", or null
	 * @param type {@code "toggle"}, as {@link #setContext(String)} describes, or null
	 *
	 * @since 8.5.0
	 * @see #setContext(Popup)
	 */
	public void setContextAttributes(Popup popup, String position, String x, String y, String type) {
		setContext(popup);
		if (_auxinf != null && _auxinf.context != null) {
			DeferedUuid pp = (DeferedUuid) _auxinf.context;
			pp.setPosition(position);
			pp.setCoordinates(x, y);
			pp.setType(type);
			smartUpdate("context", _auxinf.context);
		}
	}

	/** Returns the ID of the popup ({@link Popup}), with its parameters, that appears
	 * when the user clicks on this component, as given to {@link #setPopup(String)}.
	 * After {@link #setPopup(Popup)}, it is {@code uuid(<popup's UUID>)} followed by
	 * the parameters, if any.
	 *
	 * <p>Default: null (no popup).
	 * @return the popup ID with its parameters, or null if no popup
	 * @see #setPopup(String)
	 */
	public String getPopup() {
		return _auxinf != null && _auxinf.popup != null ? (String) _auxinf.popup.getValue() : null;
	}

	/** Sets the ID of the popup ({@link Popup}) that appears when the user
	 * clicks on this component.
	 *
	 * <p>An {@code onOpen} event is sent to the popup before it appears,
	 * so you can change it dynamically (for example, based on
	 * {@link org.zkoss.zk.ui.event.OpenEvent#getReference}) by listening to {@code onOpen}.
	 *
	 * <p>Note: to simplify the use, the client looks the ID up not only in the ID
	 * space of this component but in all ID spaces: first its own ID space, and then
	 * the other ID spaces in the same browser window (which might have one or
	 * multiple desktops).
	 *
	 * <p>(since 3.0.2) If two components have the same ID (in
	 * different ID spaces), specify the UUID with the format
	 * {@code uuid(comp_uuid)}.
	 *
	 * <p>(since 3.6.3) The popup can be opened at a position, as
	 * {@link Popup#open(org.zkoss.zk.ui.Component, String)} accepts, or at the
	 * coordinates {@code x} and {@code y}, with one of the following formats:
	 * <ul>
	 * <li>{@code id, position}</li>
	 * <li>{@code id, position=before_start}</li>
	 * <li>{@code id, x=15, y=20}</li>
	 * <li>{@code uuid(comp_uuid), position}</li>
	 * <li>{@code uuid(comp_uuid), x=15, y=20}</li>
	 * </ul>
	 * For example,
	 * <pre>{@code
	 * <button label="show" popup="id, start_before"/>
	 * }</pre>
	 * <p>(since 6.5.2) The coordinates can also be JavaScript expressions
	 * enclosed in parentheses, for example,
	 * <pre>{@code
	 * <button label="show" popup="id, x=(zk.currentPointer[0] + 10), y=(zk.currentPointer[1] - 10)"/>
	 * }</pre>
	 * <p>(since 7.0.0) With the parameter {@code type=toggle}, such as
	 * {@code popup="id, type=toggle"}, a click on this component while the popup
	 * is open closes it instead of opening it again.
	 * @param popup the ID or UUID of the popup, with optional parameters as above;
	 * null for no popup
	 * @see #getPopup
	 * @see #setPopup(Popup)
	 * @see Popup#open(org.zkoss.zk.ui.Component, String)
	 */
	public void setPopup(String popup) {
		if (!Objects.equals(_auxinf != null ? _auxinf.popup : null, popup)) {
			initAuxInfo().popup = new DeferedUuid(popup);
			smartUpdate("popup", _auxinf.popup);
		}
	}

	/** Sets the popup that appears when the user clicks on this component.
	 *
	 * <p>It is the same as {@code setPopup("uuid(" + popup.getUuid() + ")")}, except
	 * the UUID is read when it is sent to the client, so the popup may get its
	 * UUID later, for example, when it is attached.
	 * @param popup the popup, or null for no popup
	 * @since 3.0.2
	 * @see #setPopup(String)
	 */
	public void setPopup(Popup popup) {
		if (!Objects.equals(_auxinf != null ? _auxinf.popup : null, popup)) {
			initAuxInfo().popup = new DeferedUuid(popup);
			smartUpdate("popup", _auxinf.popup);
		}
	}

	/**
	 * Sets the popup with its parameters, as {@link #setPopup(String)} describes.
	 *
	 * <p>Note that the coordinates are ignored if a position is given.
	 *
	 * @param popup the popup, or null for no popup
	 * @param position the position, such as "after_start", or null
	 * @param x the x coordinate, such as "50" or "(zk.currentPointer[0] + 10)", or null
	 * @param y the y coordinate, such as "50" or "(zk.currentPointer[1] + 10)", or null
	 * @param type {@code "toggle"}, as {@link #setPopup(String)} describes, or null
	 *
	 * @since 8.5.0
	 * @see #setPopup(Popup)
	 */
	public void setPopupAttributes(Popup popup, String position, String x, String y, String type) {
		setPopup(popup);
		if (_auxinf != null && _auxinf.popup != null) {
			DeferedUuid pp = (DeferedUuid) _auxinf.popup;
			pp.setPosition(position);
			pp.setCoordinates(x, y);
			pp.setType(type);
			smartUpdate("popup", _auxinf.popup);
		}
	}

	/** Returns the ID of the popup ({@link Popup}), with its parameters, used as a
	 * tooltip when the mouse hovers over this component for a moment, as given to
	 * {@link #setTooltip(String)}.
	 * The tooltip disappears when the mouse moves away.
	 * After {@link #setTooltip(Popup)}, it is {@code uuid(<popup's UUID>)} followed by
	 * the parameters, if any.
	 *
	 * <p>Default: null (no tooltip).
	 * @return the popup ID with its parameters, or null if no tooltip
	 * @see #setTooltip(String)
	 */
	public String getTooltip() {
		return _auxinf != null && _auxinf.tooltip != null ? (String) _auxinf.tooltip.getValue() : null;
	}

	/** Sets the ID of the popup ({@link Popup}) used as a tooltip when the mouse
	 * hovers over this component for a moment.
	 *
	 * <p>An {@code onOpen} event is sent to the tooltip before it appears,
	 * so you can change it dynamically (for example, based on
	 * {@link org.zkoss.zk.ui.event.OpenEvent#getReference}) by listening to {@code onOpen}.
	 *
	 * <p>Note: to simplify the use, the client looks the ID up not only in the ID
	 * space of this component but in all ID spaces: first its own ID space, and then
	 * the other ID spaces in the same browser window (which might have one or
	 * multiple desktops).
	 *
	 * <p>(since 3.0.2) If two components have the same ID (in
	 * different ID spaces), specify the UUID with the format
	 * {@code uuid(comp_uuid)}.
	 *
	 * <p>(since 3.6.3) The tooltip can be opened at a position, as
	 * {@link Popup#open(org.zkoss.zk.ui.Component, String)} accepts, or at the
	 * coordinates {@code x} and {@code y}, and after a delay in milliseconds,
	 * with one of the following formats:
	 * <ul>
	 * <li>{@code id, position}</li>
	 * <li>{@code id, position=before_start, delay=500}</li>
	 * <li>{@code id, x=15, y=20}</li>
	 * <li>{@code uuid(comp_uuid), position}</li>
	 * <li>{@code uuid(comp_uuid), x=15, y=20}</li>
	 * </ul>
	 * For example,
	 * <pre>{@code
	 * <button label="show" tooltip="id, start_before"/>
	 * }</pre>
	 * <p>(since 6.5.2) The coordinates can also be JavaScript expressions
	 * enclosed in parentheses, for example,
	 * <pre>{@code
	 * <button label="show" tooltip="id, x=(zk.currentPointer[0] + 10), y=(zk.currentPointer[1] - 10)"/>
	 * }</pre>
	 *
	 * @param tooltip the ID or UUID of the popup, with optional parameters as above;
	 * null for no tooltip
	 * @see #getTooltip
	 * @see #setTooltip(Popup)
	 * @see Popup#open(org.zkoss.zk.ui.Component, String)
	 */
	public void setTooltip(String tooltip) {
		// ZK-816
		if (!Objects.equals(_auxinf != null ? _auxinf.tooltip : null, tooltip)) {
			initAuxInfo().tooltip = new DeferedUuid(tooltip);
			smartUpdate("tooltip", _auxinf.tooltip);
		}
	}

	/** Sets the popup used as a tooltip when the mouse hovers over this component
	 * for a moment.
	 *
	 * <p>It is the same as {@code setTooltip("uuid(" + popup.getUuid() + ")")}, except
	 * the UUID is read when it is sent to the client, so the popup may get its
	 * UUID later, for example, when it is attached.
	 * @param popup the popup, or null for no tooltip
	 * @since 3.0.2
	 * @see #setTooltip(String)
	 */
	public void setTooltip(Popup popup) {
		// ZK-816, component keep wrong tooltip reference if set tooltip before tooltip attached
		if (!Objects.equals(_auxinf != null ? _auxinf.tooltip : null, popup)) {
			initAuxInfo().tooltip = new DeferedUuid(popup);
			smartUpdate("tooltip", _auxinf.tooltip);
		}
	}

	/**
	 * Sets the tooltip with its parameters, as {@link #setTooltip(String)} describes.
	 *
	 * <p>Note that the coordinates are ignored if a position is given.
	 *
	 * @param popup the popup, or null for no tooltip
	 * @param position the position, such as "after_start", or null
	 * @param x the x coordinate, such as "50" or "(zk.currentPointer[0] + 10)", or null
	 * @param y the y coordinate, such as "50" or "(zk.currentPointer[1] + 10)", or null
	 * @param delay the delay before the tooltip opens, in milliseconds, or null
	 *
	 * @since 8.5.0
	 * @see #setTooltip(Popup)
	 */
	public void setTooltipAttributes(Popup popup, String position, String x, String y, Integer delay) {
		setTooltip(popup);
		if (_auxinf != null && _auxinf.tooltip != null) {
			DeferedUuid pp = (DeferedUuid) _auxinf.tooltip;
			pp.setPosition(position);
			pp.setCoordinates(x, y);
			pp.setDelay(delay);
			smartUpdate("tooltip", _auxinf.tooltip);
		}
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		render(renderer, "popup", getPopup());
		render(renderer, "context", getContext());
		// ZK-816
		render(renderer, "tooltip", getTooltip());
		render(renderer, "ctrlKeys", getCtrlKeys());
	}

	private static HashMap<String, PropertyAccess> _properties = new HashMap<String, PropertyAccess>(5);

	static {
		_properties.put("context", new ObjectPropertyAccess() {
			public void setValue(Component cmp, Object context) {
				if (context instanceof Popup)
					((XulElement) cmp).setContext((Popup) context);
				else if (context != null)
					((XulElement) cmp).setContext(String.valueOf(context));
			}

			public String getValue(Component cmp) {
				return ((XulElement) cmp).getContext();
			}
		});
		_properties.put("popup", new ObjectPropertyAccess() {
			public void setValue(Component cmp, Object popup) {
				if (popup instanceof Popup)
					((XulElement) cmp).setPopup((Popup) popup);
				else if (popup != null)
					((XulElement) cmp).setPopup(String.valueOf(popup));
			}

			public String getValue(Component cmp) {
				return ((XulElement) cmp).getPopup();
			}
		});

		_properties.put("tooltip", new ObjectPropertyAccess() {
			public void setValue(Component cmp, Object tooltip) {
				if (tooltip instanceof Popup)
					((XulElement) cmp).setTooltip((Popup) tooltip);
				else if (tooltip != null)
					((XulElement) cmp).setTooltip(String.valueOf(tooltip));
			}

			public String getValue(Component cmp) {
				return ((XulElement) cmp).getTooltip();
			}
		});

		_properties.put("ctrlKeys", new StringPropertyAccess() {
			public void setValue(Component cmp, String ctrlKeys) {
				((XulElement) cmp).setCtrlKeys(ctrlKeys);
			}

			public String getValue(Component cmp) {
				return ((XulElement) cmp).getCtrlKeys();
			}
		});
	}

	public PropertyAccess getPropertyAccess(String prop) {
		PropertyAccess pa = _properties.get(prop);
		if (pa != null)
			return pa;
		return super.getPropertyAccess(prop);
	}

	public Object clone() {
		final XulElement clone = (XulElement) super.clone();
		if (_auxinf != null)
			clone._auxinf = (AuxInfo) _auxinf.clone();
		return clone;
	}

	private final AuxInfo initAuxInfo() {
		if (_auxinf == null)
			_auxinf = new AuxInfo();
		return _auxinf;
	}

	/** Merge multiple members into an single object (and create on demand)
	 * to minimize the footprint
	 * @since 5.0.4
	 */
	private static class AuxInfo implements java.io.Serializable, Cloneable {
		/** The popup ID that will be shown when click. */
		private DeferredValue popup;
		/** The context ID that will be shown when right-click. */
		private DeferredValue context;
		/** The tooltip ID that will be shown when mouse-over. */
		private DeferredValue tooltip;
		private String ctrlKeys;

		public Object clone() {
			try {
				return super.clone();
			} catch (CloneNotSupportedException e) {
				throw new InternalError();
			}
		}
	}

	private static class DeferedUuid implements DeferredValue, Serializable {
		private static final long serialVersionUID = -122378869909137783L;

		private Popup popup;
		private String popupString;
		private String position;
		private String[] coordinates;
		private Integer delay;
		private String type;

		public DeferedUuid(String popupString) {
			super();
			this.popupString = popupString;
		}

		public DeferedUuid(Popup tooltip) {
			super();
			this.popup = tooltip;
		}

		public void setPosition(String position) {
			this.position = position;
		}

		public void setCoordinates(String x, String y) {
			this.coordinates = new String[]{x, y};
		}

		public void setDelay(Integer delay) {
			this.delay = delay;
		}

		public void setType(String type) {
			this.type = type;
		}

		public Object getValue() {
			if (popupString != null) {
				return popupString;
			} else if (popup != null) {
				String uuidString = "uuid(" + popup.getUuid() + ")";
				if (position != null) {
					uuidString += ", " + position;
				} else if (coordinates != null) {
					if (coordinates[0] != null)
						uuidString += ", x=" + coordinates[0];
					if (coordinates[1] != null)
						uuidString += ", y=" + coordinates[1];
				}
				if (delay != null) {
					uuidString += ", delay=" + delay;
				}
				if (type != null) {
					uuidString += ", type=" + type;
				}
				return uuidString;
			} else {
				return null;
			}
		}

		public int hashCode() {
			if (popupString != null) {
				return popupString.hashCode();
			} else if (popup != null) {
				return popup.hashCode();
			} else {
				return super.hashCode();
			}
		}

		public boolean equals(Object obj) {

			if (obj instanceof String) {
				return Objects.equals(popupString, obj);
			} else if (obj instanceof Popup) {
				return Objects.equals(popup, obj);
			} else if (obj == null) {
				return popup == null && popupString == null;
			} else {
				return false;
			}
		}
	}
}
