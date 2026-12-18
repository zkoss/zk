/* KeyEvent.java

	Purpose:
		
	Description:
		
	History:
		Tue Sep 27 09:15:39     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.event;

import java.util.Map;

import org.zkoss.zk.au.AuRequest;
import org.zkoss.zk.au.AuRequests;
import org.zkoss.zk.ui.Component;

/**
 * Represents a key pressed by the user, such as the onOK, onCancel and onCtrlKey events.
 * The constants are the key codes ({@link #getKeyCode}) of the common special keys.
 * 
 * @author tomyeh
 */
public class KeyEvent extends Event {
	/** The key code of the F1 key. */
	public static final int F1 = 112;
	/** The key code of the F2 key. */
	public static final int F2 = 113;
	/** The key code of the F3 key. */
	public static final int F3 = 114;
	/** The key code of the F4 key. */
	public static final int F4 = 115;
	/** The key code of the F5 key. */
	public static final int F5 = 116;
	/** The key code of the F6 key. */
	public static final int F6 = 117;
	/** The key code of the F7 key. */
	public static final int F7 = 118;
	/** The key code of the F8 key. */
	public static final int F8 = 119;
	/** The key code of the F9 key. */
	public static final int F9 = 120;
	/** The key code of the F10 key. */
	public static final int F10 = 121;
	/** The key code of the F11 key. */
	public static final int F11 = 122;
	/** The key code of the F12 key. */
	public static final int F12 = 123;

	/** The key code of the Page Up key. */
	public static final int PAGE_UP = 33;
	/** The key code of the Page Down key. */
	public static final int PAGE_DOWN = 34;
	/** The key code of the End key. */
	public static final int END = 35;
	/** The key code of the Home key. */
	public static final int HOME = 36;
	/** The key code of the Left arrow key. */
	public static final int LEFT = 37;
	/** The key code of the Up arrow key. */
	public static final int UP = 38;
	/** The key code of the Right arrow key. */
	public static final int RIGHT = 39;
	/** The key code of the Down arrow key. */
	public static final int DOWN = 40;

	/** The key code of the Insert key. */
	public static final int INSERT = 45;
	/** The key code of the Delete key. */
	public static final int DELETE = 46;

	/** Converts an AU request to a key event.
	 * @param request the AU request sent from the client
	 * @return the key event converted from the request
	 * @since 5.0.0
	 */
	public static final KeyEvent getKeyEvent(AuRequest request) {
		final Map<String, Object> data = request.getData();
		return new KeyEvent(request.getCommand(), request.getComponent(), AuRequests.getInt(data, "keyCode", 0),
				AuRequests.getBoolean(data, "ctrlKey"), AuRequests.getBoolean(data, "shiftKey"),
				AuRequests.getBoolean(data, "altKey"), AuRequests.getBoolean(data, "metaKey"),
				request.getDesktop().getComponentByUuidIfAny((String) data.get("reference")));
	}

	private final int _keyCode;
	private final boolean _ctrlKey, _shiftKey, _altKey, _metaKey;
	private final Component _ref;

	/** Constructs a key event without a reference component.
	 * @param name the event name, such as {@link Events#ON_OK} or {@link Events#ON_CTRL_KEY}
	 * @param target the component that receives the event
	 * @param keyCode the key code of the pressed key
	 * @param ctrlKey whether the Ctrl key is pressed
	 * @param shiftKey whether the Shift key is pressed
	 * @param altKey whether the Alt key is pressed
	 */
	public KeyEvent(String name, Component target, int keyCode, boolean ctrlKey, boolean shiftKey, boolean altKey) {
		this(name, target, keyCode, ctrlKey, shiftKey, altKey, null);
	}

	/** Constructs a key event.
	 * @param name the event name, such as {@link Events#ON_OK} or {@link Events#ON_CTRL_KEY}
	 * @param target the component that receives the event
	 * @param keyCode the key code of the pressed key
	 * @param ctrlKey whether the Ctrl key is pressed
	 * @param shiftKey whether the Shift key is pressed
	 * @param altKey whether the Alt key is pressed
	 * @param ref the component that causes the event, or null; see {@link #getReference}
	 */
	public KeyEvent(String name, Component target, int keyCode, boolean ctrlKey, boolean shiftKey, boolean altKey,
			Component ref) {
		this(name, target, keyCode, ctrlKey, shiftKey, altKey, false, ref);
	}

	/**
	 * Constructs a key event, including the state of the Meta key.
	 * @param name the event name, such as {@link Events#ON_OK} or {@link Events#ON_CTRL_KEY}
	 * @param target the component that receives the event
	 * @param keyCode the key code of the pressed key
	 * @param ctrlKey whether the Ctrl key is pressed
	 * @param shiftKey whether the Shift key is pressed
	 * @param altKey whether the Alt key is pressed
	 * @param metaKey whether the Meta key is pressed
	 * @param ref the component that causes the event, or null; see {@link #getReference}
	 */
	public KeyEvent(String name, Component target, int keyCode, boolean ctrlKey, boolean shiftKey, boolean altKey, boolean metaKey,
			Component ref) {
		super(name, target);
		_keyCode = keyCode;
		_ctrlKey = ctrlKey;
		_shiftKey = shiftKey;
		_altKey = altKey;
		_metaKey = metaKey;
		_ref = ref;
	}

	/** Returns the key code of the pressed key, such as {@link #F1} or {@link #DELETE}.
	 * @return the key code of the pressed key
	 */
	public final int getKeyCode() {
		return _keyCode;
	}

	/** Returns whether CTRL is pressed.
	 * @return true if the Ctrl key is pressed
	 */
	public final boolean isCtrlKey() {
		return _ctrlKey;
	}

	/** Returns whether SHIFT is pressed.
	 * @return true if the Shift key is pressed
	 */
	public final boolean isShiftKey() {
		return _shiftKey;
	}

	/** Returns whether ALT is pressed.
	 * @return true if the Alt key is pressed
	 */
	public final boolean isAltKey() {
		return _altKey;
	}

	/** Returns whether META is pressed.
	 * @return true if the Meta key is pressed
	 */
	public final boolean isMetaKey() {
		return _metaKey;
	}

	/**
	 * Returns the reference item, i.e., the component that causes the key event to
	 * be fired, or null if not available.
	 *
	 * @return the reference component, or null if not available
	 * @since 3.0.6
	 */
	public Component getReference() {
		return _ref;
	}
}
