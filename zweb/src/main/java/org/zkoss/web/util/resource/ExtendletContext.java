/* ExtendletContext.java

	Purpose:
		
	Description:
		
	History:
		Mon Aug 29 18:27:04     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.web.util.resource;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.Map;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.zkoss.util.resource.Locator;

/**
 * This interface defines an extended context that
 * {@link org.zkoss.web.servlet.Servlets#getRequestDispatcher} will try to
 * resolve.
 * When {@link org.zkoss.web.servlet.Servlets#getRequestDispatcher} is
 * called, it detects whether ~xxx/ is specified.
 * If specified, it looks up any extended context
 * is registered as xxx. If found, the extend context is used.
 * If not found, it looks up any servlet context called xxx.
 *
 * <p>To registers an extended context, use 
 * {@link org.zkoss.web.servlet.Servlets#addExtendletContext}.
 *
 * @author tomyeh
 */
public interface ExtendletContext {
	/** Returns the encoded URL.
	 * The returned URL is also encoded with HttpServletResponse.encodeURL.
	 *
	 * <p>It resolves "*" contained in URI, if any, to the proper Locale,
	 * and the browser code.
	 * Refer to {@link org.zkoss.web.servlet.Servlets#locate(javax.servlet.ServletContext, ServletRequest, String, org.zkoss.util.resource.Locator)}
	 * for details. 
	 *
	 * @param request the request
	 * @param response the response, which is used to encode the URL if it is
	 * an {@link HttpServletResponse}
	 * @param uri it must be empty or starts with "/". It might contain
	 * "*" for current browser code and Locale.
	 * @return the complete URL (excluding the machine name).
	 * It includes the context path and the servlet to interpret
	 * this extended resource.
	 * @throws ServletException if failed to encode the URL
	 * @throws IOException if failed to encode the URL
	 */
	public String encodeURL(ServletRequest request, ServletResponse response, String uri)
			throws ServletException, IOException;

	/** Returns  the encoded URL for send redirect.
	 * The URL is also encoded with HttpServletResposne.encodeRedirectURL.
	 * @param request the request
	 * @param response the response used to encode the URL
	 * @param uri the URI of the resource; it starts with "/"
	 * @param params the parameters to append to the query string;
	 * null to ignore
	 * @param mode one of {@link org.zkoss.web.servlet.Servlets#OVERWRITE_URI},
	 * {@link org.zkoss.web.servlet.Servlets#IGNORE_PARAM}
	 * and {@link org.zkoss.web.servlet.Servlets#APPEND_PARAM}. It defines
	 * how to handle if both uri and params contains the same parameter.
	 * @return the encoded URL
	 */
	public String encodeRedirectURL(HttpServletRequest request, HttpServletResponse response, String uri, Map params,
			int mode);

	/** Returns the request dispatcher that acts as a wrapper for
	 * the resource located at the given path. The existence of the resource
	 * is not checked.
	 * @param uri the path of the resource, which starts with "/"
	 * @return the request dispatcher; null if the servlet container returns null
	 */
	public RequestDispatcher getRequestDispatcher(String uri);

	/** Includes the specified page.
	 *
	 * <p>Note: if you want to include the content into a different
	 * writer, you have to use {@link org.zkoss.web.servlet.http.HttpBufferedResponse}
	 * to 'wrap' the writer in the response.
	 *
	 * @param request the request
	 * @param response the response
	 * @param uri the URI to include. To include a resource of this context, it
	 * must start with "~" and the name of the context (e.g., "~./zul/a.dsp")
	 * @param params the parameters passed to the included page, or null to
	 * keep those of the including page
	 * @throws ServletException if failed to include the page
	 * @throws IOException if failed to include the page
	 * @since 3.5.2 
	 */
	public void include(HttpServletRequest request, HttpServletResponse response, String uri, Map params)
			throws ServletException, IOException;

	/** Returns the URL of the specified URI, or null if not found.
	 *
	 * <p>The implementation used by {@link ClassWebResource} doesn't handle
	 * the JavaScript debugging, the same as {@link #getLocator}.
	 * @param uri the URI of the resource
	 * @return the URL of the resource, or null if not found
	 */
	public URL getResource(String uri);

	/** Returns the resource of the specified URI as input stream,
	 * or null if not found.
	 *
	 * <p>The implementation used by {@link ClassWebResource} doesn't handle
	 * the JavaScript debugging, the same as {@link #getLocator}.
	 * @param uri the URI of the resource
	 * @return the stream of the resource, or null if not found
	 */
	public InputStream getResourceAsStream(String uri);

	/** Returns the servlet context.
	 * @return the servlet context
	 */
	public ServletContext getServletContext();

	/** Returns the locator of this context used to locate resources.
	 * @return the locator
	 */
	public Locator getLocator();

	/** Tests whether to compress the specified extension, e.g, "js" and
	 * "css".
	 *
	 * <p>It returns false if the request is included by other Servlets.
	 * The implementation used by {@link ClassWebResource} also returns false
	 * unless the extension is registered for compression, see
	 * {@link ClassWebResource#setCompress}.
	 * @param request the request
	 * @param ext the extension, e.g, "js" and "css"
	 * @return whether to compress the resource of the extension
	 */
	public boolean shallCompress(ServletRequest request, String ext);
}
