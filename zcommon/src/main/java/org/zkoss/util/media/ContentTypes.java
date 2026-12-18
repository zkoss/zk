/* ContentTypes.java

	Purpose:
		
	Description:
		
	History:
		Fri Oct  1 12:32:24     2004, Created by tomyeh

Copyright (C) 2004 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.util.media;

import java.util.Map;
import java.util.HashMap;
import java.io.InputStream;
import java.io.IOException;
import java.io.BufferedReader;
import java.io.InputStreamReader;

import de.thetaphi.forbiddenapis.SuppressForbidden;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.zkoss.lang.Library;
import org.zkoss.lang.Strings;
import org.zkoss.lang.SystemException;
import org.zkoss.mesg.MCommon;
import org.zkoss.mesg.Messages;

/**
 * Utilities relevant to content types.
 *
 * @author tomyeh
 */
public class ContentTypes {
	private static final Logger log = LoggerFactory.getLogger(ContentTypes.class);

	/** A map of (String format, String contentType). */
	private static final Map<String, String> _fmt2ct = new HashMap<String, String>(64);
	/** A map of (String contentType, String format). */
	private static final Map<String, String> _ct2fmt = new HashMap<String, String>(64);

	/** Constructs the utilities. Subclassing is allowed, but all methods
	 * are static.
	 */
	protected ContentTypes() {}

	private static MediaTypeResolver _mtr;

	/** Returns whether the content type is binary.
	 * @param ctype the content type, e.g., text/plain
	 * If ctype is null or empty, false is returned.
	 * @return true if ctype is not empty, and neither starts with "text/"
	 * nor contains "script"
	 * @since 3.0.6
	 */
	public static final boolean isBinary(String ctype) {
		return ctype != null && ctype.length() > 0
			&& !ctype.startsWith("text/") && ctype.indexOf("script") < 0;
	}

	/** Returns the content type of the specified format,
	 * such as "html" and "pdf", or null if not found (or format is null).
	 *
	 * <p>The format is trimmed and converted to lower case first. If it
	 * contains dots (e.g., "tar.gz") and is not found, the part after each
	 * dot is looked up in turn ("tar.gz" and then "gz").
	 *
	 * @param format the format, such as "html" and "pdf"
	 * @return the content type, such as "text/html", or null if not found
	 */
	public static final String getContentType(String format) {
		if (format == null)
			return null;

		format = format.trim().toLowerCase(java.util.Locale.ENGLISH);
		for (;;) {
			String fmt2ct;
			if (_mtr != null) {
				fmt2ct = _mtr.resolve(format);
				if (fmt2ct != null) return fmt2ct;
			}
			synchronized (_fmt2ct) {
				fmt2ct = _fmt2ct.get(format);
				if (fmt2ct != null) return fmt2ct;
			}

			int j = format.indexOf('.');
			if (j < 0) return null;
			format = format.substring(j + 1);
		}
	}
	/** Returns the format of the specified content type.
	 * The parameters after ';' (such as the charset) are ignored.
	 * If the content type is not registered, the part after '/' is returned
	 * (or the whole ctype if it contains no '/'), so it never returns null.
	 *
	 * @param ctype the content type, such as "text/html"
	 * @return the format, such as "html"
	 * @exception IllegalArgumentException if ctype is null
	 */
	public static final String getFormat(String ctype) {
		if (ctype == null)
			throw new IllegalArgumentException();

		ctype = ctype.trim().toLowerCase(java.util.Locale.ENGLISH);
		String format;
		synchronized (_ct2fmt) {
			format = _ct2fmt.get(ctype);
		}
		if (format == null) {
			//sometime, content type is "text/html;charset=UTF-8"
			int j = ctype.indexOf(';');
			if (j >= 0) {
				ctype = ctype.substring(0, j);
				synchronized (_ct2fmt) {
					format = _ct2fmt.get(ctype);
				}
			}
			if (format == null) {
				j = ctype.indexOf('/');
				format = j >= 0 ? ctype.substring(j + 1): ctype;
			}	
		}
		return format;
	}
	/** Adds additional binding of the format and content type.
	 *
	 * <p>You rarely need to invoke this method, unless your format is not
	 * by the default mapping.
	 *
	 * <p>The format and content type are kept as given, while
	 * {@link #getContentType} looks up a lower-case format and
	 * {@link #getFormat} a lower-case content type. Pass them in lower case.
	 *
	 * @param format the format, such as "pdf"
	 * @param ctype the content type, such as "application/pdf"
	 * @exception NullPointerException if format or ctype is null
	 */
	public static final void put(String format, String ctype) {
		if (format == null || ctype == null)
			throw new NullPointerException("format or ctype");

		synchronized (_fmt2ct) {
			_fmt2ct.put(format, ctype);
		}
		synchronized (_ct2fmt) {
			_ct2fmt.put(ctype, format);
		}
	}

	static {
		final String flnm =
			"/metainfo/org/zkoss/util/media/contentTypes.properties";
		if (!load(flnm))
			log.warn(Messages.get(MCommon.FILE_NOT_FOUND, flnm));
		load("/contentTypes.properties"); //override!
		String mtrImplClassName = Library.getProperty("org.zkoss.util.media.MediaTypeResolverImpl.class");
		if (mtrImplClassName != null) {
			try {
				_mtr = (MediaTypeResolver) Class.forName(mtrImplClassName).newInstance();
			} catch (Exception e) {
				log.warn("", e);
			}
		}
	}
	@SuppressForbidden
	private static final boolean load(String flnm) {
		final InputStream strm = ContentTypes.class.getResourceAsStream(flnm);
		if (strm == null)
			return false;

		BufferedReader in = null;
		//NOTE: we cannot use Properties.load because there might be replicated
		//mapping (e.g., jpg=images/jpg, jpg=images/jpeg)
		try {
			in = new BufferedReader(new InputStreamReader(strm));
			String line;
			while ((line = in.readLine()) != null) {
				final int j = line.indexOf('=');
				if (j < 0) {
					final int k = Strings.skipWhitespaces(line, 0);
					if (k < line.length() && line.charAt(k) != '#')
						log.warn("Ignored error;  illgal format: "+line);
					continue;
				}

				final String format = line.substring(0, j).trim();
				final String ctype = line.substring(j + 1).trim();
				if (format.length() == 0 || ctype.length() == 0) {
					log.warn("Ignored error;  illgal format: "+line);
					continue;
				}

				_fmt2ct.put(format, ctype);
				_ct2fmt.put(ctype, format);
			}
		} catch (IOException ex) {
			log.warn("Ingored error: Unable to read "+flnm, ex);
		} finally {
			if (in != null) {
				try {in.close();} catch (IOException e) {}
			}
			try {strm.close();} catch (Throwable ex) {}
		}
		return true;
	}
}
