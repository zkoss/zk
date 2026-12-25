/* Set.java

	Purpose:
		
	Description:
		
	History:
		Tue Sep  6 15:11:19     2005, Created by tomyeh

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
 * The set action used to set an attribute. The attribute is removed if
 * the value is null. It throws a DspException if it has nested content or
 * if the variable name is not specified.
 *
 * @author tomyeh
 */
public class Set extends AbstractAction {
	private int _scope = ActionContext.PAGE_SCOPE;
	private String _var;
	private Object _val;

	/** Returns the scope.
	 * <p>Default: {@link ActionContext#PAGE_SCOPE}.
	 * @return the scope constant of {@link ActionContext}
	 */
	public int getScope() {
		return _scope;
	}

	/** Sets the scope.
	 * @param scope one of "page", "request", "session" and "application".
	 * Any other value, including null, is treated as "page".
	 * @see #getScope
	 */
	public void setScope(String scope) {
		_scope = toScope(scope);
	}

	/** Returns the attribute name.
	 * <p>Default: null.
	 * @return the name of the attribute to set
	 */
	public String getVar() {
		return _var;
	}

	/** Sets the attribute name.
	 * @param var the name of the attribute to set, which is required
	 * @see #getVar
	 */
	public void setVar(String var) {
		_var = var;
	}

	/** Returns the attribute value.
	 * <p>Default: null.
	 * @return the value to set
	 */
	public Object getValue() {
		return _val;
	}

	/** Sets the attribute value.
	 * @param val the value to set; the attribute is removed if it is null
	 * @see #getValue
	 */
	public void setValue(Object val) {
		_val = val;
	}

	public void render(ActionContext ac, boolean nested) throws DspException, IOException {
		if (!isEffective())
			return;
		if (nested)
			throw new DspException(MWeb.DSP_NESTED_ACTION_NOT_ALLOWED,
					new Object[] { this, Integer.valueOf(ac.getLineNumber()) });
		if (_var == null)
			throw new DspException(MWeb.DSP_ATTRIBUTE_REQUIRED,
					new Object[] { this, "var", Integer.valueOf(ac.getLineNumber()) });
		ac.setAttribute(_var, _val, _scope);
	}

	public String toString() {
		return "set";
	}
}
