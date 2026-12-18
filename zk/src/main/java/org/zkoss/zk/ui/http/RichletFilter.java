/** RichletFilter.java.

	Purpose:

	Description:

	History:
		2:22:20 PM Aug 5, 2013, Created by jumperchen

Copyright (C) 2013 Potix Corporation. All Rights Reserved.
 */
package org.zkoss.zk.ui.http;

import java.io.IOException;
import java.io.OutputStream;
import java.io.StringWriter;
import java.io.Writer;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.zkoss.web.servlet.Servlets;
import org.zkoss.web.servlet.http.Https;
import org.zkoss.zk.ui.Desktop;
import org.zkoss.zk.ui.Execution;
import org.zkoss.zk.ui.Page;
import org.zkoss.zk.ui.Richlet;
import org.zkoss.zk.ui.Session;
import org.zkoss.zk.ui.WebApp;
import org.zkoss.zk.ui.impl.RequestInfoImpl;
import org.zkoss.zk.ui.metainfo.PageDefinitions;
import org.zkoss.zk.ui.sys.RequestInfo;
import org.zkoss.zk.ui.sys.SessionCtrl;
import org.zkoss.zk.ui.sys.SessionsCtrl;
import org.zkoss.zk.ui.sys.UiFactory;
import org.zkoss.zk.ui.sys.WebAppCtrl;
import org.zkoss.zk.ui.util.Configuration;
import org.zkoss.zk.ui.util.DesktopRecycle;

/**
 * A filter that serves a {@link Richlet} mapped to the request path, so a richlet
 * can be mapped to a URL pattern of the Web container. If the request path is
 * not mapped to any richlet, the request is passed to the next filter in the chain.
 * <p>To enable this filter, you can specify the following statement into web.xml and zk.xml.
 * For example,
 * <pre><code>
&lt;filter&gt;
	&lt;filter-name&gt;RichletFilter&lt;/filter-name&gt;
	&lt;filter-class&gt;org.zkoss.zk.ui.http.RichletFilter&lt;/filter-class&gt;
&lt;/filter&gt;

&lt;filter-mapping&gt;
	&lt;filter-name&gt;RichletFilter&lt;/filter-name&gt;
	&lt;url-pattern&gt;/zk/*&lt;/url-pattern&gt;
&lt;/filter-mapping&gt;
 * </code></pre>
 *
 * In the zk.xml
 *
 * <pre><code>
&lt;richlet&gt;
	&lt;richlet-name&gt;Foo&lt;/richlet-name&gt;
	&lt;richlet-class&gt;foo.FooRichlet&lt;/richlet-class&gt;
	&lt;init-param&gt;
		&lt;param-name&gt;any&lt;/param-name&gt;
		&lt;param-value&gt;any&lt;/param-value&gt;
	&lt;/init-param&gt;
&lt;/richlet&gt;
&lt;richlet-mapping&gt;
	&lt;richlet-name&gt;Foo&lt;/richlet-name&gt;
	&lt;url-pattern&gt;/zk/foo/*&lt;/url-pattern&gt;
&lt;/richlet-mapping&gt;
 * </code></pre>
 *
 * <strong>Note:</strong> The url-pattern of richlet-mapping should start with
 * <code>/zk</code> in this example which is the filter-mapping mapping to.
 *
 * <p>Init parameters:
 *
 * <dl>
 * <dt>compress</dt>
 * <dd>It specifies whether to compress the output if the browser supports the compression (Accept-Encoding)
 * and this Filter is not included by other Filters.
 * Default: true (also if it is empty); any value other than {@code true}
 * turns it off.</dd>
 * </dl>
 * @author jumperchen
 * @since 7.0.0
 */
public class RichletFilter implements Filter {
	private static final Logger log = LoggerFactory.getLogger(RichletFilter.class);
	/** The configuration of this filter, set by {@link #init} and cleared by
	 * {@link #destroy}.
	 */
	protected FilterConfig _config;
	/** The Web manager of the Web application, or null if it was not created yet when
	 * {@link #init} was called.
	 */
	protected WebManager _webman;
	/** Whether to compress the output. Default: true. */
	protected boolean _compress = true;
	/** The name of the request attribute, set (with this name as its value) after
	 * a richlet has served the request.
	 */
	protected static final String RICHLET_FLAG = RichletFilter.class.getName() + ".RICHLET";

