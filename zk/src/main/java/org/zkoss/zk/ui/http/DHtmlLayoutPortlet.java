/* DHtmlLayoutPortlet.java

	Purpose:
		
	Description:
		
	History:
		Wed Jan 11 13:59:27     2006, Created by tomyeh

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.http;

import java.io.IOException;
import java.io.Writer;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.portlet.GenericPortlet;
import javax.portlet.PortletException;
import javax.portlet.PortletPreferences;
import javax.portlet.PortletSession;
import javax.portlet.RenderRequest;
import javax.portlet.RenderResponse;
import javax.portlet.ResourceRequest;
import javax.portlet.ResourceResponse;
import javax.portlet.ResourceURL;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.zkoss.lang.Classes;
import org.zkoss.lang.Exceptions;
import org.zkoss.lang.Expectable;
import org.zkoss.lang.Library;
import org.zkoss.mesg.Messages;
import org.zkoss.web.Attributes;
import org.zkoss.web.portlet.Portlets;
import org.zkoss.web.portlet.RenderHttpServletRequest;
import org.zkoss.web.portlet.RenderHttpServletResponse;
import org.zkoss.web.portlet.ResourceHttpServletRequest;
import org.zkoss.web.portlet.ResourceHttpServletResponse;
import org.zkoss.zk.au.http.DHtmlUpdateServlet;
import org.zkoss.zk.mesg.MZk;
import org.zkoss.zk.ui.Desktop;
import org.zkoss.zk.ui.Execution;
import org.zkoss.zk.ui.OperationException;
import org.zkoss.zk.ui.Page;
import org.zkoss.zk.ui.Richlet;
import org.zkoss.zk.ui.Session;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.WebApp;
import org.zkoss.zk.ui.impl.RequestInfoImpl;
import org.zkoss.zk.ui.metainfo.PageDefinition;
import org.zkoss.zk.ui.metainfo.PageDefinitions;
import org.zkoss.zk.ui.sys.PageRenderPatch;
import org.zkoss.zk.ui.sys.RequestInfo;
import org.zkoss.zk.ui.sys.SessionCtrl;
import org.zkoss.zk.ui.sys.SessionsCtrl;
import org.zkoss.zk.ui.sys.UiFactory;
import org.zkoss.zk.ui.sys.WebAppCtrl;
import org.zkoss.zk.ui.util.DesktopRecycle;

/**
 * The portlet used to process the request for a ZUML page or a richlet.
 *
 * <h2>Notes:</h2>
 * <ul>
 * <li>The portlet looks for the path of the ZUML page from the following locations,
 * in this order:
 * <ol>
 *  <li>From the request parameter called zk_page.</li>
 *  <li>From the request attribute called zk_page.</li>
 *  <li>From the portlet preference called zk_page.</li>
 * </ol>
 * </li>
 * <li>If not found, it looks for the path of the richlet from the following
 * locations, in this order:
 * <ol>
 *  <li>From the request parameter called zk_richlet.</li>
 *  <li>From the request attribute called zk_richlet.</li>
 *  <li>From the portlet preference called zk_richlet.</li>
 * </ol>
 * </li>
 * <li>If still not found, the page specified by the init parameter called zk_page
 * of the portlet is used. If there is none either, nothing is rendered.</li>
 * <li>It is based on {@link DHtmlLayoutServlet}, so you have to declare
 * {@link DHtmlLayoutServlet} (with {@code load-on-startup}), even if you don't want
 * every ZUML page being processed by this portlet. Otherwise, a
 * {@code PortletException} is thrown when the portlet is used.</li>
 * <li>If the portal container supports JSR 286, the AJAX requests are served by
 * {@link #serveResource} rather than by
 * {@link org.zkoss.zk.au.http.DHtmlUpdateServlet}.</li>
 * </ul>
 *
 * <p>To patch the rendering result of a ZK portlet, you can implement
 * {@link PageRenderPatch} (and specified it in {@link org.zkoss.zk.ui.sys.Attributes#PORTLET_RENDER_PATCH_CLASS}).
 * @author tomyeh
 */
public class DHtmlLayoutPortlet extends GenericPortlet {
	private static final Logger log = LoggerFactory.getLogger(DHtmlLayoutPortlet.class);

	/** The parameter or attribute to specify the path of the ZUML page. */
	private static final String ATTR_PAGE = "zk_page";
	/** The parameter or attribute to specify the path of the richlet. */
	private static final String ATTR_RICHLET = "zk_richlet";
	private String _defpage;
	private boolean isJSR286 = true;

