/* RichletConfig.java

	Purpose:
		
	Description:
		
	History:
		Thu Oct  5 13:13:16     2006, Created by tomyeh

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui;

/**
 * The configuration that the richlet container passes to a {@link Richlet}
 * when it calls {@link Richlet#init}.
 *
 * <p>It gives the richlet its Web application and the initialization
 * parameters declared with the {@code <init-param>} elements of its
 * {@code <richlet>} element in {@code zk.xml}.
 *
 * @author tomyeh
 */
public interface RichletConfig {
	/** Returns the Web application that the richlet belongs to.
	 * @return the Web application
	 */
	public WebApp getWebApp();

	/** Returns the value of the named initialization parameter,
	 * or null if the parameter does not exist.
	 * @param name the name of the parameter
	 * @return the value of the parameter, or null if it does not exist
	 */
	public String getInitParameter(String name);

	/** Returns the names of the richlet's initialization parameters
	 * (never null).
	 * @return the parameter names
	 * @since 6.0.0
	 */
	public Iterable<String> getInitParameterNames();
}