	public void init(FilterConfig config) throws ServletException {
		_config = config;
		String param = config.getInitParameter("compress");
		_compress = param == null || param.length() == 0 || "true".equals(param);
		final ServletContext ctx = _config.getServletContext();
		_webman = WebManager.getWebManagerIfAny(ctx);
	}

	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		if (request instanceof HttpServletRequest) {
			HttpServletRequest reg = (HttpServletRequest) request;
			HttpServletResponse resp = (HttpServletResponse) response;
			final Session sess = WebManager.getSession(_config.getServletContext(), (HttpServletRequest) request);
			String path = Https.getThisPathInfo(request);
			if (path == null) {
				path = Https.getThisServletPath(request);
			}

			try {
				final Object old = I18Ns.setup(sess, request, response,
						sess.getWebApp().getConfiguration().getResponseCharset());
				try {
					if (process(sess, reg, resp, path, true))
						return;
				} finally {
					I18Ns.cleanup(request, old);
				}
			} finally {
				SessionsCtrl.requestExit(sess);
			}
		}

		chain.doFilter(request, response);
	}

	/**
	 * Renders the richlet of the given path.
	 * If the desktop recycle of the configuration provides a desktop,
	 * it is reused instead of creating a new one.
	 * A path that is not a richlet is not handled.
	 *
	 * @param sess the ZK session
	 * @param request the request
	 * @param response the response to write the page to
	 * @param originPath the path of the richlet. It is sanitized before it is used,
	 * and the request is regarded as not handled if the result is null.
	 * @param bRichlet whether {@code originPath} is a richlet. Whether it is treated as
	 * a richlet is finally decided by {@link org.zkoss.zk.ui.sys.UiFactory#isRichlet}.
	 * @return false if the request is not handled, i.e., the path is not that
	 * of a richlet or no richlet is found. true if it is processed, including
	 * the case that it is forwarded or redirected.
	 * @throws ServletException if failed to process the request
	 * @throws IOException if failed to write the response
	 */
	protected boolean process(Session sess, HttpServletRequest request, HttpServletResponse response, String originPath,
			boolean bRichlet) throws ServletException, IOException {

		// Fix Server-Side Request Forgery (SSRF)
		String path = Https.sanitizePath(originPath);

		if (path == null) {
			log.warn("The path is sanitized to be null [" + originPath + "]");
			return false;
		}

		final WebApp wapp = sess.getWebApp();
		final WebAppCtrl wappc = (WebAppCtrl) wapp;
		final Configuration config = wapp.getConfiguration();

		final boolean bInclude = Servlets.isIncluded(request);
		final boolean compress = _compress && !bInclude;
		final Writer out = compress ? (Writer) new StringWriter() : response.getWriter();
		final DesktopRecycle dtrc = bInclude ? null : config.getDesktopRecycle();
		final ServletContext ctx = _config.getServletContext();
		Desktop desktop = dtrc != null ? DesktopRecycles.beforeService(dtrc, ctx, sess, request, response, path) : null;

		try {
			if (desktop != null) {
				final Page page = Utils.getMainPage(desktop);
				if (page != null) {
					final Execution exec = new ExecutionImpl(ctx, request, response, desktop, page);
					WebManager.setDesktop(request, desktop);
					wappc.getUiEngine().recycleDesktop(exec, page, out);
				} else
					desktop = null; // something wrong (not possible; just in
									// case)
			}
			if (desktop == null) {
				desktop = _webman.getDesktop(sess, request, response, path, true);
				if (desktop == null) // forward or redirect
					return true;

				final RequestInfo ri = new RequestInfoImpl(wapp, sess, desktop, request,
						PageDefinitions.getLocator(wapp, path));
				((SessionCtrl) sess).notifyClientRequest(true);

				final UiFactory uf = wappc.getUiFactory();
				if (uf.isRichlet(ri, bRichlet)) {
					final Richlet richlet = uf.getRichlet(ri, path);
					if (richlet == null)
						return false;

					final Page page = WebManager.newPage(uf, ri, richlet, response, path);
					final Execution exec = new ExecutionImpl(ctx, request, response, desktop, page);
					wappc.getUiEngine().execNewPage(exec, richlet, page, out);
					request.setAttribute(RICHLET_FLAG, RICHLET_FLAG);
					// no need to set device type here, since UiEngine will do
					// it later
				} else {
					return false;
				}
			}

			if (compress) {
				final String result = ((StringWriter) out).toString();

				try {
					final OutputStream os = response.getOutputStream();
					// Call it first to ensure getWrite() is not called yet

					byte[] data = result.getBytes(config.getResponseCharset());
					if (data.length > 200) {
						byte[] bs = Https.gzip(request, response, null, data);
						if (bs != null)
							data = bs;
					}

					response.setContentLength(data.length);
					os.write(data);
					response.flushBuffer();
				} catch (IllegalStateException ex) { // getWriter is called
					response.getWriter().write(result);
				}
			}
		} finally {
			if (dtrc != null)
				DesktopRecycles.afterService(dtrc, desktop);
		}
		return true;
	}

	public void destroy() {
		_config = null;
		_webman = null;
	}

}
