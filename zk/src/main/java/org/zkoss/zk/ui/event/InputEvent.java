/* InputEvent.java

	Purpose:
		
	Description:
		
	History:
		Tue Jun 14 17:39:00     2005, Created by tomyeh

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
 * Represents an event caused by the user entering something at the client,
 * such as {@link Events#ON_CHANGE} and {@link Events#ON_CHANGING}.
 * 
 * @author tomyeh
 */
public class InputEvent extends Event {
	private final String _val;
	private final Object _oldVal;
	private final boolean _selbk;
	private final int _start;

	/** Converts an AU request to an input event.
	 * Notice that this method converts the value to a string (an empty string
	 * if the request carries none); parse it yourself if you need another type.
	 * @param request the AU request sent from the client
	 * @param oldValue the previous value
	 * @return the event converted from the request
	 * @since 5.0.4
	 */
	public static final InputEvent getInputEvent(AuRequest request, Object oldValue) {
		final Map<String, Object> data = request.getData();
		final Object val = data.get("value");
		return new InputEvent(request.getCommand(), request.getComponent(), val == null ? "" : val.toString(), oldValue,
				AuRequests.getBoolean(data, "bySelectBack"), AuRequests.getInt(data, "start", 0));
	}

	/** Constructs an input-relevant event.
	 * @param name the name of the event
	 * @param target the component to receive this event,
	 * or null to indicate broadcasting the event to all root components.
	 * @param val the new value
	 * @param oldValue the previous value
	 * @since 5.0.4
	 */
	public InputEvent(String name, Component target, String val, Object oldValue) {
		this(name, target, val, oldValue, false, 0);
	}

	/** Constructs an input event
	 * @param name the name of the event
	 * @param target the component to receive this event,
	 * or null to indicate broadcasting the event to all root components.
	 * @param val the new value
	 * @param oldValue the previous value
	 * @param selbk whether this event is caused by the user selecting an item from a list.
	 * Currently, only combobox might set it to true for the onChanging
	 * event. See {@link #isChangingBySelectBack} for details.
	 * @param start the cursor position in the input element; see {@link #getStart}
	 * @since 5.0.4
	 */
	public InputEvent(String name, Component target, String val, Object oldValue, boolean selbk, int start) {
		super(name, target);
		_val = val;
		_oldVal = oldValue;
		_selbk = selbk;
		_start = start;
	}

	/** Returns the value that the user entered.
	 * @return the value entered by the user
	 */
	public final String getValue() {
		return _val;
	}

	/** Returns the value before the user's input.
	 * Notice that the class of the returned value depends on the component.
	 * For example, an instance of Double is returned if {@link org.zkoss.zul.Doublebox}
	 * is used.
	 * @return the value before the user's input
	 * @since 5.0.4
	 */
	public Object getPreviousValue() {
		return _oldVal;
	}

	/** Returns whether this event is {@code onChanging} and is caused by
	 * the user selecting one of the predefined values (a.k.a. items).
	 *
	 * <p>It is always false for the {@code onChange} event.
	 *
	 * <p>Currently, only combobox might set it to true for the onChanging
	 * event. It is useful when you implement autocomplete:
	 * for a better response, you usually don't filter out unmatched items
	 * if this method returns true. In other words, simply ignore
	 * the {@code onChanging} event if this method returns true when
	 * implementing autocomplete.
	 * @return true if the change is caused by selecting a predefined value
	 */
	public final boolean isChangingBySelectBack() {
		return _selbk;
	}

	/**
	 * Returns the cursor position in the input element (the start of the
	 * text selection) when the event was fired.
	 * @return the start position &gt;= 0
	 * @since 3.0.1
	 */
	public int getStart() {
		return _start;
	}
}
