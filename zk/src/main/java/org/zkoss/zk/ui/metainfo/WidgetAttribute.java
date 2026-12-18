/* WidgetAttribute.java

	Purpose:
		
	Description:
		
	History:
		Thu Jun 10 11:36:07 TST 2010, Created by tomyeh

Copyright (C) 2010 Potix Corporation. All Rights Reserved.

*/
package org.zkoss.zk.ui.metainfo;

import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.util.ConditionImpl;
import org.zkoss.zk.xel.EvaluatorRef;
import org.zkoss.zk.xel.ExValue;

/**
 * Represents a DOM attribute of the peer widget.
 *
 * @author tomyeh
 * @since 5.0.3
 * @see WidgetListener
 */
public class WidgetAttribute extends ConditionValue {
	private static final long serialVersionUID = 20081213L;

	/** The name of the DOM attribute. */
	protected final String _name;
	/** The value of the DOM attribute (never null); it might contain EL. */
	protected final ExValue _value;

	/** Constructs a DOM attribute of the peer widget.
	 *
	 * @param evalr the evaluator reference used to evaluate the value and
	 * the condition. It cannot be null if cond is not null.
	 * @param name the name of the DOM attribute, such as <code>onload</code>
	 * @param value the value. EL is allowed and it will be coerced to String
	 * @param cond the effectiveness condition, or null if always effective
	 * @exception IllegalArgumentException if name or value is null, or
	 * evalr is null but cond is not
	 */
	public WidgetAttribute(EvaluatorRef evalr, String name, String value, ConditionImpl cond) {
		super(evalr, cond);

		if (name == null || value == null)
			throw new IllegalArgumentException();
		_name = name;
		_value = new ExValue(value, String.class);
	}

	/** Returns the name of the DOM attribute, such as <code>onload</code>.
	 *
	 * @return the attribute name
	 */
	public String getName() {
		return _name;
	}

	/** Returns the value of the DOM attribute, i.e., the value passed to the
	 * constructor after evaluation.
	 *
	 * @param comp the component used to evaluate the EL expressions
	 * @return the evaluated value
	 */
	public String getValue(Component comp) {
		return _value != null ? (String) _value.getValue(_evalr, comp) : null;
	}

	/** Returns the value passed to the constructor.
	 * In other words, it might contains EL.
	 *
	 * @return the raw value
	 */
	public String getRawValue() {
		return _value != null ? _value.getRawValue() : null;
	}

	/** Assigns the value to the specified component as a DOM attribute
	 * ({@link Component#setClientAttribute}).
	 * It does nothing if the condition is not effective.
	 *
	 * @param comp the component to assign to
	 */
	public void assign(Component comp) {
		if (isEffective(comp))
			comp.setClientAttribute(_name, getValue(comp));
	}
}
