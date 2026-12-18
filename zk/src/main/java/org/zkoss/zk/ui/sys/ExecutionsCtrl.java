/* ExecutionsCtrl.java

	Purpose:
		
	Description:
		
	History:
		Mon Jun  6 12:20:51     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.ui.sys;

import org.zkoss.zk.ui.Execution;
import org.zkoss.zk.ui.Executions;

/**
 * Additional utilities for {@link Execution}.
 *
 * @author tomyeh
 */
public class ExecutionsCtrl extends Executions {
	/** Constructs the utilities; only subclasses can instantiate it. */
	protected ExecutionsCtrl() {
	}

	/** Sets the execution for the current thread.
	 * Called only internally.
	 *
	 * <p>Note: you have to clean up the current execution
	 * with try/finally:
	 * <pre><code>
	 * setCurrent(exec);
	 * try {
	 * ...
	 * finally {
	 *   setCurrent(null);
	 * }</code></pre>
	 *
	 * @param exec the execution to be the current one of this thread, or null
	 * to clear it
	 */
	public static final void setCurrent(Execution exec) {
		_exec.set(exec);
	}

	/** Returns the current {@link ExecutionCtrl}.
	 * @return the current execution as {@link ExecutionCtrl}, or null if none
	 */
	public static final ExecutionCtrl getCurrentCtrl() {
		return (ExecutionCtrl) getCurrent();
	}

	/** Returns the page redraw control.
	 * It first check if a request attribute called
	 * {@link Attributes#PAGE_REDRAW_CONTROL} is defined.
	 * If not, it checks if a request parameter called <code>zk.redrawCtrl</code>
	 * is defined. If none of them is defined, null is returned.
	 * @param exec the execution
	 * @return the page redraw control, or null if none is defined
	 * @since 5.0.0
	 */
	public static final String getPageRedrawControl(Execution exec) {
		String ctl = (String) exec.getAttribute(Attributes.PAGE_REDRAW_CONTROL);
		return ctl != null ? ctl : exec.getParameter("zk.redrawCtrl");
	}
}
