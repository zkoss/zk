/* ServletFns.java

	Purpose:
		
	Description:
		
	History:
		Mon Apr 11 15:13:44     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.web.fn;

import java.io.IOException;
import java.io.Writer;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;

import org.zkoss.lang.Library;
import org.zkoss.lang.Strings;
import org.zkoss.web.servlet.dsp.DspException;
import org.zkoss.web.servlet.dsp.action.ActionContext;
import org.zkoss.web.servlet.http.Encodes;
import org.zkoss.web.servlet.xel.RequestContext;
import org.zkoss.web.servlet.xel.RequestContexts;
import org.zkoss.web.theme.StandardTheme;
import org.zkoss.web.theme.StandardTheme.ThemeOrigin;
import org.zkoss.web.theme.Theme;

/**
 * Providing servlet relevant functions for EL.
 *
 * <p>Except {@link #getCurrentContext} and {@link #render}, the functions need
 * the current {@link RequestContext} (see {@link RequestContexts#push}) and
 * throw a NullPointerException if there is none. The exception is a null URL
 * passed to {@link #resolveThemeURL} or {@link #encodeThemeURL}: it returns null.
 *
 * @author tomyeh
 */
public class ServletFns {
	/** Constructor for subclasses; all functions of this class are static. */
	protected ServletFns() {
	}

	/** Encodes a URL.
	 *
	 * <p>If an URI contains "*", it will be replaced with a proper Locale.
	 * For example, if the current Locale is zh_TW and the resource is
	 * named "ab*.cd", then it searches "ab_zh_TW.cd", "ab_zh.cd" and
	 * then "ab.cd", until any of them is found.
	 *
	 * <blockquote>Note: "*" must be right before ".", or the last character.
	 * For example, "ab*.cd" and "ab*" are both correct, while
	 * "ab*cd" and "ab*\/cd" are ignored.</blockquote>
	 *
	 * <p>If an URI contains two "*", the first "*" will be replaced with
	 * a browser code and the second with a proper locale.
	 * The browser code depends on what browser
	 * the user are used to visit the web site.
	 * Currently, the code for Safari is "saf", Opera is "opr" and all
	 * others are "moz".
	 * Thus, in the above example, if the resource is named "ab**.cd"
	 * and Firefox is used, then it searches "abmoz_zh_TW.cd", "abmoz_zh.cd"
	 * and then "abmoz.cd", until any of them is found.
	 * @param uri the URI to encode; null and empty are returned as is by the default
	 * encoder
	 * @return the encoded URL; see {@link Encodes#encodeURL}
	 * @throws ServletException if the URI cannot be encoded
	 */
	public static String encodeURL(String uri) throws ServletException {
		return Encodes.encodeURL(getCurrentServletContext(), getCurrentRequest(), getCurrentResponse(), uri);
	}

	/**
	 * Encodes a URL with theme key injected: it resolves the URL with
	 * {@link #resolveThemeURL} and then encodes it with {@link #encodeURL}.
	 * @param s the string to encode
	 * @return the encoded string or null if s is null
	 * @throws ServletException if the URL cannot be encoded
	 * @since 6.0.0
	 */
	public static final String encodeThemeURL(String s) throws ServletException {
		if (s == null)
			return null;

		return encodeURL(resolveThemeURL(s));
	}

	private static final String THEME_FOLDER_ROOT = "org.zkoss.theme.folder.root";

	/**
	 * Resolves a URL to point to resource served by the current theme.
	 *
	 * <p>The URL is returned unchanged if the current theme is
	 * {@link StandardTheme#DEFAULT_NAME} or has a blank name. Otherwise, the first
	 * "~./" is replaced with "~./&lt;theme&gt;/" for a theme packaged in a JAR,
	 * or with "/&lt;root&gt;/&lt;theme&gt;/" for a theme served from a folder, where
	 * root is the library property <code>org.zkoss.theme.folder.root</code>
	 * (default: "theme").
	 * @param url the default theme url to resolve
	 * @return the resolved url, or null if url is null or the current theme
	 * is not a {@link StandardTheme}
	 * @since 6.5.2
	 */
	public static final String resolveThemeURL(String url) {
		if (url == null)
			return null;

		String themeName = ThemeFns.getCurrentTheme();
		String prefix = Library.getProperty(THEME_FOLDER_ROOT, "theme");

		String resolved = null;

		if (Strings.isBlank(themeName) || StandardTheme.DEFAULT_NAME.equals(themeName))
			resolved = url;
		else {
			Theme theme = ThemeFns.getThemeRegistry().getTheme(themeName);
			if (theme instanceof StandardTheme) {
				if (((StandardTheme) theme).getOrigin() == ThemeOrigin.JAR)
					resolved = url.replaceFirst("~./", "~./" + themeName + "/");
				else
					resolved = url.replaceFirst("~./", "/" + prefix + "/" + themeName + "/");
			}
		}
		return resolved;
	}

	/** Returns the current EL context.
	 * @return the current context, or null if none has been pushed
	 */
	public static RequestContext getCurrentContext() {
		return RequestContexts.getCurrent();
	}

	/** Returns the current output.
	 * @return the writer of the current context
	 * @throws IOException if the writer cannot be obtained
	 */
	public static Writer getCurrentOut() throws IOException {
		return getCurrentContext().getOut();
	}

	/** Returns the current servlet context, or null if not available.
	 * @return the servlet context of the current context, or null if it has none
	 */
	public static ServletContext getCurrentServletContext() {
		return getCurrentContext().getServletContext();
	}

	/** Returns the current servlet request, or null if not available.
	 * @return the request of the current context, or null if it has none
	 */
	public static ServletRequest getCurrentRequest() {
		return getCurrentContext().getRequest();
	}

	/** Returns the current servlet response, or null if not available.
	 * @return the response of the current context, or null if it has none
	 */
	public static ServletResponse getCurrentResponse() {
		return getCurrentContext().getResponse();
	}

	/** Renders the DSP fragment from EL.
	 *
	 * @param ac the action context; never null.
	 * @throws IOException if it fails to write the output
	 */
	public static void render(ActionContext ac) throws DspException, IOException {
		ac.renderFragment(null);
	}
}
