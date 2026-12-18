/* AuResponse.java

	Purpose:
		
	Description:
		
	History:
		Tue May 31 11:35:49     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.au;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

import org.zkoss.json.JSONArray;
import org.zkoss.json.JSONAware;
import org.zkoss.json.JSONs;
import org.zkoss.lang.Objects;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Page;

/**
 * A response sent from the server to the client via
 * {@link org.zkoss.zk.ui.sys.UiEngine}.
 *
 * <p>Application developers rarely need access this class and its derived
 * directly.
 * Rather, use {@link org.zkoss.zk.ui.util.Clients} instead.
 * If you prefer to use the derives directly, you can use them with
 * {@link org.zkoss.zk.ui.Execution#addAuResponse}.
 *
 * @author tomyeh
 */
public class AuResponse {
	/** ZK-Error (5501) indicating the request is out-of-sequence.
	 * ZK-Error is returned as the response header of a failed AU request.
	 * @since 5.0.4
	 */
	public static final int SC_OUT_OF_SEQUENCE = 5501;
	/** ZK-Error (5502) indicating the request is aborted, because it
	 * is waiting too long for the completion of the previous request.
	 * ZK-Error is returned as the response header of a failed AU request.
	 * @since 6.5.2
	 */
	public static final int SC_ACTIVATION_TIMEOUT = 5502;

	/** The command of this response; never null nor empty. */
	protected String _cmd;
	private final Object _depends;
	/** The data of this response, or null if none.
	 * Each element is sent to the client after {@link #getEncodedData}
	 * converts it (a {@link DeferredValue} is evaluated first).
	 */
	protected Object[] _data;

	/** Constructs a component-independent response without data.
	 * @param cmd the command of the response (never null nor empty).
	 * @throws IllegalArgumentException if cmd is null or empty
	 * @since 5.0.0 (becomes public)
	 */
	public AuResponse(String cmd) {
		this(cmd, (Component) null, (Object[]) null);
	}

	/** Constructs a component-independent response.
	 *
	 * @param cmd the command of the response (never null nor empty).
	 * @param data the data. It can be null (no data at all), String, Date,
	 * {@link DeferredValue} and any kind of objects that
	 * the client accepts (marshaled by JSON).
	 * @throws IllegalArgumentException if cmd is null or empty
	 * @since 5.0.0 (becomes public)
	 */
	public AuResponse(String cmd, Object data) {
		this(cmd, (Component) null, data);
	}

	/** Constructs a component-independent response with multiple data.
	 * @param cmd the command of the response (never null nor empty).
	 * @param data the array of data (kept as is, not copied), or null for no data.
	 * Each element can be of the types that {@link #AuResponse(String, Object)} accepts.
	 * @throws IllegalArgumentException if cmd is null or empty
	 * @since 5.0.0 (becomes public)
	 */
	public AuResponse(String cmd, Object[] data) {
		this(cmd, (Component) null, data);
	}

	/** Constructs a response with one or zero data.
	 *
	 * @param cmd the command of the response (never null nor empty).
	 * @param depends specifies whether this response depends on whether
	 * the depends component.
	 * If depends is not null, this response shall be purged if the depends
	 * component is removed.
	 * If null, this response is called component-independent, and
	 * always sent to the client.
	 *
	 * <p>Note: info of the depends component doesn't send to the client.
	 * It is used only to optimize what responses to send.
	 *
	 * @param data specifies the data to be sent. If null, no data at all.
	 * @throws IllegalArgumentException if cmd is null or empty
	 * @since 5.0.0 (becomes public)
	 */
	public AuResponse(String cmd, Component depends, Object data) {
		this(cmd, depends, data != null ? new Object[] { data } : null);
	}

	/** Constructs a response with multiple data.
	 * @param cmd the command of the response (never null nor empty).
	 * @param depends the component that this response depends on, or null
	 * if component-independent (see {@link #AuResponse(String, Component, Object)}).
	 * @param data the array of data (kept as is, not copied), or null for no data.
	 * @throws IllegalArgumentException if cmd is null or empty
	 * @since 5.0.0 (becomes public)
	 */
	public AuResponse(String cmd, Component depends, Object[] data) {
		if (cmd == null || cmd.length() == 0)
			throw new IllegalArgumentException("cmd");
		_cmd = cmd;
		_depends = depends;
		_data = data;
	}

	/** Constructs a response with single data.
	 * @param cmd the command of the response (never null nor empty).
	 * @param depends the page that this response depends on, or null
	 * if component-independent. The response is purged if the page is removed.
	 * @param data the data to be sent. If null, no data at all.
	 * @throws IllegalArgumentException if cmd is null or empty
	 * @since 5.0.0 (becomes public)
	 */
	public AuResponse(String cmd, Page depends, Object data) {
		this(cmd, depends, data != null ? new Object[] { data } : null);
	}

