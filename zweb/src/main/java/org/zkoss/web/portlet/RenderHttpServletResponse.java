/* RenderHttpServletResponse.java

	Purpose:
		
	Description:
		
	History:
		Tue Jan 17 00:59:09     2006, Created by tomyeh

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.web.portlet;

import java.util.Collection;

import javax.portlet.RenderResponse;
import javax.servlet.http.HttpServletResponse;

import org.zkoss.web.servlet.ServletOutputStreamWrapper;

/**
 * A facade of RenderResponse that implements HttpServletResponse.
 * The buffer, output, content type and URL encoding are of the portlet
 * response. The methods that set a cookie, a header, the status, an error,
 * a redirect, the character encoding, the locale or the content length do nothing.
 *
 * @author tomyeh
 */
public class RenderHttpServletResponse implements HttpServletResponse {
	private final RenderResponse _res;

	/** Returns an instance of HttpServletResponse that represents the specified
	 * render response, or the response itself if it is an HttpServletResponse.
	 * @param res the render response to wrap
	 * @return the HTTP servlet response facade
	 * @throws IllegalArgumentException if res is null
	 */
	public static HttpServletResponse getInstance(RenderResponse res) {
		if (res instanceof HttpServletResponse)
			return (HttpServletResponse) res;
		return new RenderHttpServletResponse(res);
	}

	private RenderHttpServletResponse(RenderResponse res) {
		if (res == null)
			throw new IllegalArgumentException("null");
		_res = res;
	}

	public void flushBuffer() throws java.io.IOException {
		_res.flushBuffer();
	}

	public int getBufferSize() {
		return _res.getBufferSize();
	}

	public String getCharacterEncoding() {
		return _res.getCharacterEncoding();
	}

	public String getContentType() {
		return _res.getContentType();
	}

	public java.util.Locale getLocale() {
		return _res.getLocale();
	}

	public javax.servlet.ServletOutputStream getOutputStream() throws java.io.IOException {
		return ServletOutputStreamWrapper.getInstance(_res.getPortletOutputStream());
	}

	public java.io.PrintWriter getWriter() throws java.io.IOException {
		//Bug 1548478: content-type is required for some implementation (JBoss Portal)
		if (_res.getContentType() == null)
			_res.setContentType("text/html;charset=UTF-8");
		return _res.getWriter();
	}

	public boolean isCommitted() {
		return _res.isCommitted();
	}

	public void reset() {
		_res.reset();
	}

	public void resetBuffer() {
		_res.resetBuffer();
	}

	public void setBufferSize(int size) {
		_res.setBufferSize(size);
	}

	public void setCharacterEncoding(String charset) {
	}

	public void setContentLength(int len) {
	}

	public void setContentType(String type) {
		_res.setContentType(type);
	}

	public void setLocale(java.util.Locale loc) {
	}

	public void addCookie(javax.servlet.http.Cookie cookie) {
	}

	public void addDateHeader(String name, long date) {
	}

	public void addHeader(String name, String value) {
	}

	public void addIntHeader(String name, int value) {
	}

	public boolean containsHeader(String name) {
		return false;
	}

	/**
	 * @deprecated
	 */
	@Deprecated
	public String encodeRedirectUrl(String url) {
		return encodeRedirectURL(url);
	}

	public String encodeRedirectURL(String url) {
		return encodeURL(url); //try our best
	}

	/**
	 * @deprecated
	 */
	@Deprecated
	public String encodeUrl(String url) {
		return encodeURL(url);
	}

	public String encodeURL(String url) {
		return _res.encodeURL(url);
	}

	public void sendError(int sc) {
	}

	public void sendError(int sc, String msg) {
	}

	public void sendRedirect(String location) {
	}

	public void setDateHeader(String name, long date) {
	}

	public void setHeader(String name, String value) {
	}

	public void setIntHeader(String name, int value) {
	}

	public void setStatus(int sc) {
	}

	/**
	 * @deprecated
	 */
	@Deprecated
	public void setStatus(int sc, String sm) {
	}

	public int getStatus() {
		return 0;
	}

	public String getHeader(String s) {
		return null;
	}

	public Collection<String> getHeaders(String s) {
		return null;
	}

	public Collection<String> getHeaderNames() {
		return null;
	}

	public void setContentLengthLong(long l) {

	}

	public int hashCode() {
		return _res.hashCode();
	}

	public boolean equals(Object o) {
		if (this == o)
			return true;
		RenderResponse val = o instanceof RenderResponse ? (RenderResponse) o
				: o instanceof RenderHttpServletResponse ? ((RenderHttpServletResponse) o)._res : null;
		return val != null && val.equals(_res);
	}
}
