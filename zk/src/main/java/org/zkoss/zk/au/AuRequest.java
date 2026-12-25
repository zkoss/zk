/* AuRequest.java

	Purpose:
		
	Description:
		
	History:
		Tue May 31 11:31:13     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.au;

import java.text.ParseException;
import java.util.Collections;
import java.util.Map;

import org.zkoss.json.JSONArray;
import org.zkoss.json.JSONs;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.ComponentNotFoundException;
import org.zkoss.zk.ui.Desktop;
import org.zkoss.zk.ui.Page;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.sys.ComponentCtrl;

/**
 * A request sent from the client to the server.
 *
 * @author tomyeh
 */
public class AuRequest {
	/** The option flag of {@link #getOptions} indicating that the request can
	 * be ignored by the server when the server is busy.
	 */
	public static final int BUSY_IGNORE = ComponentCtrl.CE_BUSY_IGNORE;
	/** The option flag of {@link #getOptions} indicating that the request can
	 * be ignored by the server when the server receives the same requests
	 * consecutively.
	 */
	public static final int REPEAT_IGNORE = ComponentCtrl.CE_REPEAT_IGNORE;
	/** The option flag of {@link #getOptions} indicating that the request can
	 * be ignored by the server when the server receives the same requests
	 * that was not processed yet.
	 */
	public static final int DUPLICATE_IGNORE = ComponentCtrl.CE_DUPLICATE_IGNORE;

	private final String _cmd;
	private final Desktop _desktop;
	private Integer _opts;
	private Page _page;
	private Component _comp;
	private final Map<String, Object> _data;
	/** Component's UUID. Used only if _comp is not specified directly. */
	private String _uuid;

	/** Constructor for a request sent from a component.
	 *
	 * @param desktop the desktop containing the component; never null.
	 * @param uuid the component ID (never null)
	 * @param cmd the command of the request (never null)
	 * @param data the data; might be null, which is treated as an empty map.
	 * The map is kept as is (not copied), and a value listed under the key
	 * <code>z$dateKeys</code> is converted from a string to a
	 * {@link java.util.Date} in place.
	 * @throws IllegalArgumentException if desktop, uuid or cmd is null
	 * @throws UiException if a value listed under <code>z$dateKeys</code>
	 * cannot be parsed as a date
	 * @since 5.0.0
	 */
	public AuRequest(Desktop desktop, String uuid, String cmd, Map<String, Object> data) {
		if (desktop == null || uuid == null || cmd == null)
			throw new IllegalArgumentException();
		_desktop = desktop;
		_uuid = uuid;
		_cmd = cmd;
		if (data != null)
			_data = parseType(data);
		else
			_data = Collections.emptyMap();
	}

	/** Constructor for a general request sent from client.
	 * This is usually used to ask server to log or report status.
	 *
	 * @param desktop the desktop that the request is sent to; never null.
	 * @param cmd the command of the request (never null)
	 * @param data the data; might be null, which is treated as an empty map.
	 * The map is kept as is (not copied), and a value listed under the key
	 * <code>z$dateKeys</code> is converted from a string to a
	 * {@link java.util.Date} in place.
	 * @throws IllegalArgumentException if desktop or cmd is null
	 * @throws UiException if a value listed under <code>z$dateKeys</code>
	 * cannot be parsed as a date
	 * @since 5.0.0
	 */
	public AuRequest(Desktop desktop, String cmd, Map<String, Object> data) {
		if (desktop == null || cmd == null)
			throw new IllegalArgumentException();
		_desktop = desktop;
		_cmd = cmd;
		if (data != null)
			_data = parseType(data);
		else
			_data = Collections.emptyMap();
	}

	private static Map<String, Object> parseType(Map<String, Object> data) {
		JSONArray dateKeys = (JSONArray) data.get("z$dateKeys");
		if (dateKeys != null) {
			for (Object key : dateKeys) {
				String strKey = (String) key;
				Object val = data.get(strKey);
				if (val instanceof String) {
					try {
						data.put(strKey, JSONs.j2d((String) val));
					} catch (ParseException ex) {
						throw new UiException("Failed to convert the value of " + strKey + ": " + val);
					}
				}
			}
		}
		return data;
	}

