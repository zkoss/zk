/* CompositeValidator.java

	Purpose:
		
	Description:
		
	History:
		2011/12/28 Created by Dennis Chen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.validator;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import org.zkoss.bind.ValidationContext;
import org.zkoss.bind.Validator;

/**
 * A validator that runs several validators in turn on the same context; each of them runs
 * even if an earlier one finds the value invalid. It cannot be changed after creation, so it
 * can be shared between binders.
 * @author dennis
 * @since 6.0.0
 */
public class CompositeValidator implements Validator, Serializable {
	private static final long serialVersionUID = 6545009126528775045L;
	private List<Validator> _validators;

	//I don't provide addValidator method since this class might be share between binders, 
	//if we provide addValidator, then we have to consider the thread-safe issue in validate();

	/**
	 * Creates a validator that runs the given validators in order.
	 * @param validator the validators; the list is copied
	 */
	public CompositeValidator(List<Validator> validator) {
		_validators = new ArrayList<Validator>(validator);
	}

	/**
	 * Creates a validator that runs the given validators in order.
	 * @param validators the validators
	 */
	public CompositeValidator(Validator... validators) {
		_validators = new ArrayList<Validator>();
		for (Validator v : validators) {
			_validators.add(v);
		}
	}

	public void validate(ValidationContext ctx) {
		for (Validator v : _validators) {
			v.validate(ctx);
		}
	}
}
