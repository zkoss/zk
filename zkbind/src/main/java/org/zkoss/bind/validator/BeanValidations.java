/* BeanValidations.java

	Purpose:
		
	Description:
		
	History:
		2011/12/22 Created by Dennis Chen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
 */
package org.zkoss.bind.validator;

import java.util.Set;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;

/**
 * Utilities for Bean Validation (JSR 303), sharing one validator built by the default
 * validator factory.
 * @author dennis
 * @since 6.0.0
 */
public class BeanValidations {
	private BeanValidations() {
		//no instance
	}
	private static class ValidatorHolder {
		private static ValidatorFactory buildFactory() {
			return Validation.buildDefaultValidatorFactory();
		}
		private static final Validator INSTANCE = buildFactory().getValidator();
	}

	/**
	 * Returns the shared Bean Validation validator, built by
	 * {@link Validation#buildDefaultValidatorFactory()} on first use.
	 * @return the shared validator
	 */
	public static Validator getValidator() {
		return ValidatorHolder.INSTANCE;
	}

	/**
	 * Validates a value against the constraints of a bean property, as
	 * {@link Validator#validateValue(Class, String, Object, Class...)} does.
	 * @param <T> the bean type
	 * @param clazz the bean class
	 * @param propName the name of the bean property
	 * @param value the value to validate
	 * @return the constraint violations, empty if the value is valid
	 */
	public static <T> Set<ConstraintViolation<T>> validate(Class<T> clazz, String propName, Object value) {
		return getValidator().validateValue(clazz, propName, value);
	}
}
