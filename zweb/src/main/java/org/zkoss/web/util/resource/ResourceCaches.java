/* ResourceCaches.java

	Purpose:
		
	Description:
		
	History:
		Tue Aug 30 18:31:05     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.web.util.resource;

import java.io.File;
import java.io.IOException;
import java.net.URL;

import javax.servlet.ServletContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.zkoss.lang.SystemException;
import org.zkoss.web.servlet.Servlets;
import org.zkoss.web.servlet.http.Https;

/**
 * Utilities to load (and parse) the Servlet resource.
 * Notice that {@link ResourceCache} and {@link ResourceLoader}
 * must be used rather than
 * {@link org.zkoss.util.resource.ResourceCache}
 * and {@link org.zkoss.util.resource.Loader}.
 *
 * <p>Usage:
 * <ol>
 * <li>Implements a loader by extending from {@link ResourceLoader}.</li>
 * <li>Creates a resource cache ({@link ResourceCache})
 * by use of the loader in the previous step.</li>
 * <li>Invoke {@link #get} to load the resource.</li>
 * </ol>
 *
 * @author tomyeh
 */
public class ResourceCaches {
	private static final Logger log = LoggerFactory.getLogger(ResourceCaches.class);

	/** Loads, parses and returns the resource of the specified URI,
	 * or null if not found. The parser is defined by the loader defined
	 * in {@link ResourceCache}.
	 *
	 * <p>An empty path is "/", and a path without the leading '/' is
	 * prefixed with '/', unless it contains "://" (then it is a URL).
	 * "/~ctx/..." refers to the extended context registered as ctx, or
	 * the servlet context of ctx.
	 * If loading fails with an exception that is, or is caused by, an
	 * {@link java.io.IOException}, it is logged and null is returned. Any other
	 * checked exception, and a malformed URL, is thrown as a
	 * {@link SystemException}.
	 *
	 * @param <V> the type of the resource that the cache holds
	 * @param cache the resource cache.
	 * Note: its loader must extend from {@link ResourceLoader}.
	 * @param ctx the servlet context to look for the resource
	 * @param path the URI path
	 * @param extra the extra parameter that will be passed to
	 * {@link ResourceLoader#parse(String,File,Object)} and
	 * {@link ResourceLoader#parse(String,URL,Object)}.
	 * If the file doesn't exist, a non-null extra must be a
	 * {@link ServletContextLocator}, which the loader uses to decide whether
	 * the resource exists (null if not).
	 * @return the resource, or null if not found or failed to load
	 */
	public static final <V> V get(ResourceCache<V> cache, ServletContext ctx, String path, Object extra) {
		//20050905: Tom Yeh
		//We don't need to handle the default name if user specifies only a dir
		//because it is handled by the container directly
		//And, web  developer has to specify <welcome-file> in web.xml
		URL url = null;
		if (path == null || path.length() == 0)
			path = "/";
		else if (path.charAt(0) != '/') {
			if (path.indexOf("://") > 0) {
				try {
					url = new URL(path);
				} catch (java.net.MalformedURLException ex) {
					throw new SystemException(ex);
				}
			} else
				path = '/' + path;
		}

		if (url == null) {
			if (path.startsWith("/~")) {
				final ServletContext ctx0 = ctx;
				final String path0 = path;
				final int j = path.indexOf('/', 2);
				final String ctxpath;
				if (j >= 0) {
					ctxpath = "/" + path.substring(2, j);
					path = path.substring(j);
				} else {
					ctxpath = "/" + path.substring(2);
					path = "/";
				}

				final ExtendletContext extctx = Servlets.getExtendletContext(ctx, ctxpath.substring(1));
				if (extctx != null) {
					url = extctx.getResource(path);
					if (url == null)
						return null;
					try {
						return cache.get(new ResourceInfo(path, url, extra));
					} catch (Throwable ex) {
						final IOException ioex = getIOException(ex);
						if (ioex == null)
							throw SystemException.Aide.wrap(ex);
						log.warn("Unable to load " + url, ioex);
					}
					return null;
				}

				ctx = ctx.getContext(ctxpath);
				if (ctx == null) {
					ctx = ctx0;
					path = path0;
				}
			}

			final String flnm = ctx.getRealPath(path);
			if (flnm != null) {
				try {
					return cache.get(new ResourceInfo(path, new File(flnm), extra));
					//it is loader's job to check the existence
				} catch (Throwable ex) {
					final IOException ioex = getIOException(ex);
					if (ioex == null)
						throw SystemException.Aide.wrap(ex);
					log.warn("Unable to load " + flnm, ioex);
				}
				return null;
			}
		}

		//try url because some server uses JAR format
		try {
			if (url == null) {
				path = Https.sanitizePath(path);
				if (path != null) {
					url = ctx.getResource(path);
				}
			}
			if (url != null)
				return cache.get(new ResourceInfo(path, url, extra));
		} catch (Throwable ex) {
			final IOException ioex = getIOException(ex);
			if (ioex == null)
				throw SystemException.Aide.wrap(ex);
			log.warn("Unable to load " + path, ioex);
		}
		return null;
	}

	//don't eat exceptions other than IOException
	private static IOException getIOException(Throwable ex) {
		for (; ex != null; ex = ex.getCause())
			if (ex instanceof IOException)
				return (IOException) ex;
		return null;
	}
}
