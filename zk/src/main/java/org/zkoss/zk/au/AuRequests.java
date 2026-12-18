/* AuRequests.java

	Purpose:
		
	Description:
		
	History:
		Sat Nov 29 21:34:32     2008, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
package org.zkoss.zk.au;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Desktop;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.event.MouseEvent;

/**
 * Utilities to convert {@link AuRequest} to {@link org.zkoss.zk.ui.event.Event}
 * or its deriving classes.
 * 
 * @author tomyeh
 * @since 5.0.0
 */
public class AuRequests {
	/** Converts a list of component UUIDs to a set of components.
	 * Each UUID is trimmed before the lookup, and a UUID whose component
	 * is no longer in the desktop (e.g., removed by a previous request)
	 * is skipped.
	 *
	 * @param <T> the type of the components the caller expects. It is not checked.
	 * @param desktop the desktop to look the components up.
	 * @param uuids the UUIDs of the components. If null, an empty set is returned.
	 * @return a new set of the found components, in the order of the UUIDs
	 * (never null).
	 */
	@SuppressWarnings("unchecked")
	public static <T extends Component> Set<T> convertToItems(Desktop desktop, List<String> uuids) {
		final Set<T> items = new LinkedHashSet<T>();
		if (uuids != null)
			for (String uuid : uuids) {
				final Component item = desktop.getComponentByUuidIfAny(uuid.trim());
				if (item != null)
					items.add((T) item);
				//notice that it might be null (since the items might be
				//removed by the last request)
			}
		return items;
	}

	/** Parses the key flags of a mouse event.
	 * It reads the boolean entries <code>altKey</code>, <code>ctrlKey</code>,
	 * <code>shiftKey</code> and <code>metaKey</code>, and the number entry
	 * <code>which</code> (1, 2 and 3 for the left, middle and right button).
	 * @param data the data of the AU request. If null, 0 is returned.
	 * @return a combination of {@link MouseEvent#ALT_KEY},
	 * {@link MouseEvent#CTRL_KEY}, {@link MouseEvent#SHIFT_KEY},
	 * {@link MouseEvent#META_KEY}, {@link MouseEvent#LEFT_CLICK},
	 * {@link MouseEvent#MIDDLE_CLICK} and {@link MouseEvent#RIGHT_CLICK}.
	 */
	public static int parseKeys(Map<String, Object> data) {
		int keys = 0;
		if (data != null) {
			if (getBoolean(data, "altKey"))
				keys |= MouseEvent.ALT_KEY;
			if (getBoolean(data, "ctrlKey"))
				keys |= MouseEvent.CTRL_KEY;
			if (getBoolean(data, "shiftKey"))
				keys |= MouseEvent.SHIFT_KEY;
			if (getBoolean(data, "metaKey"))
				keys |= MouseEvent.META_KEY;
			switch (getInt(data, "which", -1)) {
			case 1:
				keys |= MouseEvent.LEFT_CLICK;
				break;
			case 2:
				keys |= MouseEvent.MIDDLE_CLICK;
				break;
			case 3:
				keys |= MouseEvent.RIGHT_CLICK;
				break;
			}
		}
		return keys;
	}

	/** Returns the inner width of an AU request representing the update
	 * of inner width.
	 * @param request the AU request; its data is read with the key "".
	 * @return the inner width, or null if the request carries none
	 * @throws ClassCastException if the data is not a string
	 */
	public static String getInnerWidth(AuRequest request) throws UiException {
		return (String) request.getData().get("");
	}

	/** Returns the result of an AU request representing the update result.
	 * The result is stored in the desktop as an attribute named by the
	 * <code>contentId</code> entry of the data, and this method removes it
	 * from the desktop, so it can be retrieved once only.
	 * @param request the AU request
	 * @return the result (never null)
	 * @throws UiException if no such attribute is found
	 * @throws ClassCastException if the contentId entry is not a string
	 */
	public static Object getUpdateResult(AuRequest request) throws UiException {
		final String key = (String) request.getData().get("contentId");
		final Object result = request.getDesktop().removeAttribute(key);
		if (result == null)
			throw new UiException("Content not found: " + key);
		return result;
	}

