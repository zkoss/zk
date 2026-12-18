/* WidgetListener.java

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
import org.zkoss.zk.xel.ExValue;

/**
 * Represents a client-side event listener for the peer widget.
 * Notice that, unlike {@link WidgetOverride}, {@link #getScript} has only
 * the function's body (without <code>function (event)</code>).
 *
 * @author tomyeh
 * @since 5.0.0
 * @see EventHandler
 * @see WidgetOverride
 */
public class WidgetListener extends ConditionValue {
	private static final long serialVersionUID = 20081213L;

	/** The event name. */
	protected final String _name;
	/** The script snippet (never null); it might contain EL. */
	protected final ExValue _script;

	/** Constructs a client-side event listener.
	 *
	 * @param evalr the evaluator reference used to evaluate the script and
	 * the condition. It cannot be null if cond is not null.
	 * @param name the event name, such as onClick
	 * @param script the script snippet. EL is allowed.
	 * @param cond the effectiveness condition, or null if always effective
	 * @exception IllegalArgumentException if name or script is null, or
	 * evalr is null but cond is not
	 */
	public WidgetListener(EvaluatorRef evalr, String name, String script, ConditionImpl cond) {
		super(evalr, cond);

		if (name == null || script == null)
			throw new IllegalArgumentException();
		_name = name;
		_script = new ExValue(script, String.class);
	}

	/** Returns the event name, such as, onClick.
	 *
	 * @return the event name
	 */
	public String getName() {
		return _name;
	}

	/** Returns the script associated with this event handler.
	 *
	 * @param comp the component used to evaluate the EL expressions
	 * @return the evaluated script
	 * @since 5.0.2
	 */
	public String getScript(Component comp) {
		return _script != null ? (String) _script.getValue(_evalr, comp) : null;
	}

	/** Returns the script passed to the constructor.
	 * In other words, it might contains EL.
	 *
	 * @return the raw script
	 * @since 5.0.2
	 */
	public String getRawScript() {
		return _script != null ? _script.getRawValue() : null;
	}

	/** Assigns the script to the specified component as a client-side event
	 * listener ({@link Component#setWidgetListener}).
	 * It does nothing if the condition is not effective.
	 *
	 * @param comp the component to assign to
	 */
	public void assign(Component comp) {
		if (isEffective(comp))
			comp.setWidgetListener(_name, getScript(comp));
	}
}
