/* Validator.java

	Purpose:
		
	Description:
		
	History:
		2011/9/29 Created by Dennis Chen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind;

/**
 * Validates a value before the binder saves it into the view model. If the validator calls
 * {@link ValidationContext#setInvalid()}, the binder does not save the value, and a command
 * that triggered the save is not executed.
 *
 * <p>Give a save binding a validator with {@code @validator(...)}, which takes a validator
 * instance (such as a view model property), the name of a built-in validator (such as
 * {@code 'beanValidator'}), or a class name; further arguments reach the validator through
 * {@link ValidationContext#getValidatorArg(String)}. A validator named by its class is
 * created once and shared, so it must be stateless. Extend
 * {@link org.zkoss.bind.validator.AbstractValidator} to report messages that a page shows
 * through the {@code validationMessages} of the component.
 *
 * <p>For example:
 * <pre>{@code
 * <window viewModel="@id('vm') @init('foo.ValidationMessagesVM')"
 *     validationMessages="@id('vmsgs')">
 *     <textbox value="@bind(vm.value1) @validator(vm.validator1)"
 *         errorMessage="@load(vmsgs[self])"/>
 * </window>
 * }</pre>
 * <pre>{@code
 * public Validator getValidator1() {
 *     return new AbstractValidator() {
 *         public void validate(ValidationContext ctx) {
 *             String val = (String) ctx.getProperty().getValue();
 *             if (!"abc".equalsIgnoreCase(val)) {
 *                 addInvalidMessage(ctx, "value must be 'abc' (case-insensitive), but is " + val);
 *             }
 *         }
 *     };
 * }
 * }</pre>
 * @author dennis
 * @since 6.0.0
 */
public interface Validator {

	/**
	 * Validates the value of {@link ValidationContext#getProperty()}, and calls
	 * {@link ValidationContext#setInvalid()} if it is not valid.
	 * @param ctx the validation context
	 */
	void validate(ValidationContext ctx);
}
