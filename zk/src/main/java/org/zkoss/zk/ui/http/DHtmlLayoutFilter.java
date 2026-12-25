/* DHtmlLayoutFilter.java

	Purpose:

	Description:

	History:
		Wed Nov 30 00:49:59     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.http;

import java.io.IOException;
import java.io.OutputStream;
import java.io.StringWriter;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import de.thetaphi.forbiddenapis.SuppressForbidden;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.zkoss.lang.Strings;
import org.zkoss.web.servlet.Servlets;
import org.zkoss.web.servlet.http.HttpBufferedResponse;
import org.zkoss.web.servlet.http.Https;
import org.zkoss.zk.ui.Desktop;
import org.zkoss.zk.ui.Execution;
import org.zkoss.zk.ui.Page;
import org.zkoss.zk.ui.Session;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.WebApp;
import org.zkoss.zk.ui.impl.RequestInfoImpl;
import org.zkoss.zk.ui.metainfo.PageDefinition;
import org.zkoss.zk.ui.sys.RequestInfo;
import org.zkoss.zk.ui.sys.SessionCtrl;
import org.zkoss.zk.ui.sys.UiFactory;
import org.zkoss.zk.ui.sys.WebAppCtrl;

/**
 * A servlet filter that post-processes the response of another servlet,
 * JSP or other technology as a ZK page.
 * The response of the filtered resource is buffered, parsed as the content of a
 * ZUL page (the language is chosen by the {@code extension} parameter), and
 * the page is rendered into the real response. It is useful if the content
 * embeds ZK components and attributes, such as {@code zk:onClick="..."}.
 *
 * <p>How to use:
 * <ul>
 * <li>Decorate the content of the servlet with the ZK components and
 * attributes.</li>
 * <li>Map the filter to the servlet in web.xml.</li>
 * </ul>
 *
 * <p>The filter accepts the following init parameters:
 * <dl>
 * <dt>extension</dt>
 * <dd>The extension (language) used to parse the content. Default: {@code html}.</dd>
 * <dt>charset</dt>
 * <dd>The character set set to the response, and used to encode the output if the
 * response has none. Default: {@code UTF-8}. If it is specified as an empty
 * string, the response's character set is left to the container and the output
 * falls back to {@code UTF-8}, if the response has none.</dd>
 * <dt>compress</dt>
 * <dd>Whether to compress the output with gzip, if the client accepts it, the
 * output is larger than 200 bytes and the request is not an include. Default:
 * {@code true}; any value other than {@code true} turns it off.</dd>
 * </dl>
 *
 * <p>If the filtered resource sends a redirect, the content is not processed.
 * A {@code DOCTYPE} declaration of HTML is removed from the content before it is
 * parsed.
 *
 * @author tomyeh
 */
public class DHtmlLayoutFilter implements Filter {
	private static final Logger log = LoggerFactory.getLogger(DHtmlLayoutFilter.class);

	private ServletContext _ctx;
	private String _ext = "html";
	private String _charset = "UTF-8";
	private boolean _compress = true;

