/* GenericRichlet.java

	Purpose:
		
	Description:
		
	History:
		Fri Oct  6 09:56:39     2006, Created by tomyeh

Copyright (C) 2006 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui;

import org.zkoss.zk.ui.metainfo.LanguageDefinition;

/**
 * A skeletal {@link Richlet} for implementing an application-specific richlet:
 * a subclass only has to implement {@link #service}.
 * See {@link Richlet} for an example and how to register it.
 *
 * @author tomyeh
 */
public abstract class GenericRichlet implements Richlet {
	/** Called by the richlet container when the richlet is placed into service.
	 *
	 * <p>Default: does nothing.
	 */
	public void init(RichletConfig config) {
	}

	/** Called by the richlet container when the richlet is taken out of service.
	 *
	 * <p>Default: does nothing.
	 */
	public void destroy() {
	}

	/** Returns the language definition that this richlet belongs to
	 * (never null).
	 *
	 * <p>It is called when a new page is created for this richlet to serve.
	 *
	 * <p>Default: the language definition called "xul/html".
	 */
	public LanguageDefinition getLanguageDefinition() {
		return LanguageDefinition.lookup("xul/html");
	}
}
