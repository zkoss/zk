/* BeanValidator.java

	Purpose:
		
	Description:
		
	History:
		2011/12/22 Created by Dennis Chen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.validator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

import javax.validation.ConstraintViolation;
import javax.validation.Validator;

import org.zkoss.bind.Property;
import org.zkoss.bind.ValidationContext;

/**
 * The built-in validator, named {@code 'beanValidator'}, that validates the value of a
 * property binding against the Bean Validation
 * (<a href="https://jcp.org/en/jsr/detail?id=303">JSR 303</a>) constraints declared on the
 * bean property, such as {@code @NotEmpty} on {@code User.lastName}. It requires a Bean
 * Validation implementation, such as Hibernate Validator, on the class path.
 *
 * <p>Use it with {@code @validator('beanValidator')} or
 * {@code @validator('org.zkoss.bind.validator.BeanValidator')} on a property binding. The
 * message of each violated constraint is added as an invalid message, as
 * {@link AbstractValidator} describes. These validator arguments are supported:
 * <ul>
 * <li>{@code key}: since 8.5, the key under which the messages are stored, so a page can
 * show them by key.</li>
 * <li>{@code groups}: an array of the validation groups ({@code Class[]}) to validate.</li>
 * </ul>
 *
 * <p>For example:
 * <pre>{@code
 * <window viewModel="@id('vm') @init('foo.UserVM')" validationMessages="@id('vmsgs')">
 *     <textbox id="tb2" value="@bind(vm.user.lastName) @validator('beanValidator')"/>
 *     <label value="@load(vmsgs[tb2])"/>
 *     <textbox value="@bind(vm.user.firstName) @validator('beanValidator', key='fn')"/>
 *     <label value="@load(vmsgs['fn'])"/>
 * </window>
 * }</pre>
 *
 * <p>It cannot validate a property of a form, which belongs to the form rather than to the
 * bean; the EE subclass {@code org.zkoss.zkmax.bind.BeanValidator} supports it, and in ZK EE
 * the name {@code 'beanValidator'} resolves to that subclass.
 * @author dennis
 * @since 6.0.0
 */
public class BeanValidator extends AbstractValidator {

	/**
	 * Returns the Bean Validation validator to use.
	 * <p>Default: the shared validator of {@link BeanValidations#getValidator()}.
	 * @return the Bean Validation validator
	 */
	protected Validator getValidator() {
		return BeanValidations.getValidator();
	}

	/**
	 * Validates a value against the constraints of a bean property.
	 * @param clz the bean class
	 * @param property the name of the bean property
	 * @param value the value to validate
	 * @param groups the validation groups, or {@code null} for the default group (since 8.0.0)
	 * @return the constraint violations, empty if the value is valid
	 *  @since 6.0.1
	 */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	protected Set<ConstraintViolation<?>> validate(Class clz, String property, Object value, Class<?>[] groups) {
		if (groups != null)
			return getValidator().validateValue(clz, property, value, groups);
		return getValidator().validateValue(clz, property, value);
	}
	
	/**
	 * Validates the value of the main property of the context against the constraints of its
	 * bean property, in the validation groups given by the {@code groups} validator argument,
	 * if any, and adds a message for each violation.
	 * @param ctx the validation context
	 */
	public void validate(ValidationContext ctx) {
		final Property p = ctx.getProperty();
		final Object base = p.getBase();
		String property = p.getProperty();
		final Object value = p.getValue();
		
		Object[] info = getValidationInfo(ctx, base, property);
		Class<?> clz = (Class<?>) info[0];
		property = (String) info[1];
		final Class<?>[] groups = (Class<?>[]) ctx.getValidatorArg("groups");
		
		Set<ConstraintViolation<?>> violations = validate(clz, property, value, groups);
		
		handleConstraintViolation(ctx, violations);
	}

	/**
	 * Sorts the violations, so that the order of several messages is predictable.
	 * <p>Default: sorts them by the text of their constraint annotations.
	 * @param viloations the violations to sort in place
	 */
	protected void sort(List<ConstraintViolation<?>> viloations) {
		Collections.sort(viloations, new Comparator<ConstraintViolation<?>>() {

			public int compare(ConstraintViolation<?> o1, ConstraintViolation<?> o2) {
				String s1 = o1.getConstraintDescriptor().getAnnotation().toString();
				String s2 = o2.getConstraintDescriptor().getAnnotation().toString();
				return s1.compareTo(s2);
			}
		});
	}

	/**
	 * Returns the bean class and the property name to validate against.
	 * <p>Default: the class of the base object, and the property unchanged.
	 * @param ctx the validation context
	 * @param base the base object
	 * @param property the property to validate
	 * @return an array of two items: the bean class, and the property name relative to that
	 * class
	 * @since 6.0.1
	 */

	protected Object[] getValidationInfo(ValidationContext ctx, Object base, String property) {
		Class<?> clz = base.getClass();
		return new Object[] { clz, property };
	}

	/**
	 * Handles the constraint violations.
	 * <p>Default: adds the message of each violation as an invalid message under the
	 * {@code key} validator argument; several messages are first sorted by
	 * {@link #sort(List)}.
	 * @param ctx the validation context
	 * @param violations the violations, possibly empty
	 * @since 6.0.1
	 */
	protected void handleConstraintViolation(ValidationContext ctx, Set<ConstraintViolation<?>> violations) {
		final String key = (String) ctx.getValidatorArg("key");
		final int s = violations.size();

		if (s == 1) {
			addInvalidMessage(ctx, key, violations.iterator().next().getMessage());
		} else if (s > 0) {
			String[] msgs = new String[violations.size()];
			// it is a Set, I tested in hibernate 4 , it doesn't guarantee the
			// order, so I sort it by annottion.toString
			List<ConstraintViolation<?>> l = new ArrayList<ConstraintViolation<?>>(violations);
			sort(l);

			for (int i = 0; i < msgs.length; i++) {
				msgs[i] = l.get(i).getMessage();
			}
			addInvalidMessages(ctx, key, msgs);
		}
	}
}
