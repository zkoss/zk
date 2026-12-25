/* Include.java

	Purpose:
		
	Description:
		
	History:
		Tue Sep 20 10:09:14     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.web.servlet.dsp.action;

import java.io.IOException;

import org.zkoss.web.mesg.MWeb;
import org.zkoss.web.servlet.dsp.DspException;

/**
 * Includes another URL.
 * It throws a DspException if it has nested content or if the page is not specified.
 *
 * @author tomyeh
 */
public class Include extends AbstractAction {
	private String _page;

	/** Returns the page (URI).
	 * <p>Default: null.
	 * @return the URI to include
	 */
	public String getPage() {
		return _page;
	}

	/** Sets the page (URI).
	 * @param page the URI to include, which is required. It is handled as
	 * {@link ActionContext#include} does
	 * @see #getPage
	 */
	public void setPage(String page) {
		_page = page;
	}

	public void render(ActionContext ac, boolean nested) throws DspException, IOException {
		if (!isEffective())
			return;
		if (nested)
			throw new DspException(MWeb.DSP_NESTED_ACTION_NOT_ALLOWED,
					new Object[] { this, Integer.valueOf(ac.getLineNumber()) });
		if (_page == null)
			throw new DspException(MWeb.DSP_ATTRIBUTE_REQUIRED,
					new Object[] { this, "page", Integer.valueOf(ac.getLineNumber()) });
		ac.include(_page, null);
	}

	public String toString() {
		return "include";
	}
}
