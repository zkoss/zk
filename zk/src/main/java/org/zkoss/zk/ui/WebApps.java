/* WebApps.java

	Purpose:
		
	Description:
		
	History:
		Fri Jul 18 15:24:06     2008, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui;

import org.zkoss.lang.Classes;

/**
 * Utilities to access the current {@link WebApp} and to check which ZK
 * edition (CE, PE or EE) is installed.
 *
 * @author tomyeh
 * @since 3.0.7
 */
public class WebApps {
	/** The Web application of this installation. It assumes the ZK libraries
	 * are not shared, i.e., they are installed under {@code WEB-INF/lib}.
	 * @since 5.0.9
	 */
	protected static WebApp _wapp;

	/** Returns the current Web application, or null if not available.
	 *
	 * <p>It returns the Web application of the current session, if any;
	 * otherwise, the Web application of this installation.
	 * The latter is reliable only if the ZK libraries are
	 * NOT shared by multiple Web applications (in other words,
	 * they are installed under {@code WEB-INF/lib}).
	 * If you share the ZK libraries among multiple applications, the returned
	 * instance could be any of them, so retrieve the Web application
	 * depending on your context:
	 * <ol>
	 * <li>In an event listener:<br>
	 * {@code Sessions.getCurrent(false).getWebApp()}<br>
	 * It does not work in a working thread, since
	 * {@link Sessions#getCurrent(boolean)} returns null there.</li>
	 * <li>In a working thread (without the current execution):<br>
	 * {@code WebManager.getWebManager(servletContext).getWebApp()}<br>
	 * It requires the servlet context; see
	 * {@link org.zkoss.zk.ui.http.WebManager#getWebManager}.</li></ol>
	 * @return the current Web application, or null if not available
	 * @since 5.0.9
	 */
	public static WebApp getCurrent() {
		final Session sess = Sessions.getCurrent(false);
		return sess != null ? sess.getWebApp() : _wapp;
	}

	/** Returns whether the specified feature is supported.
	 *
	 * @param feature which feature to check (case-insensitive).
	 * Supported features:
	 * <dl>
	 * <dt>{@code professional} or {@code pe}</dt>
	 * <dd>Whether it is ZK PE, i.e.,
	 * whether zkex.jar (and others) are installed.</dd>
	 * <dt>{@code enterprise} or {@code ee}</dt>
	 * <dd>Whether it is ZK EE, i.e.,
	 * whether zkmax.jar (and others) are installed.
	 * Note: ZK EE implies "pe".
	 * In other words, if getFeature("ee") is true,
	 * getFeature("pe") must be true.</dd>
	 * </dl>
	 * Any other feature returns false.
	 * @return true if the feature is supported
	 * @since 3.0.7
	 */
	public static boolean getFeature(String feature) {
		final String f = feature.toLowerCase(java.util.Locale.ENGLISH);
		return "pe".equals(f) || "professional".equals(f) ? _pe
				: "ee".equals(f) || "enterprise".equals(f) ? _ee : false;
	}

	/** Returns the edition: "EE", "PE" or "CE".
	 * Notice that prior to 5.0.1, the return value is one of
	 * Enterprise, Professional and Standard.
	 * @return {@code "EE"}, {@code "PE"} or {@code "CE"}
	 * @since 3.6.2
	 */
	public static String getEdition() {
		return _ee ? "EE" : _pe ? "PE" : "CE";
	}

	private static final boolean _pe = Classes.existsByThread("org.zkoss.zkex.Version"),
			_ee = Classes.existsByThread("org.zkoss.zkmax.Version");
}