	public void init() throws PortletException {
		_defpage = getPortletConfig().getInitParameter(ATTR_PAGE);
		try {
			Class.forName("javax.portlet.ResourceURL");
		} catch (ClassNotFoundException e) {
			isJSR286 = false;
		}
	}

	protected void doView(RenderRequest request, RenderResponse response) throws PortletException, IOException {
		boolean bRichlet = false;
		String path = request.getParameter(ATTR_PAGE);
		if (path == null) {
			path = (String) request.getAttribute(ATTR_PAGE);
			if (path == null) {
				PortletPreferences prefs = request.getPreferences();
				path = prefs.getValue(ATTR_PAGE, null);
				if (path == null) {
					path = request.getParameter(ATTR_RICHLET);
					bRichlet = path != null;
					if (!bRichlet) {
						path = (String) request.getAttribute(ATTR_RICHLET);
						bRichlet = path != null;
						if (!bRichlet) {
							path = prefs.getValue(ATTR_RICHLET, null);
							bRichlet = path != null;
							if (!bRichlet)
								path = _defpage;
						}
					}
				}
			}
		}

		final Session sess = getSession(request, true);
		if (!SessionsCtrl.requestEnter(sess)) {
			handleError(sess, request, response, path, null, Messages.get(MZk.TOO_MANY_REQUESTS));
			return;
		}
		SessionsCtrl.setCurrent(sess);
		try {
			// Bug ZK-1179: process I18N in portlet environment
			HttpServletRequest httpreq = RenderHttpServletRequest.getInstance(request);
			HttpServletResponse httpres = RenderHttpServletResponse.getInstance(response);
			final Object old = I18Ns.setup(httpreq.getSession(), httpreq, httpres,
					sess.getWebApp().getConfiguration().getResponseCharset());
			try {
				if (!process(sess, request, response, path, bRichlet))
					handleError(sess, request, response, path, null, null);
			} catch (Throwable ex) {
				handleError(sess, request, response, path, ex, null);
			} finally {
				I18Ns.cleanup(httpreq, old);
			}
		} finally {
			SessionsCtrl.requestExit(sess);
			SessionsCtrl.setCurrent((Session) null);
		}
	}

	/**
	 * Process AJAX request here instead of DHtmlUpdateServlet if the Portal Container support JSR 286. 
	 * <p>If there is no ZK session, the client is told that the session timed out.
	 * The response is never compressed, and the browser is told not to cache it.
	 * @since 6.5.2
	 */
	public void serveResource(ResourceRequest request, ResourceResponse response) throws PortletException, IOException {
		final WebManager webman = getWebManager();
		final WebApp wapp = webman.getWebApp();

		final HttpServletRequest httpreq = ResourceHttpServletRequest.getInstance(request);
		final HttpServletResponse httpres = ResourceHttpServletResponse.getInstance(response);
		final Session sess = getSession(request, false);

		final DHtmlUpdateServlet updateServlet = DHtmlUpdateServlet.getUpdateServlet(wapp);
		boolean compress = false; //Some portal container (a.k.a GateIn) doesn't work with gzipped output stream.
		final String sid = httpreq.getHeader("ZK-SID");
		if (sid != null)
			response.setProperty("ZK-SID", sid);
		if (sess == null) {
			try {
				updateServlet.denoteSessionTimeout(wapp, httpreq, httpres, compress);
			} catch (ServletException e) {
				log.warn("", e);
			}
			return;
		}
		final Object old = I18Ns.setup(httpreq.getSession(), httpreq, httpres, "UTF-8");
		SessionsCtrl.setCurrent(sess);
		try {
			response.setProperty("Pragma", "no-cache");
			response.setProperty("Cache-Control", "no-cache");
			response.setProperty("Cache-Control", "no-store");
			response.setProperty("Expires", "-1");

			updateServlet.process(sess, httpreq, httpres, compress);
		} catch (ServletException e) {
			log.warn("", e);
		} finally {
			I18Ns.cleanup(httpreq, old);
			SessionsCtrl.requestExit(sess);
			SessionsCtrl.setCurrent((Session) null);
		}
	}

	private Session getSession(Object request, boolean create) throws PortletException {
		final WebApp wapp = getWebManager().getWebApp();

		PortletSession psess = null;
		if (request instanceof RenderRequest)
			psess = ((RenderRequest) request).getPortletSession();
		else if (request instanceof ResourceRequest)
			psess = ((ResourceRequest) request).getPortletSession();

		Session sess = SessionsCtrl.getSession(wapp, psess);
		if (sess == null && create)
			sess = SessionsCtrl.newSession(wapp, psess, request);

		return sess;
	}

