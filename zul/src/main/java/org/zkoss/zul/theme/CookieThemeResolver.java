/* CookieThemeResolver.java

	Purpose:

	Description:

	History:
		Mar 14, 2013 04:46:08 PM, Created by neillee

Copyright (C) 2013 Potix Corporation. All Rights Reserved.

*/
package org.zkoss.zul.theme;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.zkoss.lang.Strings;
import org.zkoss.web.theme.ThemeResolver;

/**
 * A standard implementation of ThemeResolver
 * Retrieves and stores theme names via cookie named "zktheme".
 *
 * ZK CE/PE/EE
 * @author neillee
 * @since 6.5.2
 */
public class CookieThemeResolver implements ThemeResolver {

	private static final String THEME_COOKIE_KEY = "zktheme";

	/**
	 * Retrieves theme name from Cookie
	 * <p>A cookie value that is blank or contains any of the characters
	 * <code>/ \ . : ? &amp; = % #</code> or a space is ignored.
	 * @param request the request that carries the cookies
	 * @return theme name stored in Cookie, or "" if not found
	 * @since 6.5.2
	 */
	public String getTheme(HttpServletRequest request) {
		Cookie[] cookies = request.getCookies();
		if (cookies == null)
			return "";
		for (Cookie c : cookies) {
			if (THEME_COOKIE_KEY.equals(c.getName())) {
				String themeName = c.getValue();
				if (isValidName(themeName))
					return themeName;
			}
		}
		return "";
	}

	private boolean isValidName(String themeName) {
		if (Strings.isBlank(themeName)) return false;
		for (int j = 0, len = themeName.length(); j < len; ++j) {
			char cc = themeName.charAt(j);

			if (cc == '/' || cc == '\\' || cc == '.' || cc == ':' || cc == '?' || cc == '&' || cc == '=' || cc == '%' || cc == '#' || cc == ' ')
				return false;
		}
		return true;
	}

	/**
	 * Stores theme name in Cookie
	 * <p>The cookie is HTTP-only, secure if the request is secure, valid for 30 days
	 * and its path is the context path ("/" for the root context). The theme
	 * name is not validated here, but {@link #getTheme} ignores an invalid one.
	 * @param request the current request
	 * @param response the response to add the cookie to
	 * @param themeName theme name to be stored in Cookie
	 * @since 6.5.2
	 */
	public void setTheme(HttpServletRequest request, HttpServletResponse response, String themeName) {
		addCookie(request, response, THEME_COOKIE_KEY, themeName);
	}

	static void addCookie(HttpServletRequest request, HttpServletResponse response, String name, String value) {
		Cookie cookie = new Cookie(name, value);
		cookie.setHttpOnly(true); // prevent XSS attack
		if (request.isSecure()) {
			cookie.setSecure(true);
		}
		cookie.setMaxAge(60 * 60 * 24 * 30); //store 30 days
		String cp = request.getContextPath();
		if (cp == null || "/".equals(cp))
			cp = "";
		// if path is empty, cookie path will be request path, which causes problems
		if (cp.length() == 0)
			cp = "/";
		cookie.setPath(cp);
		response.addCookie(cookie);
	}

}
