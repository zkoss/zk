/* Otherwise.java

	Purpose:
		
	Description:
		
	History:
		Tue Sep  6 15:33:38     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.web.servlet.dsp.action;

import java.io.IOException;

import org.zkoss.web.servlet.dsp.DspException;

/**
 * Represents the last alternative within a {@link Choose} action.
 * If it is effective, its content is rendered only if no {@link When} of
 * the parent matched, and a {@link DspException} is thrown if the parent is
 * not a {@link Choose}.
 *
 * @author tomyeh
 */
public class Otherwise extends AbstractAction {
	public void render(ActionContext ac, boolean nested) throws DspException, IOException {
		if (!nested && !isEffective())
			return;

		final Action parent = ac.getParent();
		if (!(parent instanceof Choose))
			throw new DspException("The parent of otherwise must be choose");
		final Choose choose = (Choose) parent;
		if (!choose.isMatched())
			ac.renderFragment(null);
	}

	public String toString() {
		return "otherwise";
	}
}
