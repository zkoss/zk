/* ValidationContext.java

	Purpose:
		
	Description:
		
	History:
		2011/9/29 Created by Dennis Chen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
 */
package org.zkoss.bind;

import java.util.Map;

/**
 * The context that a {@link Validator} receives: the property to validate, the other
 * properties validated with it, the validator arguments, and the validity status.
 * @author dennis
 * @since 6.0.0
 */
public interface ValidationContext {

	/**
	 * Returns whether the validation is valid so far. This status is shared by all
	 * validators of the same command: it becomes {@code false} once any of them calls
	 * {@link #setInvalid()}.
	 * <p>Default: {@code true}.
	 * @return {@code false} if any {@link Validator} called {@link #setInvalid()}
	 * @see #isLocalValid()
	 */
	boolean isValid();

	/**
	 * Returns whether the current validator has found the value valid; unlike
	 * {@link #isValid()}, this status concerns only one validator.
	 * <p>Default: {@code true}.
	 * @return {@code false} if the current {@link Validator} called {@link #setInvalid()}
	 * @since 6.5.3
	 */
	boolean isLocalValid();

	/**
	 * Marks the validation as invalid, which sets both {@link #isValid()} and
	 * {@link #isLocalValid()} to {@code false}.
	 */
	void setInvalid();

	/**
	 * Returns the name of the command that triggered the validation.
	 * @return the command name, or {@code null} for a prompt save binding
	 */
	String getCommand();

	/**
	 * Returns the properties validated together with the main property, by property name. Use
	 * it to read the values of other properties in a validation that depends on several
	 * properties, or in a form validation.
	 * <p>A property under a collection is named with {@code "$each"}, which represents
	 * {@code each}.
	 * @return the properties, by property name
	 */
	Map<String, Property[]> getProperties();

	/**
	 * Returns the properties of the given name validated together with the main property. Use it
	 * to read the values of other properties in a validation that depends on several
	 * properties, or in a form validation.
	 * <p>A property under a collection is named with {@code "$each"}, which represents
	 * {@code each}.
	 * @param name the property name
	 * @return the properties of the name, or {@code null} if none is validated under that name
	 */
	Property[] getProperties(String name);

	/**
	 * Returns the properties of the given base object validated together with the main property,
	 * by property name. It is useful in a form validator to get all properties of the form,
	 * for example:
	 * <pre>{@code
	 * Map<String, Property> beanProps = ctx.getProperties(ctx.getProperty().getBase());
	 * Map<String, Property> formProps = ctx.getProperties(ctx.getProperty().getValue());
	 * }</pre>
	 * <p>A property under a collection is named with {@code "$each"}, which represents
	 * {@code each}.
	 * @param base the base object of the properties
	 * @return the properties of the base object, by property name
	 * @since 6.0.1
	 */
	Map<String, Property> getProperties(Object base);

	/**
	 * Returns the validator argument of the given name, as in
	 * {@code @validator('beanValidator', key='fn')}. A shortcut of
	 * {@code getBindContext().getValidatorArg(key)}.
	 * @param key the argument name
	 * @return the argument value, or {@code null} if none
	 * @since 6.0.1
	 */
	public Object getValidatorArg(String key);

	/**
	 * Returns the main property to validate; its value is the value to be saved.
	 * <p>A property under a collection is named with {@code "$each"}, which represents
	 * {@code each}.
	 * @return the main property
	 */
	Property getProperty();

	/**
	 * Returns the bind context of the validation.
	 * @return the bind context
	 */
	BindContext getBindContext();

}
