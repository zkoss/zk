/* Bridge.java

	Purpose:
		
	Description:
		
	History:
		Thu Sep 16 10:49:20 TST 2010, Created by tomyeh

Copyright (C) 2010 Potix Corporation. All Rights Reserved.

*/
package org.zkoss.zkplus.embed;

import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.zkoss.json.JSONArray;
import org.zkoss.web.servlet.Charsets;
import org.zkoss.zk.ui.Desktop;
import org.zkoss.zk.ui.Execution;
import org.zkoss.zk.ui.UiException;
import org.zkoss.zk.ui.http.ExecutionImpl;
import org.zkoss.zk.ui.http.WebManager;
import org.zkoss.zk.ui.sys.WebAppCtrl;

/**
 * Starts a ZK execution in a foreign Ajax channel, such as a servlet that
 * receives a request sent by jQuery instead of ZK's own Ajax request.
 *
 * <p>While the execution is active, the caller can access and update any
 * component of the desktop. {@link #getResult} then returns the JavaScript
 * code that applies those updates; the caller sends it back to the browser,
 * which evaluates it. {@link #close} must always be called to end the
 * execution.
 *
 * <p>For example, a servlet that appends an item to a listbox of the desktop
 * whose ID the browser sends as the {@code desktop} parameter:
 * <pre>{@code
 * Desktop desktop = Bridge.getDesktop(getServletContext(), request, request.getParameter("desktop"));
 * Bridge bridge = Bridge.start(getServletContext(), request, response, desktop);
 * try {
 *     Listbox listbox = (Listbox) desktop.getPages().iterator().next().getRoots().iterator().next();
 *     listbox.appendChild(new Listitem("Ajax"));
 *     response.getWriter().write(bridge.getResult());
 * } finally {
 *     bridge.close();
 * }
 * }</pre>
 *
 * @see <a href="https://docs.zkoss.org/zk_dev_ref/integration/start_execution_in_foreign_ajax_channel">Start Execution in Foreign Ajax Channel</a>
 * @author tomyeh
 * @since 5.0.5
 */
public class Bridge {
	private Execution _exec;
	private Object _updctx;
	private Object _locale;

	/** Starts an execution for the given desktop.
	 * When this method returns, the execution is activated and the caller is
	 * free to access any component belonging to the desktop.
	 * <p>After processing, the caller must invoke {@link #close} to stop
	 * the execution, typically in a {@code finally} clause.
	 * @param svlctx the servlet context.
	 * @param request the request of the foreign Ajax channel.
	 * @param response the response of the foreign Ajax channel.
	 * @param desktop the desktop to access.
	 * You can retrieve it with {@link #getDesktop}.
	 * @return the bridge holding the activated execution.
	 */
	public static Bridge start(ServletContext svlctx, HttpServletRequest request, HttpServletResponse response,
			Desktop desktop) {
		try {
			return new Bridge(svlctx, request, response, desktop, Charsets.setup(request, response, "utf-8"));
		} catch (Exception ex) { //not possible
			throw UiException.Aide.wrap(ex);
		}
	}

	/** Returns the desktop of the given desktop ID in the session of the
	 * given request.
	 * @param svlctx the servlet context.
	 * @param request the request whose session holds the desktop.
	 * @param dtid the desktop's ID.
	 * @return the desktop; never null.
	 * @throws org.zkoss.zk.ui.ComponentNotFoundException if the session
	 * holds no desktop of the given ID.
	 */
	public static Desktop getDesktop(ServletContext svlctx, HttpServletRequest request, String dtid) {
		return ((WebAppCtrl) WebManager.getWebApp(svlctx)).getDesktopCache(WebManager.getSession(svlctx, request))
				.getDesktop(dtid);
	}

	/** Creates the bridge and activates an execution for the given desktop.
	 * Don't invoke it directly; use {@link #start} instead.
	 * @param svlctx the servlet context.
	 * @param request the request of the foreign Ajax channel.
	 * @param response the response of the foreign Ajax channel.
	 * @param desktop the desktop to access.
	 * @param locale the previous locale setting returned by
	 * {@link org.zkoss.web.servlet.Charsets#setup}; {@link #close} restores it.
	 * @throws Exception if the execution fails to start.
	 */
	protected Bridge(ServletContext svlctx, HttpServletRequest request, HttpServletResponse response, Desktop desktop,
			Object locale) throws Exception {
		_exec = new ExecutionImpl(svlctx, request, response, desktop, null);
		_updctx = ((WebAppCtrl) desktop.getWebApp()).getUiEngine().startUpdate(_exec);
		_locale = locale;
	}

	/** Returns the execution activated by this bridge.
	 * @return the execution, or null after {@link #close} is called.
	 */
	public Execution getExecution() {
		return _exec;
	}

	/** Returns the JavaScript code that applies the updates made during the
	 * execution to the browser.
	 * The caller sends it back to the client, which evaluates it
	 * ({@code eval(jscode);}).
	 * <p>After calling this method, the caller must not modify the state of
	 * any component any more.
	 * @return the JavaScript code, a call of {@code zAu.doCmds}.
	 */
	public String getResult() {
		final Desktop desktop = _exec.getDesktop();
		try {
			JSONArray result = ((WebAppCtrl) desktop.getWebApp()).getUiEngine().finishUpdate(_updctx);
			return new StringBuffer(512).append("zAu.doCmds('").append(desktop.getId()).append("',")
					.append(result.toString()).append(");").toString();
		} catch (Exception ex) { //not possible
			throw UiException.Aide.wrap(ex);
		}
	}

	/** Closes the execution so that other requests targeting
	 * the same desktop can be processed.
	 * It must be called; otherwise, the desktop might not be accessible
	 * any more.
	 */
	public void close() {
		final HttpServletRequest request = (HttpServletRequest) _exec.getNativeRequest();
		try {
			((WebAppCtrl) _exec.getDesktop().getWebApp()).getUiEngine().closeUpdate(_updctx);
			_updctx = null;
			_exec = null;
		} catch (Exception ex) { //not possible
			throw UiException.Aide.wrap(ex);
		} finally {
			Charsets.cleanup(request, _locale);
			_locale = null;
		}
	}
}