	/** Process a portlet request: renders the page or the richlet of the given path.
	 * If the desktop recycle of the configuration provides a desktop,
	 * it is reused instead of creating a new one.
	 *
	 * @param sess the ZK session
	 * @param request the render request
	 * @param response the render response to write the page to
	 * @param path the path of the ZUML page or the class name of the richlet.
	 * If null (and it is not a richlet), nothing is rendered.
	 * @param bRichlet whether {@code path} is a richlet. Whether it is treated as
	 * a richlet is finally decided by {@link org.zkoss.zk.ui.sys.UiFactory#isRichlet}.
	 * @return false if the page or the richlet is not found. true if the request
	 * is processed, including the case that it is forwarded or redirected.
	 * @throws PortletException if failed to process the request
	 * @throws IOException if failed to write the response
	 * @since 3.0.0
	 */
	protected boolean process(Session sess, RenderRequest request, RenderResponse response, String path,
			boolean bRichlet) throws PortletException, IOException {
		final WebManager webman = getWebManager();
		final WebApp wapp = webman.getWebApp();
		final WebAppCtrl wappc = (WebAppCtrl) wapp;

		final HttpServletRequest httpreq = RenderHttpServletRequest.getInstance(request);
		final HttpServletResponse httpres = RenderHttpServletResponse.getInstance(response);
		final ServletContext svlctx = wapp.getServletContext();

		final DesktopRecycle dtrc = wapp.getConfiguration().getDesktopRecycle();
		Desktop desktop = dtrc != null ? DesktopRecycles.beforeService(dtrc, svlctx, sess, httpreq, httpres, path)
				: null;

		try {
			if (desktop != null) {
				final Page page = Utils.getMainPage(desktop);
				if (page != null) {
					final Execution exec = new ExecutionImpl(svlctx, httpreq, httpres, desktop, page);
					fixContentType(response);
					wappc.getUiEngine().recycleDesktop(exec, page, response.getWriter());
				} else
					desktop = null; //something wrong (not possible; just in case)
			}

			if (desktop == null) {
				desktop = webman.getDesktop(sess, httpreq, httpres, path, true);
				if (desktop == null) //forward or redirect
					return true;

				final RequestInfo ri = new RequestInfoImpl(wapp, sess, desktop, httpreq,
						PageDefinitions.getLocator(wapp, path));
				((SessionCtrl) sess).notifyClientRequest(true);

				final Page page;
				final PageRenderPatch patch = getRenderPatch();
				final Writer out = patch.beforeRender(ri);
				final UiFactory uf = wappc.getUiFactory();
				if (uf.isRichlet(ri, bRichlet)) {
					final Richlet richlet = uf.getRichlet(ri, path);
					if (richlet == null)
						return false;

					page = WebManager.newPage(uf, ri, richlet, httpres, path);
					final Execution exec = new ExecutionImpl(svlctx, httpreq, httpres, desktop, page);
					fixContentType(response);
					if (isJSR286) {
						ResourceURL url = response.createResourceURL();
						page.setAttribute("org.zkoss.portlet2.resourceURL", response.encodeURL(url.toString()),
								Page.PAGE_SCOPE);
						page.setAttribute("org.zkoss.portlet2.namespace", getNamespace(response), Page.PAGE_SCOPE);
					}
					wappc.getUiEngine().execNewPage(exec, richlet, page, out != null ? out : response.getWriter());
				} else if (path != null) {
					final PageDefinition pagedef = uf.getPageDefinition(ri, path);
					if (pagedef == null)
						return false;

					page = WebManager.newPage(uf, ri, pagedef, httpres, path);
					final Execution exec = new ExecutionImpl(svlctx, httpreq, httpres, desktop, page);
					fixContentType(response);
					if (isJSR286) {
						ResourceURL url = response.createResourceURL();
						page.setAttribute("org.zkoss.portlet2.resourceURL", response.encodeURL(url.toString()),
								Page.PAGE_SCOPE);
						page.setAttribute("org.zkoss.portlet2.namespace", getNamespace(response), Page.PAGE_SCOPE);
					}
					wappc.getUiEngine().execNewPage(exec, pagedef, page, out != null ? out : response.getWriter());
				} else
					return true;

				if (out != null)
					patch.patchRender(ri, page, out, response.getWriter());
			}
		} finally {
			if (dtrc != null)
				DesktopRecycles.afterService(dtrc, desktop);
		}
		return true;
	}

