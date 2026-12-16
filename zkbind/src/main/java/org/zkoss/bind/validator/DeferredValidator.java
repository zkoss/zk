/* DeferredValidator.java

	Purpose:
		
	Description:
		
	History:
		2011/12/28 Created by Dennis Chen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.validator;

import java.io.Serializable;
import java.util.concurrent.atomic.AtomicReference;

import org.zkoss.bind.ValidationContext;
import org.zkoss.bind.Validator;
import org.zkoss.lang.Classes;
import org.zkoss.zk.ui.UiException;

/**
 * A validator that creates the real validator only when it first validates, so a validator
 * that needs third-party libraries, such as {@link BeanValidator}, which needs a Bean
 * Validation implementation, can be registered even if the libraries are absent. The real
 * validator is created once, with its no-argument constructor.
 * @author dennis
 * @since 6.0.0
 */
public class DeferredValidator implements Validator, Serializable {
	private static final long serialVersionUID = 6545009126528775045L;
	private String _clzName;
	private Class<Validator> _clz;
	private final AtomicReference<Validator> _target = new AtomicReference<>();

	/**
	 * Creates a validator that defers to an instance of the class of the given name.
	 * @param clzName the class name of the real validator
	 */
	public DeferredValidator(String clzName) {
		_clzName = clzName;
	}

	/**
	 * Creates a validator that defers to an instance of the given class.
	 * @param clz the class of the real validator
	 */
	public DeferredValidator(Class<Validator> clz) {
		_clz = clz;
	}

	@SuppressWarnings("unchecked")
	private Validator getValidator() throws Exception {
		if (_target.get() == null) {
			synchronized (this) {
				if (_target.get() == null) {
					if (_clz == null) {
						_clz = (Class<Validator>) Classes.forNameByThread(_clzName);
					}
					_target.set(_clz.getDeclaredConstructor().newInstance());
				}
			}
		}
		return _target.get();
	}

	/**
	 * Creates the real validator if not created yet, and passes the context to it.
	 * @param ctx the validation context
	 * @throws UiException if the real validator cannot be created or throws an exception,
	 * which is wrapped
	 */
	public void validate(ValidationContext ctx) {
		try {
			getValidator().validate(ctx);
		} catch (Exception e) {
			throw UiException.Aide.wrap(e, e.getMessage());
		}
	}

	public String toString() {
		return super.toString() + "[" + (_clzName != null
				? _clzName : (_target.get() != null ? _target.get() : _clz)) + "]";
	}

}
