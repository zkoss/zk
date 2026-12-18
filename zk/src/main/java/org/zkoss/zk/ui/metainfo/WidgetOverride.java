/* WidgetOverride.java

	Purpose:
		
	Description:
		
	History:
		Sat Dec 13 09:59:52     2008, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

This program is distributed under LGPL Version 2.1 in the hope that
it will be useful, but WITHOUT ANY WARRANTY.
*/
package org.zkoss.zk.ui.metainfo;

import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.util.ConditionImpl;
import org.zkoss.zk.xel.EvaluatorRef;

/**
 * Represents a method of the peer widget.
 * Unlike {@link WidgetListener}, {@link #getScript} must be a complete
 * function declaration:
 * <code>function (arg..) {...}</code>
 *
 * @author tomyeh
 * @since 5.0.0
 * @see WidgetListener
 */
public class WidgetOverride extends WidgetListener {
	/** Constructs a method or property override of the peer widget.
	 *
	 * @param evalr the evaluator reference used to evaluate the script and
	 * the condition. It cannot be null if cond is not null.
	 * @param name the method or property name, such as setValue.
	 * @param script the function declaration (e.g.,
	 * <code>function (value) {...}</code>), or a value. EL is allowed.
	 * @param cond the effectiveness condition, or null if always effective
	 * @exception IllegalArgumentException if name or script is null
	 * or (cond is not null but evalr is null)
	 */
	public WidgetOverride(EvaluatorRef evalr, String name, String script, ConditionImpl cond) {
		super(evalr, name, script, cond);
	}

	/** Assigns the script to the specified component as a widget method or
	 * property override ({@link Component#setWidgetOverride}).
	 * It does nothing if the condition is not effective.
	 *
	 * @param comp the component to assign to
	 */
	public void assign(Component comp) {
		if (isEffective(comp))
			comp.setWidgetOverride(_name, getScript(comp));
	}
}