	/**
	 * Processes the content: parses it as a ZUL page, renders the page into
	 * the response, and sets the content length of the response.
	 * Nothing is written if the desktop cannot be created because of
	 * a forward or redirect.
	 * The output is compressed if the filter is configured to do so.
	 *
	 * @param request the request being filtered
	 * @param response the response to write the rendered page to
	 * @param content the buffered content of the filtered resource, parsed
	 * with the language of the {@code extension} init parameter
	 * @throws ServletException if the processing fails
	 * @throws IOException if failed to write the response
	 * @throws org.zkoss.zk.ui.UiException if the page cannot be parsed or rendered
	 * @since 3.0.0
	 */
	protected void process(HttpServletRequest request, HttpServletResponse response, String content)
			throws ServletException, IOException {
		if (log.isDebugEnabled())
			log.debug("Content to filter:\n{}", content);

		final WebManager webman = WebManager.getWebManager(_ctx);
		final WebApp wapp = webman.getWebApp();
		final WebAppCtrl wappc = (WebAppCtrl) wapp;
		final Session sess = WebManager.getSession(_ctx, request);
		final Object old = I18Ns.setup(sess, request, response, _charset);
		try {
			final String path = Https.getThisServletPath(request);
			final Desktop desktop = webman.getDesktop(sess, request, response, path, true);
			if (desktop == null) //forward or redirect
				return;

			final RequestInfo ri = new RequestInfoImpl(wapp, sess, desktop, request, null);
			((SessionCtrl) sess).notifyClientRequest(true);
			final UiFactory uf = wappc.getUiFactory();
			final PageDefinition pagedef = uf.getPageDefinitionDirectly(ri, content, _ext);

			final Page page = WebManager.newPage(uf, ri, pagedef, response, path);
			final Execution exec = new ExecutionImpl(_ctx, request, response, desktop, page);
			final StringWriter out = new StringWriter(4096 * 2);
			wappc.getUiEngine().execNewPage(exec, pagedef, page, out);

			//bug 1738368: Jetty refuses wrong content length
			//so we have to calculate it again here
			//(Note: we have to set content length since the servlet
			//being filtering might set content-length, which is,
			//of course, wrong
			String cs = response.getCharacterEncoding();
			if (cs == null || cs.length() == 0)
				cs = _charset != null ? _charset : "UTF-8";

			final String result = out.toString();
			try {
				final OutputStream os = response.getOutputStream();
				//Call it first to ensure getWrite() is not called yet

				byte[] data = result.getBytes(cs);
				if (_compress && !Servlets.isIncluded(request) && data.length > 200) {
					byte[] bs = Https.gzip(request, response, null, data);
					if (bs != null)
						data = bs;
				}

				response.setContentLength(data.length);
				os.write(data);
			} catch (IllegalStateException ex) { //getWriter was called
				response.getWriter().write(result);
			}
		} catch (UiException ex) {
			log.error("Failed to process:\n" + content);
			throw ex;
		} finally {
			I18Ns.cleanup(request, old);
		}
	}

	/** Filters the content to make it legal XML if possible.
	 * Currently, it only removes &lt;!DOCTYPE ...//DTD HTML...&gt;,
	 * since it makes it invalid XML. Refer to Bug 1702216.
	 *
	 * <p>Note: we cannot remove all DOCTYPE. Refer to Bug 1720620.
	 */
	private static String xmlfilter(StringBuffer sb) {
		for (int j = 0, len = sb.length(); j < len; ++j) {
			char cc = sb.charAt(j);
			if (cc == '<') {
				if (++j < len && sb.charAt(j) == '!') {
					j = Strings.skipWhitespaces(sb, j + 1);
					if (j + 7 < len && "DOCTYPE".equalsIgnoreCase(sb.substring(j, j + 7))) {
						for (int k = j += 7; k < len; ++k) {
							if (sb.charAt(k) == '>') {
								if (shallFilter(sb.substring(j, k)))
									return sb.substring(k + 1);
								break;
							}
						}
					}
				}
				break;
			}
		}
		return sb.toString();
	}

	@SuppressForbidden
	private static boolean shallFilter(String pubId) {
		pubId = pubId.toUpperCase();
		int j = pubId.indexOf("//DTD");
		if (j >= 0) {
			j = Strings.skipWhitespaces(pubId, j + 5);
			return j + 4 < pubId.length() && "HTML".equals(pubId.substring(j, j + 4));
		}
		return false; //unknown => don't filter out (safer)
	}

	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		final StringWriter sw = new StringWriter(4096 * 2);
		final HttpServletResponse hres = (HttpServletResponse) response;
		final HttpBufferedResponse hbufres = (HttpBufferedResponse) HttpBufferedResponse.getInstance(hres, sw);
		chain.doFilter(request, hbufres);

		//Bug 1673839: servlet might redirect
		if (!hbufres.isSendRedirect())
			process((HttpServletRequest) request, hres, xmlfilter(sw.getBuffer()));
	}

	public void destroy() {
	}

	public final void init(FilterConfig config) throws ServletException {
		_ctx = config.getServletContext();

		String param = config.getInitParameter("extension");
		if (param != null && param.length() > 0)
			_ext = param;

		param = config.getInitParameter("charset");
		if (param != null)
			_charset = param.length() > 0 ? param : null;

		param = config.getInitParameter("compress");
		if (param != null)
			_compress = "true".equals(param);
	}
}
