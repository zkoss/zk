/* Interpreter.java

	Purpose:
		
	Description:
		
	History:
		Mon Sep  5 11:12:47     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.web.servlet.dsp;

import java.io.IOException;
import java.io.Writer;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.zkoss.util.media.ContentTypes;
import org.zkoss.util.resource.Locator;
import org.zkoss.web.servlet.dsp.impl.Parser;
import org.zkoss.xel.XelContext;
import org.zkoss.xel.XelException;

/**
 * The interpreter of the DSP file.
 *
 * <p>Note: we recognize only {@code <%, <\%, %>, %\>}, ${ and $\{.
 * Unlike JSP, we don't recognize \${ or \$\{.
 *
 * @author tomyeh
 */
public class Interpreter {
	/** Returns the content type by specifying a path, or null
	 * if no content type is available or path is null.
	 *
	 * <p>It determines the content type by looking the extension.
	 * Note: it considers the extension of "a.css.dsp" as "css".
	 * @param path the path or URI, which may contain a session ID after ";"
	 * @return the content type of the extension, or null if none is available or path is
	 * null
	 */
	public static final String getContentType(String path) {
		if (path == null)
			return null;

		int j = path.lastIndexOf('.');
		if (j < 0 || path.indexOf('/', j + 1) >= 0)
			return null;

		int k = path.indexOf(';', j + 1); //it might contain session-id
		String ext = (k >= 0 ? path.substring(j + 1, k) : path.substring(j + 1)).toLowerCase(java.util.Locale.ENGLISH);
		if ("dsp".equals(ext)) {
			if (j == 0)
				return null;
			k = path.lastIndexOf('.', j - 1);
			if (k < 0)
				return null;
			ext = path.substring(k + 1, j);
			if (ext.indexOf('/') >= 0)
				return null;
		}
		return ContentTypes.getContentType(ext);
	}

	/** Constructor.
	 */
	public Interpreter() {
	}

	/** Parses a content to a meta format called {@link Interpretation}.
	 *
	 * @param content the content of DSP to parse
	 * @param xelc the XEL context for evaluating expressions.
	 * It can be null, in which case no additional functions
	 * and variable resolvers are initialized at the beginning.
	 * @param ctype the content type. Optional. It is used only if
	 * no page action at all. If it is not specified and not page
	 * action, "text/html" is assumed.
	 * @param loc the locator used to locate resources, such as taglib
	 * @return the parsed result
	 * @throws IOException if it fails to read a resource, such as a taglib
	 * @since 3.0.0
	 */
	public final Interpretation parse(String content, String ctype, XelContext xelc, Locator loc)
			throws DspException, IOException, XelException {
		return new Parser().parse(content, ctype, xelc, loc);
	}

	/** Interprets the specified content and generates the result to
	 * the output specified in {@link DspContext}.
	 *
	 * @param dc the interpreter context; never null.
	 * @param content the content of DSP to interpret
	 * @param ctype the content type. Optional. It is used only if
	 * no page action at all. If it is not specified and not page
	 * action, "text/html" is assumed.
	 * @param xelc the XEL context, which is passed to {@link #parse}. It can be null.
	 * @throws IOException if it fails to read a resource or to write the output
	 * @since 3.0.0
	 */
	public final void interpret(DspContext dc, String content, String ctype, XelContext xelc)
			throws DspException, IOException, XelException {
		parse(content, ctype, xelc, dc.getLocator()).interpret(dc);
	}

	/** Interprets the specified content based on the HTTP request.
	 * It actually wraps the HTTP request into {@link DspContext}
	 * and then invoke {@link #interpret(DspContext, String, String, XelContext)}.
	 *
	 * @param ctx the servlet context
	 * @param request the request
	 * @param response the response; the result is written to response.getWriter()
	 * @param content the content of DSP to interpret
	 * @param locator used to locate resources, such as taglib.
	 * If null is specified, the locator for the specified servlet context is
	 * used. (In other words, we use {@link org.zkoss.web.util.resource.ServletContextLocator}
	 * if locator is null).
	 * @param ctype the content type. Optional. It is used only if
	 * no page action at all. If it is not specified and not page
	 * action, "text/html" is assumed.
	 * @throws IOException if it fails to read a resource or to write the output
	 */
	public final void interpret(ServletContext ctx, HttpServletRequest request, HttpServletResponse response,
			String content, String ctype, Locator locator) throws DspException, IOException, XelException {
		interpret(new ServletDspContext(ctx, request, response, locator), content, ctype, null);
	}

	/** Interprets the specified content based on the HTTP request.
	 * It actually wraps the HTTP request into {@link DspContext}
	 * and then invoke {@link #interpret(DspContext, String, String, XelContext)}.
	 *
	 * @param ctx the servlet context
	 * @param request the request
	 * @param response the response
	 * @param out the output to generate the result.
	 * If null, it is the same as {@link #interpret(ServletContext,HttpServletRequest,HttpServletResponse,String,String,Locator)}
	 * In other words, response.getWriter() is used.
	 * @param content the content of DSP to interpret
	 * @param ctype the content type. Optional. It is used only if
	 * no page action at all. If it is not specified and not page
	 * action, "text/html" is assumed.
	 * @param locator used to locate resources, such as taglib.
	 * If null is specified, the locator for the specified servlet context is
	 * used. (In other words, we use {@link org.zkoss.web.util.resource.ServletContextLocator}
	 * if locator is null).
	 * @throws IOException if it fails to read a resource or to write the output
	 * @since 2.4.1
	 */
	public final void interpret(ServletContext ctx, HttpServletRequest request, HttpServletResponse response,
			Writer out, String content, String ctype, Locator locator) throws DspException, IOException, XelException {
		interpret(new ServletDspContext(ctx, request, response, out, locator), content, ctype, null);
	}
}
