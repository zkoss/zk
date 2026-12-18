/* Filter.java

	Purpose:
		
	Description:
		
	History:
		Mon Sep 22 18:18:53     2008, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.web.util.resource;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * A filter is an object that performs filtering task on a request to
 * {@link Extendlet}.
 *
 * @author tomyeh
 * @since 3.5.1
 */
public interface Filter {
	/** Initializes the filter.
	 * It is called when the filter is added by {@link ClassWebResource#addFilter}.
	 * @param config the configuration that provides the extendlet context
	 */
	public void init(FilterConfig config);

	/** Filters the request. To go on with the next filter, or the resource (and
	 * its {@link Extendlet}, if any) at the end of the chain, call
	 * {@link FilterChain#doFilter} of <code>chain</code>.
	 * If it is not called, neither of them is processed.
	 *
	 * @param request the request (never null).
	 * @param response the response (never null).
	 * @param pi the path of the resource, which is relative to
	 * {@link ClassWebResource#PATH_PREFIX} (without the version prefix of the URL).
	 * @param chain the chain to invoke the next filter, or to process the
	 * resource at the end of the chain
	 * @throws ServletException if failed to process the request
	 * @throws IOException if failed to read the resource or write the response
	 */
	public void doFilter(HttpServletRequest request, HttpServletResponse response, String pi, FilterChain chain)
			throws ServletException, IOException;
}