	/** Returns the namespace for resource request parameters
	 * <p>
	 * Default: "". It is {@code response.getNamespace()} only if the library
	 * property {@code org.zkoss.zk.portlet2.namespacedParameter.enabled} is set to a
	 * value other than {@code false}.
	 *
	 * @param response the render response
	 * @return the namespace, or an empty string if it is not enabled
	 * @since 6.5.6
	 */
	protected String getNamespace(RenderResponse response) {
		final String s = Library.getProperty("org.zkoss.zk.portlet2.namespacedParameter.enabled");
		if (s == null || "false".equals(s))
			return "";
		return response.getNamespace();
	}

	// The JVM guarantees that the RenderPatchHolder class will be loaded and initialized
	// in a thread-safe way the first time it is used. This ensures that PageRenderPatch
	// is instantiated only once and in a thread-safe manner. Refer to
	// https://en.wikipedia.org/wiki/Initialization-on-demand_holder_idiom
	private static class RenderPatchHolder {
		private static final PageRenderPatch INSTANCE = initializeRenderPatch();
		private static PageRenderPatch initializeRenderPatch() {
			final String clsnm = Library.getProperty(org.zkoss.zk.ui.sys.Attributes.PORTLET_RENDER_PATCH_CLASS);
			if (clsnm == null) {
				return new PageRenderPatch() {
					public Writer beforeRender(RequestInfo reqInfo) {
						return null;
					}

					public void patchRender(RequestInfo reqInfo, Page page, Writer result, Writer out)
							throws IOException {
						// ignore
					}
				};
			} else {
				try {
					return (PageRenderPatch) Classes.newInstanceByThread(clsnm);
				} catch (ClassCastException ex) {
					throw new UiException(clsnm + " must implement " + PageRenderPatch.class.getName());
				} catch (Throwable ex) {
					throw UiException.Aide.wrap(ex, "Unable to instantiate");
				}
			}
		}
	}

	private static PageRenderPatch getRenderPatch() {
		return RenderPatchHolder.INSTANCE;
	}

	private static void fixContentType(RenderResponse response) {
		//Bug 1548478: content-type is required for some implementation (JBoss Portal)
		if (response.getContentType() == null)
			response.setContentType("text/html;charset=UTF-8");
	}

	private final WebManager getWebManager() throws PortletException {
		final WebManager webman = (WebManager) getPortletContext().getAttribute(WebManager.ATTR_WEB_MANAGER);
		if (webman == null)
			throw new PortletException("The Layout Servlet not found. Make sure <load-on-startup> is specified for "
					+ DHtmlLayoutServlet.class.getName());
		return webman;
	}

	/** Handles exception being thrown when rendering a page.
	 * @param err the exception being throw. If null, it means the page
	 * is not found.
	 */
	private void handleError(Session sess, RenderRequest request, RenderResponse response, String path, Throwable err,
			String msg) throws PortletException, IOException {
		// ZK-3679
		Throwable cause;
		if (err instanceof OperationException && (cause = err.getCause()) instanceof Expectable)
			err = cause;

		if (err != null) {
			log.error("at [{}]", path, err);
			//Bug 1714094: we have to handle err, because Web container
			//didn't allow developer to intercept errors caused by inclusion
			final String errpg = sess.getWebApp().getConfiguration().getErrorPage(sess.getDeviceType(), err);
			if (errpg != null) {
				try {
					request.setAttribute("javax.servlet.error.message", Exceptions.getMessage(err));
					request.setAttribute("javax.servlet.error.exception_list", List.of(err));
					request.setAttribute("javax.servlet.error.exception", err);
					request.setAttribute("javax.servlet.error.exception_type", err.getClass());
					request.setAttribute("javax.servlet.error.status_code", Integer.valueOf(500));
					if (process(sess, request, response, errpg, false))
						return;
					log.warn("The error page not found: " + errpg);
				} catch (IOException ex) { //eat it (connection off)
				} catch (Throwable ex) {
					log.warn("Failed to load the error page: " + errpg, ex);
				}
			}

			if (msg == null)
				msg = Messages.get(MZk.PAGE_FAILED, new Object[] { path, Exceptions.getMessage(err),
						Exceptions.formatStackTrace(null, err, null, 6) });
		} else {
			if (msg == null)
				msg = path != null ? Messages.get(MZk.PAGE_NOT_FOUND, new Object[] { path })
						: Messages.get(MZk.PORTLET_PAGE_REQUIRED);
		}

		final Map<String, String> attrs = new HashMap<String, String>();
		attrs.put(Attributes.ALERT_TYPE, "error");
		attrs.put(Attributes.ALERT, msg);
		Portlets.include(getPortletContext(), request, response, "~./html/alert.dsp", attrs, Portlets.OVERWRITE_URI);
		//Portlets doesn't support PASS_THRU_ATTR yet (because
		//protlet request will mangle attribute name)
	}
}
