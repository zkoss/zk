/* AbstractValidator.java

	Purpose:
		
	Description:
		
	History:
		2011/12/26 Created by Dennis Chen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.validator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.zkoss.bind.ValidationContext;
import org.zkoss.bind.Validator;
import org.zkoss.bind.sys.BinderCtrl;
import org.zkoss.bind.sys.Binding;
import org.zkoss.bind.sys.FormBinding;
import org.zkoss.bind.sys.PropertyBinding;
import org.zkoss.bind.sys.ValidationMessages;

/**
 * A skeletal {@link org.zkoss.bind.Validator} that reports invalid values with messages.
 * Each {@code addInvalidMessage} method marks the context invalid and stores the messages in
 * the {@link ValidationMessages} of the binder, which a page declares with
 * {@code validationMessages="@id('vmsgs')"} and reads with {@code @load(vmsgs[component])};
 * without it, the messages are dropped with a warning in the log. The messages of a property
 * binding are stored under its attribute, those of a form binding under the form id, and
 * those of a children binding are dropped.
 *
 * <p>For example:
 * <pre>{@code
 * public Validator getValidator2() {
 *     return new AbstractValidator() {
 *         public void validate(ValidationContext ctx) {
 *             Integer val = (Integer) ctx.getProperty().getValue();
 *             if (val == null || val < 10 || val > 100) {
 *                 addInvalidMessage(ctx, "value must be between 10 and 100, but is " + val);
 *             }
 *         }
 *     };
 * }
 * }</pre>
 *
 * @author dennis
 * @see ValidationMessages
 * @since 6.0.0
 */
public abstract class AbstractValidator implements Validator {

	private static final Logger log = LoggerFactory.getLogger(AbstractValidator.class);

	/**
	 * Marks the context invalid and adds a message.
	 * @param ctx the validation context
	 * @param message the message
	 */
	protected void addInvalidMessage(ValidationContext ctx, String message) {
		addInvalidMessages(ctx, null, new String[] { message });
	}

	/**
	 * Marks the context invalid and adds a message under a key.
	 * @param ctx the validation context
	 * @param key the key of the message, or {@code null}
	 * @param message the message
	 */
	protected void addInvalidMessage(ValidationContext ctx, String key, String message) {
		addInvalidMessages(ctx, key, new String[] { message });
	}

	/**
	 * Marks the context invalid and adds a message under a key, with the rejected value.
	 * @param ctx the validation context
	 * @param key the key of the message, or {@code null}
	 * @param message the message
	 * @param value the rejected value
	 * @since 8.0.1
	 */
	protected void addInvalidMessage(ValidationContext ctx, String key, String message, Object value) {
		addInvalidMessages(ctx, key, new String[] { message }, value);
	}

	/**
	 * Marks the context invalid and adds several messages.
	 * @param ctx the validation context
	 * @param messages the messages
	 */
	protected void addInvalidMessages(ValidationContext ctx, String[] messages) {
		addInvalidMessages(ctx, null, messages);
	}

	/**
	 * Marks the context invalid and adds several messages under a key.
	 * @param ctx the validation context
	 * @param key the key of the messages, or {@code null}
	 * @param messages the messages
	 */
	protected void addInvalidMessages(ValidationContext ctx, String key, String[] messages) {
		addInvalidMessages(ctx, key, messages, null);
	}

	/**
	 * Marks the context invalid and adds several messages under a key, with the rejected
	 * value. The other {@code addInvalidMessage} and {@code addInvalidMessages} methods call
	 * this one.
	 * @param ctx the validation context
	 * @param key the key of the messages, or {@code null}
	 * @param messages the messages
	 * @param value the rejected value, or {@code null}
	 * @since 8.0.1
	 */
	protected void addInvalidMessages(ValidationContext ctx, String key, String[] messages, Object value) {
		ctx.setInvalid();
		ValidationMessages vmsgs = ((BinderCtrl) ctx.getBindContext().getBinder()).getValidationMessages();
		if (vmsgs != null) {
			Binding binding = ctx.getBindContext().getBinding();
			String attr = null;
			if (binding instanceof PropertyBinding) {
				attr = ((PropertyBinding) binding).getFieldName();
			} else if (binding instanceof FormBinding) {
				attr = ((FormBinding) binding).getFormId();
			} else {
				//ignore children binding;
			}
			if (attr != null) {
				vmsgs.addMessages(ctx.getBindContext().getComponent(), attr, key, messages, value);
			}
		} else {
			log.warn("ValidationMessages not found on binder " + ctx.getBindContext().getBinder() + ", please init it");
		}
	}

}
