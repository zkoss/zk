/* AuWriters.java

	Purpose:
		
	Description:
		
	History:
		Tue Dec  4 11:20:33     2007, Created by tomyeh

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.au;

import org.zkoss.json.JSONArray;
import org.zkoss.json.JSONObject;
import org.zkoss.lang.Library;
import org.zkoss.zk.au.http.HttpAuWriter;
import org.zkoss.zk.ui.UiException;

/**
 * Utilities to instantiate an implementation of {@link AuWriter}.
 *
 * @author tomyeh
 * @since 3.0.1
 */
public class AuWriters {
	private static Class _awCls;

	/** Returns the implementation class of {@link AuWriter} that
	 * will be used to generate the output to the client.
	 *
	 * <p>Default: {@link HttpAuWriter}.
	 * @return the implementation class; never null
	 */
	public static Class getImplementationClass() {
		return _awCls != null ? _awCls : HttpAuWriter.class;
	}

	/** Sets the implementation class of {@link AuWriter} that
	 * will be used to generate the output to the client.
	 * The class needs a public no-argument constructor, since
	 * {@link #newInstance} creates an instance with it.
	 * @param cls the implementation class. If null or {@link HttpAuWriter},
	 * the default ({@link HttpAuWriter}) is used.
	 * @throws IllegalArgumentException if cls does not implement {@link AuWriter}
	 */
	public static void setImplementationClass(Class cls) {
		if (cls != null)
			if (cls.equals(HttpAuWriter.class))
				cls = null;
			else if (!AuWriter.class.isAssignableFrom(cls))
				throw new IllegalArgumentException(cls + " must implement " + AuWriter.class.getName());
		_awCls = cls;
	}

	/** Creates an instance of {@link AuWriter}.
	 * @return a new instance of the implementation class
	 * ({@link #getImplementationClass}); never null
	 * @throws UiException if failed to instantiate the implementation class
	 */
	public static AuWriter newInstance() throws UiException {
		if (_awCls != null) {
			try {
				return (AuWriter) _awCls.newInstance();
			} catch (Exception ex) {
				throw UiException.Aide.wrap(ex);
			}
		}
		return new HttpAuWriter();
	}

	/** Returns a JSON object representing the output that will be sent
	 * to the client.
	 * <p>You could add the responses to the given array by invoking
	 * {@link #toJSON}.
	 *
	 * @param rs the array to hold the responses.
	 * To output a response, invoke {@link #toJSON} as follows:
	 * <code>rs.add(AuWriters.toJSON(response))</code>.
	 * @return the JSON object that holds the given array as its
	 * <code>rs</code> entry
	 * @since 5.0.5
	 */
	public static JSONObject getJSONOutput(JSONArray rs) {
		final JSONObject out = new JSONObject();
		out.put("rs", rs);
		return out;
	}

	/** Converts a response to a JSON array of its command and its encoded data
	 * ({@link AuResponse#getEncodedData}, which evaluates any
	 * {@link DeferredValue}).
	 * @param response the response to convert
	 * @return a JSON array of two elements: the command and the encoded data
	 * (null if the response has none)
	 * @since 5.0.5
	 */
	public static JSONArray toJSON(AuResponse response) {
		final JSONArray r = new JSONArray();
		r.add(response.getCommand());
		r.add(response.getEncodedData());
		return r;
	}

	/** The content type of the output.
	 * It is the library property <code>org.zkoss.zk.au.AuWriters.ContentType</code>,
	 * read once when this class is loaded.
	 * <p>Default: <code>text/plain;charset=UTF-8</code>.
	 * @since 3.5.0
	 */
	public static final String CONTENT_TYPE = Library.getProperty("org.zkoss.zk.au.AuWriters.ContentType", "text/plain;charset=UTF-8");
}
