/* PropertyBinding.java

	Purpose:
		
	Description:
		
	History:
		Jul 26, 2011 3:48:41 PM, Created by henrichen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.sys;

import java.util.Map;

import org.zkoss.bind.Converter;
import org.zkoss.xel.ExpressionX;

/**
 * A binding tells how to deal with Load or Save a field of a source object
 * (usually an UI component) and a property of a target object(usually a backing bean).
 * @author henrichen
 * @since 6.0.0
 */
public interface PropertyBinding extends Binding {
	/**
	 * Returns the associated converter with this binding.
	 * The converter expression is evaluated on each call; if it yields a string,
	 * the converter registered under that name in the binder is returned; the
	 * binder throws if no converter is registered under that name.
	 * @return the associated converter with this binding; null if none is specified.
	 * @throws ClassCastException if the converter expression yields neither a
	 * {@link Converter} nor a string
	 */
	public Converter getConverter();

	/**
	 * Returns the field name of the source object.
	 * @return the field name of the source object.
	 */
	public String getFieldName();

	/**
	 * Returns the associated command name of this binding; null if not specified.
	 * @return the associated command name of this binding; null if not specified.
	 */
	public String getCommandName();

	/**
	 * Returns the property expression script of this binding.
	 * @return the property expression script of this binding. 
	 */
	public String getPropertyString();

	/**
	 * Returns the condition type of this binding
	 * @return the condition type of this binding
	 */
	public ConditionType getConditionType();

	/**
	 * Returns an argument {@code <tags, object>} pairs map for converter.
	 * @return an argument {@code <tags, object>} pairs map for converter; null if
	 * no argument is specified.
	 */
	public Map<String, Object> getConverterArgs();

	/**
	 * @return the property expression of binding
	 * @since 8.0.0
	 */
	public ExpressionX getProperty();
}
