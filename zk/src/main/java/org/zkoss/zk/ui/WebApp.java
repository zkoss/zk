/* WebApp.java

	Purpose:
		
	Description:
		
	History:
		Fri Dec  9 16:23:08     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui;

import java.io.InputStream;
import java.net.URL;
import java.util.Map;
import java.util.Set;

import javax.servlet.ServletContext;

import org.zkoss.util.resource.Locator;
import org.zkoss.zk.ui.ext.Scope;
import org.zkoss.zk.ui.util.Configuration;

/**
 * Represents a Web application that uses ZK.
 * A Web application is usually deployed as a WAR file, and it holds the
 * application-wide attributes ({@link #getAttributes}) and configuration
 * ({@link #getConfiguration}).
 *
 * <p>In HTTP, a Web application represents a servlet context that supports ZK.
 * In other words, a Web application is created if
 * {@link org.zkoss.zk.ui.http.DHtmlLayoutServlet} is declared in {@code web.xml}.
 *
 * <p>To get the current Web application, use {@link Desktop#getWebApp}
 * or {@link WebApps#getCurrent}.
 *
 * @author tomyeh
 */
public interface WebApp extends Scope, Locator {
	/** Returns the application name, never null.
	 * Developers can set it to any name that describes their application.
	 * <p>Default: "ZK"
	 * @return the application name
	 * @see #setAppName
	 */
	public String getAppName();

	/** Sets the application name.
	 * @param name the name. If null, an empty string is assumed.
	 * @see #getAppName
	 */
	public void setAppName(String name);

	/** Returns the ZK version, such as "11.0.0".
	 * @return the ZK version
	 * @see #getSubversion
	 * @see org.zkoss.util.Utils#parseVersion
	 * @see org.zkoss.util.Utils#compareVersion
	 */
	public String getVersion();

	/** Returns the build identifier, such as "2007121316".
	 *
	 * <p>Each time ZK is built, a different build identifier is assigned.
	 * @return the build identifier
	 * @since 3.0.1
	 */
	public String getBuild();

	/** Returns a portion of the version as an integer, by its index.
	 * For example, getSubversion(0) returns the major version
	 * (2 in "2.4.0"), getSubversion(1) returns the
	 * minor version (4 in "2.4.0"), and both getSubversion(2) and getSubversion(3)
	 * return 0.
	 *
	 * @param portion which portion of the version, starting from 0.
	 * To retrieve the major version, specify 0.
	 * @return the specified portion of the version
	 * @since 3.0.0
	 * @see #getVersion
	 */
	public int getSubversion(int portion);

	/** Returns the value of the specified custom attribute of this
	 * Web application, or null if not found.
	 */
	public Object getAttribute(String name);

	/** Sets the value of the specified custom attribute of this Web application.
	 * @return the previous value if any (since ZK 5)
	 */
	public Object setAttribute(String name, Object value);

	/** Removes the specified custom attribute of this Web application.
	 * @return the previous value if any (since ZK 5)
	 */
	public Object removeAttribute(String name);

	/** Returns a map of the custom attributes of this Web application.
	 */
	public Map<String, Object> getAttributes();

	/** Returns the Web application that corresponds to a specified URL on the server,
	 * or null if either none exists or the container restricts this access.
	 * @param uripath the context path of the other Web application, starting with "/"
	 * @return the Web application at the path, or null if none
	 */
	public WebApp getWebApp(String uripath);

	/** Returns a URL to the resource that is mapped to a specified path,
	 * or null if not found.
	 *
	 * <p>Notice that, since 3.6.3, this method can retrieve a resource
	 * starting with "~./" (i.e., from the class path). If the path contains
	 * the wildcard ('*'), use {@link Execution#locate} to convert it to a proper
	 * path first.
	 */
	public URL getResource(String path);

	/** Returns the resource located at the named path as
	 * an InputStream object, or null if not found.
	 *
	 * <p>Notice that, since 3.6.3, this method can retrieve a resource
	 * starting with "~./" (i.e., from the class path). If the path contains
	 * the wildcard ('*'), use {@link Execution#locate} to convert it to a proper
	 * path first.
	 */
	public InputStream getResourceAsStream(String path);

	/** Returns the real path for a given virtual path, or null if it cannot
	 * be translated (such as when the application is deployed as an
	 * unexpanded WAR file).
	 * For example, the path "/index.html" returns the absolute file path
	 * on the server's file system that would be served by a request for
	 * "http://host/contextPath/index.html", where contextPath is
	 * the context path of this {@link WebApp}.
	 *
	 * <p>Notice that ZK doesn't rely on this method to retrieve resources.
	 * If you want to map URIs to different resources,
	 * override {@link org.zkoss.zk.ui.sys.UiFactory#getPageDefinition}
	 * instead.
	 * @param path the virtual path, such as "/index.html"
	 * @return the real path, or null if it cannot be translated
	 */
	public String getRealPath(String path);

