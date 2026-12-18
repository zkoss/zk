/* AbstractLoader.java

	Purpose:
		
	Description:
		
	History:
		Fri Jun  3 09:45:42     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.util.resource;

import java.io.File;
import java.net.URL;
import java.net.URLConnection;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.zkoss.util.URLs;

/**
 * A skeletal implementation that assumes the source is either URL or File.
 *
 * @author tomyeh
 */
public abstract class AbstractLoader<K, V> implements Loader<K, V> {
	private static final Logger log = LoggerFactory.getLogger(AbstractLoader.class);

	/** Returns whether to call {@link #getLastModified}.
	 *
	 * @param src the source of the resource
	 * @param expiredMillis how many milli-seconds are expired after the last check
	 * @return true if expiredMillis is positive
	 */
	public boolean shallCheck(K src, long expiredMillis) {
		return expiredMillis > 0;
		//FUTURE: prolong if src.url's protocol is http, https or ftp
	}
	/** Returns the last modified time of the source, which must be a URL
	 * or a File.
	 * If the modified time is unknown, 0 is returned (so it is not reloaded).
	 * If the source cannot be accessed (URL) or does not exist (File), -1 is returned.
	 *
	 * @param src the URL or File of the resource
	 * @return the last modified time, 0 if unknown, or -1 if reload is required
	 * or not exists
	 * @exception NullPointerException if src is null
	 * @exception IllegalArgumentException if src is neither a URL nor a File
	 */
	public long getLastModified(K src) {
		if (src instanceof URL) {
			URLConnection conn = null;
			try {
				URL url = (URL) src;
				// prevent SSRF attack
				url = URLs.sanitizeURL(url);
				conn = url.openConnection();
				final long v = conn.getLastModified();
				return v != -1 ? v : 0; //not to reload if unknown (5.0.6 for better performance)
			} catch (Throwable ex) {
				return -1; //reload (might be removed)
			} finally {
				if (conn != null) {
					try {
						conn.getInputStream().close();
					} catch (Throwable e) {
						log.warn("The connection cannot be closed", e);
					}
				}
			}
		} else if (src instanceof File) {
			final long v = ((File) src).lastModified();
			return v == -1 ? 0 : //not to reload if unknown (5.0.6 for better performance)
				v == 0 ? -1 : v; //0 means nonexistent so reload
		} else if (src == null) {
			throw new NullPointerException();
		} else {
			throw new IllegalArgumentException("Unknown source: " + src + "\nOnly File and URL are supported");
		}
	}
}
