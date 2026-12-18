/* ZkFns.java

	Purpose:
		
	Description:
		
	History:
		Tue Jun  7 11:09:48     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.fn;

import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.WebApps;

/**
 * Utilities for using XEL in ZUL.
 *
 * <p>For JSP pages, use {@link JspFns} instead.<br/>
 * For DSP pages, use {@link DspFns} instead.
 *
 * @author tomyeh
 */
public class ZkFns {
	/** Constructs the utility class. It is protected to allow subclassing only.
	 */
	protected ZkFns() {
	}

	/** Converts the specified URI to absolute if necessary.
	 * Refer to {@link org.zkoss.zk.ui.Execution#toAbsoluteURI}.
	 * It requires a current execution.
	 *
	 * @param uri the URI to convert
	 * @param skipInclude whether not to convert to an absolute URI if
	 * the current page is included by another page.
	 * When use the include directive, skipInclude shall be true.
	 * @return the converted URI
	 */
	public static String toAbsoluteURI(String uri, boolean skipInclude) {
		return Executions.getCurrent().toAbsoluteURI(uri, skipInclude);
	}

	/** Converts the specified URI to absolute if not included by another page.
	 * It is a shortcut of {@link #toAbsoluteURI(String, boolean)} with skipInclude
	 * is true.
	 *
	 * @param uri the URI to convert
	 * @return the converted URI
	 */
	public static String toAbsoluteURI(String uri) {
		return toAbsoluteURI(uri, true);
		//we preserve this method for backward compatibility (since some developers
		//might have old version core.dsp.tld
	}

	/** Returns the build identifier, such as 2007121316.
	 *
	 * <p>Each time ZK is built, a different build identifier is assigned.
	 *
	 * @return the build identifier of the current Web application's ZK
	 * @since 6.0.3
	 */
	public static String getBuild() {
		return WebApps.getCurrent().getBuild();
	}

	/** Returns the ZK version, such as "1.1.0" and "2.0.0".
	 *
	 * @return the ZK version of the current Web application
	 * @since 6.0.3
	 */
	public static String getVersion() {
		return WebApps.getCurrent().getVersion();
	}

	/** Returns the edition: EE if ZK EE ({@code zkmax}) is in the classpath,
	 * otherwise PE if ZK PE ({@code zkex}) is, or CE.
	 *
	 * @return {@code "EE"}, {@code "PE"} or {@code "CE"}
	 * @since 6.0.3
	 */
	public static String getEdition() {
		return WebApps.getEdition();
	}
}