	/** Activates this request.
	 * <p>Used internally to identify the component and page after
	 * an execution is activated. Applications rarely need to access this
	 * method.
	 * <p>It looks up the component of {@link #getUuid} in the desktop;
	 * if there is none, it looks up the page of that UUID. Nothing happens
	 * for a general request (without a UUID).
	 * @throws ComponentNotFoundException if neither a component nor a page
	 * of the UUID is found
	 * @since 3.0.5
	 */
	public void activate() throws ComponentNotFoundException {
		if (_uuid != null) {
			_comp = _desktop.getComponentByUuidIfAny(_uuid);

			if (_comp != null) {
				_page = _comp.getPage();
			} else {
				_page = _desktop.getPageIfAny(_uuid); //it could be page UUID
				if (_page == null)
					throw new ComponentNotFoundException("Component not found: " + _uuid);
			}
		}
	}

	/** Returns the command of this request, such as onClick.
	 * @return the command (never null)
	 * @since 5.0.0
	 */
	public String getCommand() {
		return _cmd;
	}

	/** Returns the options,
	 * a combination of {@link #BUSY_IGNORE},
	 * {@link #DUPLICATE_IGNORE} and {@link #REPEAT_IGNORE}.
	 * <p>It is the flags that the component, found by {@link #activate},
	 * registers for the command in
	 * {@link org.zkoss.zk.ui.sys.ComponentCtrl#getClientEvents}
	 * (which may carry other flags of {@code ComponentCtrl} too).
	 * It is 0 if there is no such component or the command is not registered.
	 * @return the options
	 * @since 5.0.0
	 */
	public int getOptions() {
		if (_opts == null) {
			if (_comp != null)
				_opts = ((ComponentCtrl) _comp).getClientEvents().get(_cmd);
			if (_opts == null)
				_opts = Integer.valueOf(0);
		}
		return _opts.intValue();
	}

	/** Returns the desktop that this request is sent to; never null.
	 * @return the desktop
	 */
	public Desktop getDesktop() {
		return _desktop;
	}

	/** Returns the page that this request is applied for, or null
	 * if this request is a general request -- regardless any page or
	 * component.
	 * <p>It is available only after {@link #activate} is called.
	 * @return the page, or null if this is a general request or not activated yet
	 */
	public Page getPage() {
		return _page;
	}

	/** Returns the component that this request is applied for, or null
	 * if it applies to the whole page or a general request.
	 * <p>It is available only after {@link #activate} is called.
	 * @return the component, or null
	 */
	public Component getComponent() {
		return _comp;
	}

	/** Returns the UUID.
	 * In most case, it is the same as {@link #getComponent}'s {@link #getUuid}.
	 * However, they are not the same if the component of the UUID has been
	 * <i>merged</i> (as a stub component, such as {@link org.zkoss.zk.ui.sys.StubComponent})
	 * into another one.
	 * <p>It is null for a general request.
	 * @return the UUID of the component or page, or null
	 * @since 6.0.0
	 */
	public String getUuid() {
		return _uuid;
	}

	/** Returns the data of this request.
	 * If the client sends a string, a number or an array as data,
	 * the data can be retrieved by the key, "". For example,
	 * <code>getData().get("")</code>. A boolean is wrapped the same way
	 * in the default client encoding.
	 *
	 * <p>This method never returns null.
	 * If no data at all, it simply returns an empty map.
	 * @return the data (never null). It is the map given to the constructor,
	 * not a copy; the empty map returned for no data is not modifiable.
	 * @since 5.0.0
	 */
	public Map<String, Object> getData() {
		return _data;
	}

	public int hashCode() {
		int hash = 1;
		if (_uuid != null) {
			hash = 31 * hash + _uuid.hashCode();
		}
		if (_comp != null) {
			hash = 31 * hash + _comp.hashCode();
		}
		if (_cmd != null) {
			hash = 31 * hash + _cmd.hashCode();
		}
		return hash;
	}

	public final boolean equals(Object o) {
		return this == o;
	}

	public String toString() {
		if (_comp != null)
			return "[comp=" + _comp + ", uuid=" + _uuid + ", cmd=" + _cmd + ']';
		else if (_page != null)
			return "[page=" + _page + ", cmd=" + _cmd + ']';
		else
			return "[uuid=" + _uuid + ", cmd=" + _cmd + ']';
	}
}
