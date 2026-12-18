/* SaveBinding.java

	Purpose:
		
	Description:
		
	History:
		Aug 26, 2011 3:45:02 PM, Created by henrichen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/

package org.zkoss.bind.sys;

import java.util.Map;

import org.zkoss.bind.BindContext;
import org.zkoss.bind.Property;
import org.zkoss.bind.ValidationContext;
import org.zkoss.bind.Validator;

/**
 * Binding for saving.
 * @author henrichen
 * @since 6.0.0
 */
public interface SaveBinding extends Binding {
	/**
	 * Save data from the source attribute into the target property.
	 * @param ctx the binding runtime context
	 */
	public void save(BindContext ctx);

	/**
	 * do the validation by validator.
	 * Callers should check {@link #hasValidator()} first; the default
	 * implementations throw a {@link NullPointerException} if there is no validator.
	 * @param vctx the validation context
	 */
	public void validate(ValidationContext vctx);

	/**
	 * Returns {@link Property} to be validated.
	 * It is provided whether or not this binding has a validator.
	 * @param ctx the binding runtime context
	 * @return the {@link Property} to be validated
	 */
	public Property getValidate(BindContext ctx);

	/**
	 * Returns whether to do validation. which means, if true, than getValidator should not return null
	 * @return whether this binding has a validator, i.e. whether to do validation.
	 */
	public boolean hasValidator();

	/**
	 * return {@link Validator} to do validation
	 * The validator expression is evaluated on each call; if it yields a string,
	 * the validator registered under that name in the binder is returned; the
	 * binder throws if no validator is registered under that name.
	 * @return the validator if existed; null if this binding has no validator
	 * @throws ClassCastException if the validator expression yields neither a
	 * {@link Validator} nor a string
	 */
	public Validator getValidator();

	/**
	 * Returns an argument {@code <tags, object>} pairs map for validator.
	 * @return an argument {@code <tags, object>} pairs map for validator; null if
	 * no argument is specified.
	 */
	public Map<String, Object> getValidatorArgs();
}