	/** Constructs a response with multiple data.
	 * @param cmd the command of the response (never null nor empty).
	 * @param depends the page that this response depends on, or null
	 * if component-independent. The response is purged if the page is removed.
	 * @param data an array of data (null to ignore), kept as is, not copied.
	 * Each element can be of the types that {@link #AuResponse(String, Object)} accepts.
	 * @throws IllegalArgumentException if cmd is null or empty
	 * @since 5.0.0 (becomes public)
	 */
	public AuResponse(String cmd, Page depends, Object[] data) {
		if (cmd == null || cmd.length() == 0)
			throw new IllegalArgumentException("cmd");
		_cmd = cmd;
		_depends = depends;
		_data = data;
	}

	/** Returns the command of this response (never null).
	 * @return the command
	 */
	public String getCommand() {
		return _cmd;
	}

	/** Returns the evaluated result of the associated data of
	 * this response (might be null).
	 * 
	 * <p>Note: when this method is called, {@link DeferredValue}
	 * will be evaluated. Thus, don't call it until the rendering phase.
	 * If you want to access it other than the render phase,
	 * use {@link #getRawData} instead.
	 *
	 * <p>Note: it is a copy, so any modification to it won't affect
	 * the data of this response.
	 * <p>A {@link org.zkoss.zk.ui.Component} element is converted to its UUID
	 * reference (or to null if it is not attached to a page), and a
	 * {@link java.util.Date} element to a client-side date.
	 *
	 * @return the encoded data, or null if this response has no data
	 * @see #getRawData
	 * @since 5.0.0
	 */
	public List<Object> getEncodedData() {
		if (_data == null)
			return null;

		final JSONArray encdata = new JSONArray();
		for (int j = 0; j < _data.length; ++j) {
			Object d = _data[j];
			if (d instanceof DeferredValue)
				d = ((DeferredValue) d).getValue();
			if (d instanceof Component)
				d = new JSONComponent((Component) d);
			if (d instanceof Date)
				d = new JSONDate((Date) d);
			encdata.add(d);
		}
		return encdata;
	}

	/** Returns the associated data of this response in the original
	 * format (might be null).
	 * <p>Note: it is the array held by this response, not a copy. Don't change its value.
	 * @return the data, or null if this response has no data
	 * @see #getEncodedData
	 * @since 3.0.5
	 */
	public Object[] getRawData() {
		return _data;
	}

	/** Returns the component or page that this response depends on.
	 * If it is not null and the depends component/page is removed,
	 * this response shall be removed, too.
	 *
	 * <p>Note: the returned object is either a {@link Component} or a
	 * {@link Page}, or null if this response is component-independent.
	 * @return the component or page that this response depends on, or null
	 */
	public final Object getDepends() {
		return _depends;
	}

	/** Returns the override key. If null, this response will be appended.
	 * If not null, it overrides the previous response, if any, with
	 * the same override key and the same depends ({@link #getDepends}).
	 * <p>Default: return null.
	 * The derived class shall override this method if it prefers to send
	 * the last response in the same category.
	 * <p>Notice that if depends is null and the override key is not null,
	 * they are sharing a single namespace of an execution.
	 * <p>Notice that if {@link org.zkoss.zk.ui.AbstractComponent#response(String,AuResponse)}
	 * is called, this override key is ignored (and the first argument of
	 * the invocation is used).
	 * @return the override key, or null (the default) to append this response
	 * @since 5.0.2
	 */
	public String getOverrideKey() {
		return null;
	}

	public int hashCode() {
		int hash = 1;
		if (_data != null) {
			hash = 31 * hash + Arrays.hashCode(_data);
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
		//Don't call getCommand and getData since it causes
		//AuSetDeferredAttribute to evaluate the deferred value
		final StringBuffer sb = new StringBuffer(60).append("[cmd=").append(_cmd);
		if (_data != null && _data.length > 0) {
			sb.append(", data0=").append(_data[0]);
			if (_data.length > 1) {
				sb.append(", data1=").append(trimOutput(_data[1]));
				if (_data.length > 2)
					sb.append(", data2=").append(trimOutput(_data[2]));
			}
		}
		return sb.append(']').toString();
	}

	private static String trimOutput(Object data) {
		String s = Objects.toString(data);
		if (s == null)
			return null;
		s = s.trim();
		return s.length() <= 36 ? s : s.substring(0, 36) + "...";
	}

	/** Encodes a {@link Date} as a client-side date, when serialized to JSON.
	 */
	protected static class JSONDate implements JSONAware {
		private final Date _d;

		/** Constructs the wrapper of a date.
		 * @param d the date to encode
		 */
		public JSONDate(Date d) {
			_d = d;
		}

		public String toJSONString() {
			return "jq.j2d('" + JSONs.d2j(_d) + "')";
		}
	}

	/** Encodes a component as a reference to its widget (by UUID), when
	 * serialized to JSON. It is encoded as null if the component is not
	 * attached to a page.
	 */
	protected static class JSONComponent implements JSONAware {
		private final Component _comp;

		/** Constructs the wrapper of a component.
		 * @param comp the component to encode
		 */
		public JSONComponent(Component comp) {
			_comp = comp;
		}

		public String toJSONString() {
			return _comp.getPage() == null ? "null" : "{$u:'" + _comp.getUuid() + "'}";
		}
	}
}