	/** Returns the MIME type of the specified file, or null if the MIME type
	 * is not known. The MIME type is determined by the configuration of
	 * the Web container.
	 * <p>Common MIME types are "text/html" and "image/gif".
	 * @param file the file name
	 * @return the MIME type, or null if not known
	 */
	public String getMimeType(String file);

	/** Returns a directory-like listing of all the paths to resources
	 * within the web application whose longest sub-path matches the
	 * supplied path argument. Paths indicating subdirectory paths
	 * end with a '/'. The returned paths are all relative to
	 * the root of the web application and have a leading '/'.
	 * For example, for a Web application containing
	 * <pre>{@code
	 * /welcome.html
	 * /catalog/index.html
	 * /catalog/products.html
	 * /catalog/offers/books.html
	 * /catalog/offers/music.html
	 * /customer/login.jsp
	 * /WEB-INF/web.xml
	 * /WEB-INF/classes/com.acme.OrderServlet.class
	 * }</pre>
	 * {@code getResourcePaths("/")} returns
	 * {@code {"/welcome.html", "/catalog/", "/customer/", "/WEB-INF/"}}, and
	 * {@code getResourcePaths("/catalog/")} returns
	 * {@code {"/catalog/index.html", "/catalog/products.html", "/catalog/offers/"}}.
	 * @param path the partial path, such as "/" or "/catalog/"
	 * @return the set of the matching paths, or null if none
	 */
	public Set<String> getResourcePaths(String path);

	/** Returns the value of the named context-wide initialization parameter,
	 * or null if the parameter does not exist.
	 * @param name the name of the initialization parameter
	 * @return the value of the parameter, or null if it does not exist
	 */
	public String getInitParameter(String name);

	/** Returns the names of the context's initialization parameters
	 * (never null).
	 * @return the names of the initialization parameters
	 * @since 6.0.0
	 */
	public Iterable<String> getInitParameterNames();

	/** Returns the URI for asynchronous update, encoded with
	 * {@link Execution#encodeURL}. It is the same as {@code getUpdateURI(true)}.
	 * <p>{@link Desktop#getUpdateURI} is encoded the same way.
	 * @return the URI for asynchronous update
	 * @see Desktop#getUpdateURI
	 * @exception NullPointerException if the current execution is not available
	 * @since 3.6.2
	 */
	public String getUpdateURI();

	/** Returns the URI for asynchronous update, encoded or not.
	 *
	 * @param encode whether to encode with {@link Execution#encodeURL}.
	 * It is the same as {@link #getUpdateURI()} if <code>encode</code> is true.
	 * @return the URI for asynchronous update
	 * @since 5.0.0
	 * @exception NullPointerException if the current execution is not available
	 * and encode is true.
	 */
	public String getUpdateURI(boolean encode);

	/** Returns the configuration of this Web application, which holds the
	 * settings of {@code zk.xml} (never null).
	 * @return the configuration
	 */
	public Configuration getConfiguration();

	/** Returns the servlet context of this application.
	 * @return the servlet context
	 * @since 6.0.0
	 */
	public ServletContext getServletContext();

	/** Writes the specified message to a servlet log file, usually an event log.
	 * The name and type of the servlet log file is specific to the servlet container.
	 * @param msg the message to write
	 * @since 6.0.0
	 */
	public void log(String msg);

	/** Writes an explanatory message and a stack trace for a given Throwable
	 * exception to the servlet log file. The name and type of the servlet
	 * log file is specific to the servlet container, usually an event log.
	 * @param msg the explanatory message
	 * @param ex the exception whose stack trace is written
	 * @since 6.0.0
	 */
	public void log(String msg, Throwable ex);

	/**
	 * Returns the URI for ZK resources, encoded with {@link Execution#encodeURL}.
	 * It is the same as {@code getResourceURI(true)}.
	 * <p>{@link Desktop#getResourceURI} is encoded the same way.
	 * @return the URI for ZK resources. The default implementation returns the update
	 * URI, {@link #getUpdateURI()}; the servlet-based implementation returns the
	 * resource URI
	 * @see Desktop#getResourceURI
	 * @exception NullPointerException if the current execution is not available
	 * @since 9.5.0
	 */
	public default String getResourceURI() {
		return getUpdateURI();
	}

	/**
	 * Returns the URI for ZK resources, encoded or not.
	 * @param encode whether to encode with {@link Execution#encodeURL}.
	 * It is the same as {@link #getResourceURI()} if <code>encode</code> is true.
	 * @return the URI for ZK resources. The default implementation returns the update
	 * URI, {@link #getUpdateURI(boolean)}; the servlet-based implementation returns the
	 * resource URI
	 * @since 9.5.0
	 * @exception NullPointerException if the current execution is not available
	 * and encode is true.
	 */
	public default String getResourceURI(boolean encode) {
		return getUpdateURI(encode);
	}
}