	/** Returns the integer value of the specified key in the data.
	 * It is the same as <code>getInt(data, key, defVal, false)</code>.
	 * @param data the data of an AU request.
	 * @param key the key of the entry.
	 * @param defVal the default value; used if not found.
	 * @return the integer value, or defVal if the entry is missing or null
	 * @throws ClassCastException if the value is not a {@link Number}
	 */
	public static int getInt(Map<String, Object> data, String key, int defVal) {
		final Object o = data.get(key);
		return o != null ? ((Number) o).intValue() : defVal;
	}

	/** Returns the integer value of the specified key in the data.
	 * @param data the data of an AU request.
	 * @param key the key of the entry.
	 * @param defVal the default value; used if not found.
	 * @param silent whether not to throw an exception if failed to convert.
	 * If true, defVal is returned instead.
	 * @return the integer value, or defVal if the entry is missing or null
	 * @throws ClassCastException if silent is false and the value is not a
	 * {@link Number}
	 * @since 5.0.2
	 */
	public static int getInt(Map<String, Object> data, String key, int defVal, boolean silent) {
		if (silent)
			try {
				return getInt(data, key, defVal);
			} catch (Throwable ex) {
				return defVal;
			}
		return getInt(data, key, defVal);
	}

	/** Returns the long value of the specified key in the data.
	 * It is the same as <code>getLong(data, key, defVal, false)</code>.
	 * @param data the data of an AU request.
	 * @param key the key of the entry.
	 * @param defVal the default value; used if not found.
	 * @return the long value, or defVal if the entry is missing or null
	 * @throws ClassCastException if the value is not a {@link Number}
	 */
	public static long getLong(Map<String, Object> data, String key, long defVal) {
		final Object o = data.get(key);
		return o != null ? ((Number) o).longValue() : defVal;
	}

	/** Returns the long value of the specified key in the data.
	 * @param data the data of an AU request.
	 * @param key the key of the entry.
	 * @param defVal the default value; used if not found.
	 * @param silent whether not to throw an exception if failed to convert.
	 * If true, defVal is returned instead.
	 * @return the long value, or defVal if the entry is missing or null
	 * @throws ClassCastException if silent is false and the value is not a
	 * {@link Number}
	 * @since 5.0.2
	 */
	public static long getLong(Map<String, Object> data, String key, long defVal, boolean silent) {
		if (silent)
			try {
				return getLong(data, key, defVal);
			} catch (Throwable ex) {
				return defVal;
			}
		return getLong(data, key, defVal);
	}

	/** Returns the double value of the specified key in the data.
	 * It is the same as <code>getDouble(data, key, defVal, false)</code>.
	 * @param data the data of an AU request.
	 * @param key the key of the entry.
	 * @param defVal the default value; used if not found.
	 * @return the double value, or defVal if the entry is missing or null
	 * @throws ClassCastException if the value is not a {@link Number}
	 * @since 7.0.1
	 */
	public static double getDouble(Map<String, Object> data, String key, long defVal) {
		final Object o = data.get(key);
		return o != null ? ((Number) o).doubleValue() : defVal;
	}

	/** Returns the double value of the specified key in the data.
	 * @param data the data of an AU request.
	 * @param key the key of the entry.
	 * @param defVal the default value; used if not found.
	 * @param silent whether not to throw an exception if failed to convert.
	 * If true, defVal is returned instead.
	 * @return the double value, or defVal if the entry is missing or null
	 * @throws ClassCastException if silent is false and the value is not a
	 * {@link Number}
	 * @since 7.0.1
	 */
	public static double getDouble(Map<String, Object> data, String key, long defVal, boolean silent) {
		if (silent)
			try {
				return getDouble(data, key, defVal);
			} catch (Throwable ex) {
				return defVal;
			}
		return getDouble(data, key, defVal);
	}

	/** Returns whether the specified key is defined and not false.
	 * It is false if the entry is missing, null or {@link Boolean#FALSE};
	 * otherwise (including a non-boolean value, such as a string), true.
	 * @param data the data of an AU request.
	 * @param key the key of the entry.
	 * @return whether the entry is defined and not false
	 */
	public static boolean getBoolean(Map<String, Object> data, String key) {
		final Object o = data.get(key);
		return o != null && (!(o instanceof Boolean) || ((Boolean) o).booleanValue());
	}
}
