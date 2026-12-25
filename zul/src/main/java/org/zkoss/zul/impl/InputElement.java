/* InputElement.java

	Purpose:
		
	Description:
		
	History:
		Tue Jul  5 08:49:30     2005, Created by tomyeh

Copyright (C) 2005 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zul.impl;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.zkoss.json.JavaScriptValue;
import org.zkoss.lang.Exceptions;
import org.zkoss.lang.Objects;
import org.zkoss.lang.Strings;
import org.zkoss.zk.au.AuRequests;
import org.zkoss.zk.au.out.AuInvoke;
import org.zkoss.zk.au.out.AuSelect;
import org.zkoss.zk.au.out.AuWrongValue;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.WrongValueException;
import org.zkoss.zk.ui.event.ErrorEvent;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.InputEvent;
import org.zkoss.zk.ui.event.SelectionEvent;
import org.zkoss.zk.ui.ext.Disable;
import org.zkoss.zk.ui.ext.Readonly;
import org.zkoss.zk.ui.ext.Scopes;
import org.zkoss.zk.ui.sys.BooleanPropertyAccess;
import org.zkoss.zk.ui.sys.IntPropertyAccess;
import org.zkoss.zk.ui.sys.ObjectPropertyAccess;
import org.zkoss.zk.ui.sys.PropertyAccess;
import org.zkoss.zk.ui.sys.StringPropertyAccess;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.ClientConstraint;
import org.zkoss.zul.Constraint;
import org.zkoss.zul.CustomConstraint;
import org.zkoss.zul.SimpleConstraint;
import org.zkoss.zul.ext.Constrainted;
import org.zkoss.zul.mesg.MZul;

/**
 * A skeletal implementation of an input component, such as
 * {@link org.zkoss.zul.Textbox}, {@link org.zkoss.zul.Intbox} and
 * {@link org.zkoss.zul.Datebox}. It holds the value in its own type, converts it
 * from and to the text a user types ({@link #coerceFromString},
 * {@link #coerceToString}), and validates it with a {@link Constraint}
 * ({@link #setConstraint(Constraint)}).
 *
 * <p>A constraint can also be given as a string ({@link #setConstraint(String)}). For
 * example, on a {@link org.zkoss.zul.Textbox}, which parses it with
 * {@link SimpleConstraint#getInstance(String)}:
 * <pre>{@code
 * <textbox constraint="no empty: Please enter a name"/>
 * <textbox constraint="/.+@.+\.[a-z]+/: Invalid e-mail address"/>
 * }</pre>
 *
 * <p>When a value is wrong, the component enters the error mode
 * ({@link #getErrorMessage}): the client shows the error, and the getters of the value
 * throw {@link WrongValueException} until a correct value is entered or assigned.
 *
 * <p>Events: onChange, onChanging, onFocus, onBlur, onSelection and onError.
 *
 * @author tomyeh
 */
public abstract class InputElement extends XulElement implements Constrainted, Readonly, Disable {
	private static final Logger log = LoggerFactory.getLogger(InputElement.class);

	static {
		addClientEvent(InputElement.class, Events.ON_CHANGE, CE_IMPORTANT | CE_REPEAT_IGNORE);
		addClientEvent(InputElement.class, Events.ON_CHANGING, CE_DUPLICATE_IGNORE);
		addClientEvent(InputElement.class, Events.ON_FOCUS, CE_DUPLICATE_IGNORE);
		addClientEvent(InputElement.class, Events.ON_BLUR, CE_DUPLICATE_IGNORE);
		addClientEvent(InputElement.class, Events.ON_SELECTION, CE_REPEAT_IGNORE);
		addClientEvent(InputElement.class, Events.ON_ERROR, CE_DUPLICATE_IGNORE | CE_IMPORTANT);
	}

	/** The value. */
	protected Object _value;
	/** The width in characters; see {@link #getCols}. */
	protected int _cols;
	private AuxInfo _auxinf;
	private boolean _disabled, _readonly;
	/** Whether this input is validated (Feature 1461209). */
	private boolean _valided;
	private boolean _inplace;
	private String _placeholder;
	private Map<String, String> _inputAttributes;

	/**
	 * Returns the placeholder text, which is shown while the input is empty.
	 * <p>Default: null.
	 * @return the placeholder text, or null if none
	 * @since 6.5.0
	 * @see #setPlaceholder
	 */
	public String getPlaceholder() {
		return _placeholder;
	}

	/**
	 * Sets the placeholder text, which is shown while the input is empty.
	 * @param placeholder the placeholder text, or null for none
	 * @since 6.5.0
	 * @see #getPlaceholder
	 */
	public void setPlaceholder(String placeholder) {
		if (!Objects.equals(_placeholder, placeholder)) {
			_placeholder = placeholder;
			smartUpdate("placeholder", _placeholder);
		}
	}

	/**
	 * Sets whether in-place editing is enabled: the input looks like a label
	 * until the user focuses it.
	 * @param inplace true to enable in-place editing
	 * @since 5.0.0
	 * @see #isInplace
	 */
	public void setInplace(boolean inplace) {
		if (_inplace != inplace) {
			_inplace = inplace;
			smartUpdate("inplace", _inplace);
		}
	}

	/**
	 * Returns whether in-place editing is enabled: the input looks like a label
	 * until the user focuses it.
	 * <p>Default: false.
	 * @return true if in-place editing is enabled
	 * @since 5.0.0
	 * @see #setInplace
	 */
	public boolean isInplace() {
		return _inplace;
	}

	/** Returns whether this input is disabled.
	 * <p>Default: false.
	 * @see #setDisabled
	 */
	public boolean isDisabled() {
		return _disabled;
	}

	/** Sets whether this input is disabled.
	 * @param disabled true to disable this input
	 * @see #isDisabled
	 */
	public void setDisabled(boolean disabled) {
		if (_disabled != disabled) {
			_disabled = disabled;
			smartUpdate("disabled", _disabled);
		}
	}

	/** Returns whether this input is read-only.
	 * <p>Default: false.
	 * @see #setReadonly
	 */
	public boolean isReadonly() {
		return _readonly;
	}

	/** Sets whether this input is read-only.
	 * @param readonly true to make this input read-only
	 * @see #isReadonly
	 */
	public void setReadonly(boolean readonly) {
		if (_readonly != readonly) {
			_readonly = readonly;
			smartUpdate("readonly", _readonly);
		}
	}

	/** Returns the name of this component, which is the {@code name} of the HTML input.
	 * <p>Default: null.
	 * <p>The name is used only to work with a legacy web application that
	 * handles the request with servlets, for example by submitting an HTML form.
	 * An application based purely on ZK's event-driven model does not need it.
	 * @return the name, or null if none
	 * @see #setName
	 */
	public String getName() {
		return _auxinf != null ? _auxinf.name : null;
	}

	/** Sets the name of this component, which is the {@code name} of the HTML input.
	 *
	 * @param name the name of this component; "" is converted to null
	 * @see #getName
	 */
	public void setName(String name) {
		if (name != null && name.length() == 0)
			name = null;
		if (!Objects.equals(_auxinf != null ? _auxinf.name : null, name)) {
			initAuxInfoForInputElement().name = name;
			smartUpdate("name", getName());
		}
	}

	/** Returns the error message caused by a wrong value, or null if there is no error.
	 *
	 * <p>The error message is set when the user enters a wrong value,
	 * or setValue is called with a wrong value.
	 * It is cleared once a correct value is assigned.
	 *
	 * <p>While the error message is set, this input is in the error mode:
	 * {@link #getText} and the getValue methods, such as
	 * {@link org.zkoss.zul.Textbox#getValue} and {@link org.zkoss.zul.Intbox#getValue},
	 * throw {@link WrongValueException}.
	 * @return the error message, or null if there is no error
	 * @see #setErrorMessage
	 */
	public String getErrorMessage() {
		return _auxinf != null ? _auxinf.errmsg : null;
	}

	/** Associates an error message with this input, and shows it at the client.
	 * <p>An application rarely calls this method; it throws
	 * {@link WrongValueException} instead.
	 * <p>Note that it does not call {@link CustomConstraint#showCustomError},
	 * even if {@link #getConstraint} implements {@link CustomConstraint}.
	 * @param errmsg the error message; null or "" clears the error, as
	 * {@link #clearErrorMessage()} does
	 * @since 5.0.4
	 * @see #getErrorMessage
	 */
	public void setErrorMessage(String errmsg) {
		if (errmsg != null && errmsg.length() > 0) {
			initAuxInfoForInputElement().errmsg = errmsg;
			response(new AuWrongValue(this, errmsg));
		} else {
			clearErrorMessage();
		}
	}

	/** Clears the error message.
	 *
	 * <p>The error message is cleared automatically, so you rarely need
	 * to call this method.
	 * However, if a constraint depends on several inputs and
	 * the error can be corrected by changing another one of them,
	 * you may have to clear the error message by calling this method.
	 *
	 * <p>For example, assume you have two {@link org.zkoss.zul.Intbox}es
	 * and the value of the first one must be smaller than that of the
	 * second one. Then, call this method on the second intbox
	 * once the validation of the first intbox succeeds, and vice versa.
	 * Otherwise, if the user fixes the error by lowering the value of the
	 * first one, the error message of the second intbox remains, because its
	 * content does not change.
	 *
	 * @param revalidateRequired whether to validate the current value again
	 * when {@link #getText} or another getter (such as {@link org.zkoss.zul.Intbox#getValue})
	 * is called.
	 * If false, the current value is assumed to be correct and is not checked again.
	 * Note: when an input element is constructed, its initial value
	 * is assumed not validated yet.
	 * @since 3.0.1
	 */
	public void clearErrorMessage(boolean revalidateRequired) {
		if (_auxinf != null && _auxinf.errmsg != null) {
			_auxinf.errmsg = null;
			Clients.clearWrongValue(this);
		}
		_valided = !revalidateRequired;
	}

	/** Clears the error message.
	 * It is the same as {@code clearErrorMessage(false)}: the current
	 * value is assumed to be correct, and {@link #getText} or another getter
	 * (such as {@link org.zkoss.zul.Intbox#getValue}) does not validate it again.
	 *
	 * <p>The error message is cleared automatically, so you rarely need
	 * to call this method.
	 *
	 * @see #clearErrorMessage(boolean)
	 */
	public void clearErrorMessage() {
		clearErrorMessage(false);
	}

	/** Returns the value as a string.
	 * In most cases, use the getValue method of the subclass instead, such as
	 * {@link org.zkoss.zul.Textbox#getValue} and
	 * {@link org.zkoss.zul.Intbox#getValue}.
	 *
	 * <p>It calls {@link #checkUserError} to make sure there is no user error,
	 * and then {@link #coerceToString} to convert the stored value into a string.
	 *
	 * @return the value as a string
	 * @exception WrongValueException if the user entered a wrong value
	 * @see #setText
	 */
	public String getText() throws WrongValueException {
		checkUserError();
		return coerceToString(_value);
	}

	/** Sets the value as a string.
	 * In most cases, use the setValue method of the subclass instead, such as
	 * {@link org.zkoss.zul.Textbox#setValue} and
	 * {@link org.zkoss.zul.Intbox#setValue}.
	 *
	 * <p>It calls {@link #coerceFromString} first and then {@link #validate}.
	 * A subclass may override them for type conversion and special
	 * validation.
	 *
	 * @param value the value; null is considered empty
	 * @exception WrongValueException if the value is longer than {@link #getMaxlength},
	 * cannot be converted, or violates the constraint
	 * @see #getText
	 */
	public void setText(String value) throws WrongValueException {
		if (_auxinf != null && _auxinf.maxlength > 0 && value != null && value.length() > _auxinf.maxlength)
			throw new WrongValueException(this, MZul.STRING_TOO_LONG, Integer.valueOf(_auxinf.maxlength));

		final Object val = coerceFromString(value);

		// cannot use java.util.Objects.equals() because it will cause BigDecimal with String comparison to be wrong. See B95_ZK_4658Test.
		final boolean same = Objects.equals(_value, val);
		boolean errFound = false;
		if (!same || !_valided || (_auxinf != null && _auxinf.errmsg != null)) { //note: the first time (!_valided) must always validate
			validate(val); //Bug 2946917: don't validate if not changed

			errFound = _auxinf != null && _auxinf.errmsg != null;
			clearErrorMessage();
		}

		if (!same) {
			_value = val;
			smartUpdate("_value", marshall(val));
		} else if (errFound) {
			smartUpdate("_value", marshall(_value)); //send back original value
			//Bug 1876292: make sure client see the updated value
		}
	}

	/** Converts the text passed to {@link #setText}, or entered by the user, to the
	 * type of the value.
	 *
	 * <p>Implementation note:<br>
	 * To store the value in another type, such as BigDecimal, implement both
	 * {@link #coerceToString} and {@link #coerceFromString} to convert between a
	 * string and that type.
	 *
	 * <p>It may be called with null; an implementation shall handle it.
	 * @param value the text, or null
	 * @return the value in the type of this input
	 * @exception WrongValueException if the text cannot be converted
	 */
	protected abstract Object coerceFromString(String value) throws WrongValueException;

	/** Converts a value to the text shown to the user, as {@link #getText} returns.
	 * An implementation converts null to an empty string.
	 *
	 * <p>Implementation note:<br>
	 * To store the value in another type, such as BigDecimal, implement both
	 * {@link #coerceToString} and {@link #coerceFromString} to convert between a
	 * string and that type.
	 * @param value the value, or null
	 * @return the text (never null)
	 */
	protected abstract String coerceToString(Object value);

	/** Validates the value returned by {@link #coerceFromString}.
	 * <p>Default: calls {@link Constraint#validate} of {@link #getConstraint}, if any.
	 * <p>You rarely need to override this method.
	 * @param value the value to validate
	 * @exception WrongValueException if the value violates the constraint
	 */
	protected void validate(Object value) throws WrongValueException {
		final Constraint constr = getConstraint();
		if (constr != null) { //then _auxinf must be non-null
			//Bug 1698190: constructor might be zscript
			Scopes.beforeInterpret(this);
			try {
				constr.validate(this, value);
				if (!_auxinf.checkOnly && (constr instanceof CustomConstraint)) {
					try {
						((CustomConstraint) constr).showCustomError(this, null);
						//not call thru showCustomError(Wrong...) for better performance
					} catch (Throwable ex) {
						log.error("", ex);
					}
				}
			} finally {
				Scopes.afterInterpret();
			}
		}
	}

	/** Shows the error message in a custom way by calling
	 * {@link CustomConstraint#showCustomError}, if the constraint
	 * implements {@link CustomConstraint}.
	 *
	 * <p>A derived class shall call this method before throwing
	 * {@link WrongValueException}, so the constraint, if any, can show the
	 * error message in a custom way.
	 *
	 * @param ex the exception, or null to clean up the error.
	 * @return the exception (ex)
	 */
	protected WrongValueException showCustomError(WrongValueException ex) {
		if (_auxinf != null && _auxinf.constr instanceof CustomConstraint) {
			Scopes.beforeInterpret(this);
			try {
				((CustomConstraint) _auxinf.constr).showCustomError(this, ex);
			} catch (Throwable t) {
				log.error("", t); //and ignore it
			} finally {
				Scopes.afterInterpret();
			}
		}
		return ex;
	}

	/** Returns the maximum number of characters a user can enter.
	 * <p>Default: 0 (non-positive means unlimited).
	 * @return the maximum number of characters; non-positive for unlimited
	 * @see #setMaxlength
	 */
	public int getMaxlength() {
		return _auxinf != null ? _auxinf.maxlength : 0;
	}

	/** Sets the maximum number of characters a user can enter; {@link #setText}
	 * rejects a longer text.
	 * <p>The length includes the characters of the format, if specified.
	 * @param maxlength the maximum length; non-positive means unlimited
	 * @see #getMaxlength
	 */
	public void setMaxlength(int maxlength) {
		if ((_auxinf != null ? _auxinf.maxlength : 0) != maxlength) {
			initAuxInfoForInputElement().maxlength = maxlength;
			smartUpdate("maxlength", getMaxlength());
		}
	}

	/** Returns the visible width of this input, in characters.
	 * <p>Default: 0 (non-positive means the browser's default).
	 * @return the number of characters; non-positive for the browser's default
	 * @see #setCols
	 */
	public int getCols() {
		return _cols;
	}

	/** Sets the visible width of this input, in characters.
	 * @param cols the width in characters; 0 means the browser's default
	 * @exception WrongValueException if {@code cols} is negative
	 * @see #getCols
	 */
	public void setCols(int cols) throws WrongValueException {
		if (cols < 0)
			throw new WrongValueException("Illegal cols: " + cols);

		if (_cols != cols) {
			_cols = cols;
			smartUpdate("cols", _cols);
		}
	}

	/** Returns whether onChange is sent as soon as the user types; the same as
	 * {@link #isInstant}.
	 * @return true if onChange is sent as soon as the user types
	 * @since 6.0.0
	 */
	public boolean getInstant() {
		return isInstant();
	}

	/** Returns whether onChange is sent as soon as the user types, rather than only
	 * when the input loses focus or before an onOK, onCancel or onCtrlKey event is sent.
	 * <p>Default: false.
	 * @return true if onChange is sent as soon as the user types
	 * @since 8.0.0
	 * @see #setInstant
	 */
	public boolean isInstant() {
		return _auxinf != null && _auxinf.instant;
	}

	/** Sets whether onChange is sent as soon as the user types.
	 * @param instant true to send onChange as soon as the user types
	 * @since 6.0.0
	 * @see #isInstant
	 */
	public void setInstant(boolean instant) {
		if (getInstant() != instant) {
			initAuxInfoForInputElement().instant = instant;
			smartUpdate("instant", getInstant());
		}
	}

	/** Returns whether this input accepts several lines.
	 * <p>Default: false; a subclass that supports it, such as
	 * {@link org.zkoss.zul.Textbox}, overrides it.
	 * @return true if this input accepts several lines
	 */
	public boolean isMultiline() {
		return false;
	}

	/** Returns the {@code type} of the HTML input.
	 * <p>Default: "text".
	 * @return the type of the HTML input
	 */
	public String getType() {
		return "text";
	}

	/** Selects the whole text in this input.
	 */
	public void select() {
		response(new AuSelect(this));
	}

	/** Sets the constraint by a string. The component parses the string into a
	 * {@link Constraint} and sets it with {@link #setConstraint(Constraint)}, so the syntax
	 * it accepts depends on the component's constraint class: for example,
	 * {@link org.zkoss.zul.Textbox} parses it with {@link SimpleConstraint#getInstance(String)},
	 * and {@link org.zkoss.zul.Datebox} with {@link org.zkoss.zul.SimpleDateConstraint}.
	 * @param constr the constraint in the syntax of {@link SimpleConstraint}: flags such as
	 * "no empty" or "no negative, no zero" separated by commas, a regular expression between
	 * slashes, or both, optionally followed by ": " and an error message; null for no constraint
	 * @see #setConstraint(Constraint)
	 * @see #getConstraintString
	 */
	public void setConstraint(String constr) {
		setConstraint(constr != null ? SimpleConstraint.getInstance(constr) : null); //Bug 2564298
	}

	public void setConstraint(Constraint constr) {
		if (!Objects.equals(_auxinf != null ? _auxinf.constr : null, constr)) {
			initAuxInfoForInputElement().constr = constr;
			_valided = false;

			if (_auxinf.constr instanceof CustomConstraint) { //client ignored if custom
				smartUpdate("constraint", "[c"); //implies validated at server
				return;
			} else if (_auxinf.constr instanceof ClientConstraint) {
				final ClientConstraint cc = (ClientConstraint) _auxinf.constr;
				final JavaScriptValue cpkgs = getClientPackages(cc);
				if (cpkgs != null)
					smartUpdate("_0", cpkgs); //name doesn't matter

				final Object code = getClientConstraintCode(cc);
				if (code != null) {
					if (code instanceof JavaScriptValue)
						smartUpdate("z$al", code);
					else //must be string
						smartUpdate("constraint", new JavaScriptValue((String) code));
					return;
				}
			}
			smartUpdate("constraint", _auxinf.constr != null ? "[s" : null);
		}
	}

	private static JavaScriptValue getClientPackages(ClientConstraint cc) {
		final String cpkg = cc.getClientPackages();
		return cpkg != null ? new JavaScriptValue("zk.load('" + cpkg + "')") : null;
	}

	private static Object getClientConstraintCode(ClientConstraint cc) {
		final String js = cc.getClientConstraint();
		if (js != null && js.length() > 0) {
			final char c = js.charAt(0);
			if (c != '\'' && c != '"')
				return new JavaScriptValue("{constraint:function(){\nreturn " + js + ";}}");
			//some JavaScript code => z$al
			return js;
		}
		return null;
	}

	public Constraint getConstraint() {
		return _auxinf != null ? _auxinf.constr : null;
	}

	/**
	 * Returns the string the constraint was created from, such as by
	 * {@link #setConstraint(String)}, or null if there is no constraint, it is not a
	 * {@link SimpleConstraint}, or it was not created from a string.
	 * @return the string, or null if there is none to return
	 * @since 10.0.0
	 */
	public String getConstraintString() {
		Constraint constraint = getConstraint();
		if (constraint instanceof SimpleConstraint) {
			return ((SimpleConstraint) constraint).getRawValue();
		}
		return null;
	}

	/** Returns the value in the type of this input.
	 * A subclass uses it to implement its getValue method.
	 * For example, {@link org.zkoss.zul.Intbox#getValue} is the same
	 * as this method except for the signature.
	 *
	 * <p>It calls {@link #checkUserError} to make sure there is no user error.
	 * @return the value, or null if it is empty
	 * @exception WrongValueException if the user entered a wrong value
	 * @see #getText
	 */
	protected Object getTargetValue() throws WrongValueException {
		checkUserError();
		return _value;
	}

	/** Returns the value directly, without checking for an error the user has not
	 * corrected yet. In other words, it does NOT call
	 * {@link #checkUserError}.
	 *
	 * <p>Note: if the user entered an incorrect value (that is, one that caused
	 * {@link WrongValueException}), the incorrect value is not
	 * stored, so this method returns the last correct value.
	 *
	 * @return the last correct value, or null if it is empty
	 * @see #getRawText
	 * @see #getText
	 * @see #setRawValue
	 */
	public Object getRawValue() {
		return _value;
	}

	/** Returns the value as a string directly, without checking for an error the
	 * user has not corrected yet. In other words, it does NOT call
	 * {@link #checkUserError}.
	 *
	 * <p>Note: if the user entered an incorrect value (that is, one that caused
	 * {@link WrongValueException}), the incorrect value is not
	 * stored, so this method returns the last correct value.
	 *
	 * @return the last correct value as a string
	 * @see #getRawValue
	 * @see #getText
	 */
	public String getRawText() {
		return coerceToString(_value);
	}

	/** Sets the value directly, and sends it to the client. The caller must make sure
	 * the value is correct (or intends it to be incorrect), because this method
	 * does not validate it.
	 *
	 * <p>Use setValue, such as {@link org.zkoss.zul.Textbox#setValue}, unless you
	 * really want to set an illegal value, such as an empty string to a textbox with
	 * a no-empty constraint.
	 *
	 * <p>Note: since 3.0.1, the value is validated when
	 * {@link #getText} or another getter (such as {@link org.zkoss.zul.Intbox#getValue})
	 * is called. In other words, the value is assumed not validated yet, the same
	 * state as when this component is created. To skip that validation, call
	 * {@link #clearErrorMessage()}.
	 *
	 * <p>It also clears the error message, if any.
	 *
	 * @param value the value, in the type of this input
	 *
	 * @see #getRawValue
	 */
	public void setRawValue(Object value) {
		if ((_auxinf != null && _auxinf.errmsg != null) || !Objects.equals(_value, value)) {
			clearErrorMessage(true);
			_value = value;
			smartUpdate("_value", marshall(_value));
		}
	}

	/** Sets the value directly.
	 * Note: unlike {@link #setRawValue} and setValue, this method
	 * assigns the value without clearing the error message or
	 * sending it to the client.
	 *
	 * <p>It is usually used only in the constructor.
	 * {@link #setRawValue} works in the constructor too, but this method
	 * performs better.
	 * @param value the value, in the type of this input
	 * @since 3.0.3
	 */
	protected void setValueDirectly(Object value) {
		_value = value;
	}

	/** Returns whether the current value of this input is correct.
	 * If it is not, the next call to the getValue method
	 * throws {@link WrongValueException}.
	 * <p>It validates a value that is not validated yet, without showing an error.
	 * @return true if there is no error and the value satisfies the constraint
	 */
	public boolean isValid() {
		if (_auxinf != null && _auxinf.errmsg != null)
			return false;

		if (!_valided && _auxinf != null && _auxinf.constr != null) {
			_auxinf.checkOnly = true;
			try {
				validate(_value);
			} catch (Throwable ex) {
				return false;
			} finally {
				_auxinf.checkOnly = false;
			}
		}
		return true;
	}

	/**
	 * Replaces the text between the given positions with a new text, and then
	 * selects the new text or places the cursor before it.
	 * Positions out of the text are moved to its bounds; nothing happens if
	 * {@code start} is greater than {@code end}.
	 *
	 * @param start the start position of the text (included)
	 * @param end the end position of the text (excluded)
	 * @param newtxt the new text; null is considered empty
	 * @param isHighLight true to select the new text; false to place the cursor
	 *            at {@code start}. An empty new text always places the cursor.
	 * @exception WrongValueException if the current value is wrong, or the new
	 *            text is rejected by {@link #setText}
	 */
	public void setSelectedText(int start, int end, String newtxt, boolean isHighLight) {
		if (start <= end) {
			final String txt = getText();
			final int len = txt.length();
			if (start < 0)
				start = 0;
			if (start > len)
				start = len;
			if (end < 0)
				end = 0;
			if (end > len)
				end = len;

			if (newtxt == null)
				newtxt = "";

			setText(txt.substring(0, start) + newtxt + txt.substring(end));
			setSelectionRange(start, isHighLight ? start + newtxt.length() : start);
		}
	}

	/**
	 * Selects the text between the given positions at the client, focusing the
	 * input first if it does not have the focus. A position below 0 is moved to 0
	 * and one beyond the text to its end; if {@code start} is then greater than
	 * {@code end}, the browser moves the start to the end.
	 *
	 * <p>Set both arguments to the same value to move the cursor to
	 * the corresponding position without selecting text.
	 * 
	 * @param start the start position of the text (included)
	 * @param end the end position of the text (excluded)
	 */
	public void setSelectionRange(int start, int end) {
		response(new AuSelect(this, start, end));
	}

	/**
	 * Inserts the text at the current cursor position at the client.
	 * It triggers the focus and change events.
	 *
	 * @param text the text to insert; null or "" does nothing
	 * @since 8.5.1
	 */
	public void setInsertedText(String text) {
		if (!Strings.isEmpty(text))
			response(new AuInvoke(this, "setInsertedText", text));
	}

	/** Checks whether the user entered a wrong value and has not corrected it yet,
	 * and validates a value that is not validated yet.
	 * Since the user might enter a wrong value and move on to other components,
	 * this method is called when {@link #getText} or {@link #getTargetValue} is
	 * called.
	 *
	 * <p>A subclass rarely calls this method if it uses only
	 * {@link #getText} and {@link #getTargetValue}.
	 * @exception WrongValueException if the value is wrong
	 */
	protected void checkUserError() throws WrongValueException {
		if (_auxinf != null && _auxinf.errmsg != null)
			throw new WrongValueException(this, _auxinf.errmsg);
		//Note: we still throw exception to abort the exec flow
		//It's client's job NOT to show the error box!
		//(client checks z.srvald to decide whether to open error box)

		if (!_valided && _auxinf != null && _auxinf.constr != null)
			setText(coerceToString(_value));
	}

	/**
	 * Returns the CSS class added to the error box of this component.
	 * <p>Default: null.
	 * @return the CSS class, or null
	 * @since 8.0.1
	 * @see #setErrorboxSclass
	 */
	public String getErrorboxSclass() {
		return _auxinf != null ? _auxinf.errorboxSclass : null;
	}

	/**
	 * Sets the CSS class added to the error box of this component.
	 * @param sclass the CSS class; "" is converted to null
	 * @since 8.0.1
	 * @see #getErrorboxSclass
	 */
	public void setErrorboxSclass(String sclass) {
		if (sclass != null && sclass.length() == 0)
			sclass = null;
		if (!Objects.equals(_auxinf != null ? _auxinf.errorboxSclass : null, sclass)) {
			initAuxInfoForInputElement().errorboxSclass = sclass;
			smartUpdate("errorboxSclass", getErrorboxSclass());
		}
	}

	/**
	 * Returns the CSS class added to the icon of the error box of this component.
	 * <p>Default: null.
	 * @return the CSS class, or null
	 * @since 8.0.1
	 * @see #setErrorboxIconSclass
	 */
	public String getErrorboxIconSclass() {
		return _auxinf != null ? _auxinf.errorboxIconSclass : null;
	}

	/**
	 * Sets the CSS class added to the icon of the error box of this component.
	 * @param iconSclass the CSS class; "" is converted to null
	 * @since 8.0.1
	 * @see #getErrorboxIconSclass
	 */
	public void setErrorboxIconSclass(String iconSclass) {
		if (iconSclass != null && iconSclass.length() == 0)
			iconSclass = null;
		if (!Objects.equals(_auxinf != null ? _auxinf.errorboxSclass : null, iconSclass)) {
			initAuxInfoForInputElement().errorboxIconSclass = iconSclass;
			smartUpdate("errorboxIconSclass", getErrorboxIconSclass());
		}
	}
	
	/**
	 * Returns the additional attributes of the HTML input, as set by
	 * {@link #setInputAttributes(Map)}.
	 * <p>Default: null.
	 * @return a map from attribute names to values, or null
	 * @since 8.6.1
	 */
	public Map<String, String> getInputAttributes() {
		return _inputAttributes;
	}

	/**
	 * Sets additional attributes of the HTML input of this component.
	 * It replaces only the attributes set by this method before.
	 * @param inputAttributes a map from attribute names to values; it is kept,
	 * not copied
	 * @since 8.6.1
	 * @see #getInputAttributes
	 */
	public void setInputAttributes(Map<String, String> inputAttributes) {
		if (!Objects.equals(_inputAttributes, inputAttributes)) {
			_inputAttributes = inputAttributes;
			smartUpdate("inputAttributes", _inputAttributes);
		}
	}
	
	/**
	 * Sets additional attributes of the HTML input of this component from a string.
	 * It replaces only the attributes set by this method before.
	 * @param inputAttributes {@code name=value} pairs separated by ";", for example
	 * "spellcheck=true;autocorrect=on"; null or "" does nothing
	 * @since 8.6.1
	 * @see #setInputAttributes(Map)
	 */
	public void setInputAttributes(String inputAttributes) {
		if (!Strings.isEmpty(inputAttributes)) {
			Map<String, String> map = new HashMap<String, String>();
			String[] attributes = inputAttributes.split(";");
			for (String attr : attributes) {
				String[] keyAndValue = attr.split("=");
				map.put(keyAndValue[0], keyAndValue[1]);
			}
			setInputAttributes(map);
		}
	}

	/** Returns false: an input element accepts no child. */
	protected boolean isChildable() {
		return false;
	}

	public WrongValueException onWrongValue(WrongValueException ex) {
		initAuxInfoForInputElement().errmsg = Exceptions.getMessage(ex);
		return showCustomError(ex);
	}

	/** Marshals the value sent to the client.
	 *
	 * <p>Override it if the value is not JSON compatible.
	 * @param value the value to be sent to the client
	 * @return the marshalled value
	 * @since 5.0.5
	 */
	protected Object marshall(Object value) {
		return value;
	}

	/** Unmarshals the value returned from the client.
	 *
	 * <p>Override it if the value is not JSON compatible.
	 * @param value the value returned from client
	 * @return the unmarshalled value
	 * @since 5.0.5
	 */
	protected Object unmarshall(Object value) {
		return value;
	}

	private void setValueByClient(Object value, String valstr) {
		if (_auxinf != null && _auxinf.maxlength > 0 && valstr != null && valstr.length() > _auxinf.maxlength)
			throw new WrongValueException(this, MZul.STRING_TOO_LONG, Integer.valueOf(_auxinf.maxlength));

		final boolean same = Objects.equals(_value, value);
		boolean errFound = false;
		if (!same || !_valided || (_auxinf != null && _auxinf.errmsg != null)) { //note: the first time (!_valided) must always validate
			validate(value); //Bug 2946917: don't validate if not changed

			errFound = _auxinf != null && _auxinf.errmsg != null;
			clearErrorMessage();
		}

		if (!same) {
			_value = value;
		} else if (errFound) {
			smartUpdate("_value", marshall(_value)); //send back original value
			//Bug 1876292: make sure client see the updated value
		}
	}

	/** Processes an AU request.
	 *
	 * <p>Default: in addition to what {@link XulElement#service} handles,
	 * it handles onChange, onChanging, onError and onSelection.
	 * @since 5.0.0
	 */
	public void service(org.zkoss.zk.au.AuRequest request, boolean everError) {
		final String cmd = request.getCommand();
		if (cmd.equals(Events.ON_CHANGE)) {
			try {
				final Object oldval = _value;
				Object value = null;
				final Map<String, Object> data = request.getData();
				final String rawValue = (String) data.get("rawValue");
				if (rawValue != null) {
					value = coerceFromString(rawValue);
				} else {
					final Object clientv = data.get("value");
					try {
						value = unmarshall(clientv);
					} catch (NumberFormatException ex) {
						throw new WrongValueException(this, MZul.NUMBER_REQUIRED, clientv);
					}
				}

				final String valstr = coerceToString(value);
				setValueByClient(value, valstr); //always since it might have func even not change
				if (rawValue != null && !rawValue.equals(valstr))
					smartUpdate("_value", marshall(_value));

				if (Objects.equals(oldval, _value))
					return; //Bug 1881557: don't post event if not modified

				final InputEvent evt = new InputEvent(cmd, this, valstr, oldval, //20101022, henrichen: for backward compatible, must coerceToString
						AuRequests.getBoolean(data, "bySelectBack"), AuRequests.getInt(data, "start", 0));
				Events.postEvent(evt);
			} catch (WrongValueException ex) {
				initAuxInfoForInputElement().errmsg = ex.getMessage();
				throw ex; //No need to go through onWrongValue since UiEngine will do it
			}
		} else if (cmd.equals(Events.ON_CHANGING)) {
			final Map<String, Object> data = request.getData();
			final Object clientv = data.get("value");
			final Object oldval = _value;
			final InputEvent evt = new InputEvent(cmd, this, clientv == null ? "" : clientv.toString(), oldval, //clientv is what user input (not marshal)
					AuRequests.getBoolean(data, "bySelectBack"), AuRequests.getInt(data, "start", 0));
			Events.postEvent(evt);
		} else if (cmd.equals(Events.ON_ERROR)) {
			ErrorEvent evt = ErrorEvent.getErrorEvent(request, _value);
			final String msg = evt.getMessage();
			initAuxInfoForInputElement().errmsg = msg != null && msg.length() > 0 ? msg : null;
			Events.postEvent(evt);
		} else if (cmd.equals(Events.ON_SELECTION)) {
			Events.postEvent(SelectionEvent.getSelectionEvent(request));
		} else
			super.service(request, everError);
	}

	protected void renderProperties(org.zkoss.zk.ui.sys.ContentRenderer renderer) throws java.io.IOException {
		super.renderProperties(renderer);

		render(renderer, "_value", marshall(_value));
		//ZK-658: we have to render the value before constraint
		render(renderer, "readonly", _readonly);
		render(renderer, "disabled", _disabled);
		render(renderer, "name", getName());
		render(renderer, "inplace", _inplace);

		if (_placeholder != null)
			render(renderer, "placeholder", _placeholder);
		if (_inputAttributes != null)
			render(renderer, "inputAttributes", _inputAttributes);

		int v;
		if ((v = getMaxlength()) > 0)
			renderer.render("maxlength", v);
		if (_cols > 0)
			renderer.render("cols", _cols);
		if (getInstant())
			renderer.render("instant", true);

		boolean constrDone = false;
		final Constraint constr = _auxinf != null ? _auxinf.constr : null;
		if (constr instanceof CustomConstraint) { //client ignored if custom
			renderer.render("constraint", "[c"); //implies validated at server
			constrDone = true;
		} else if (constr instanceof ClientConstraint) {
			final ClientConstraint cc = (ClientConstraint) constr;
			render(renderer, "_0", getClientPackages(cc)); //name doesn't matter

			final Object code = getClientConstraintCode(cc);
			if (code != null) {
				if (code instanceof JavaScriptValue)
					renderer.render("z$al", code);
				else //must be string
					renderer.renderDirectly("constraint", code);
				constrDone = true;
			}
		}
		if (!constrDone && constr != null)
			renderer.render("constraint", "[s");

		Utils.renderCrawlableText(coerceToString(_value));

		//ZK-2677
		render(renderer, "errorboxSclass", getErrorboxSclass());
		render(renderer, "errorboxIconSclass", getErrorboxIconSclass());
	}

	private static HashMap<String, PropertyAccess> _properties = new HashMap<String, PropertyAccess>(12);

	static {
		_properties.put("name", new StringPropertyAccess() {
			public void setValue(Component cmp, String name) {
				((InputElement) cmp).setName(name);
			}

			public String getValue(Component cmp) {
				return ((InputElement) cmp).getName();
			}
		});
		_properties.put("rawValue", new ObjectPropertyAccess() {
			public void setValue(Component cmp, Object rawValue) {
				((InputElement) cmp).setRawValue(rawValue);
			}

			public Object getValue(Component cmp) {
				return ((InputElement) cmp).getRawValue();
			}
		});
		_properties.put("disabled", new BooleanPropertyAccess() {
			public void setValue(Component cmp, Boolean disabled) {
				((InputElement) cmp).setDisabled(disabled);
			}

			public Boolean getValue(Component cmp) {
				return ((InputElement) cmp).isDisabled();
			}
		});

		_properties.put("readonly", new BooleanPropertyAccess() {
			public void setValue(Component cmp, Boolean readonly) {
				((InputElement) cmp).setReadonly(readonly);
			}

			public Boolean getValue(Component cmp) {
				return ((InputElement) cmp).isReadonly();
			}
		});

		_properties.put("placeholder", new StringPropertyAccess() {
			public void setValue(Component cmp, String placeholder) {
				((InputElement) cmp).setPlaceholder(placeholder);
			}

			public String getValue(Component cmp) {
				return ((InputElement) cmp).getPlaceholder();
			}
		});

		_properties.put("inplace", new BooleanPropertyAccess() {
			public void setValue(Component cmp, Boolean inplace) {
				((InputElement) cmp).setInplace(inplace);
			}

			public Boolean getValue(Component cmp) {
				return ((InputElement) cmp).isInplace();
			}
		});

		_properties.put("instant", new BooleanPropertyAccess() {
			public void setValue(Component cmp, Boolean instant) {
				((InputElement) cmp).setInstant(instant);
			}

			public Boolean getValue(Component cmp) {
				return ((InputElement) cmp).isInstant();
			}
		});

		_properties.put("maxlength", new IntPropertyAccess() {
			public void setValue(Component cmp, Integer maxlength) {
				((InputElement) cmp).setMaxlength(maxlength);
			}

			public Integer getValue(Component cmp) {
				return ((InputElement) cmp).getMaxlength();
			}
		});

		_properties.put("cols", new IntPropertyAccess() {
			public void setValue(Component cmp, Integer cols) {
				((InputElement) cmp).setCols(cols);
			}

			public Integer getValue(Component cmp) {
				return ((InputElement) cmp).getCols();
			}
		});

		_properties.put("errorboxSclass", new StringPropertyAccess() {
			public void setValue(Component cmp, String errorboxSclass) {
				((InputElement) cmp).setErrorboxSclass(errorboxSclass);
			}

			public String getValue(Component cmp) {
				return ((InputElement) cmp).getErrorboxSclass();
			}
		});

		_properties.put("errorboxIconSclass", new StringPropertyAccess() {
			public void setValue(Component cmp, String errorboxIconSclass) {
				((InputElement) cmp).setErrorboxIconSclass(errorboxIconSclass);
			}

			public String getValue(Component cmp) {
				return ((InputElement) cmp).getErrorboxIconSclass();
			}
		});
	}

	public PropertyAccess getPropertyAccess(String prop) {
		PropertyAccess pa = _properties.get(prop);
		if (pa != null)
			return pa;
		return super.getPropertyAccess(prop);
	}

	public Object clone() {
		final InputElement clone = (InputElement) super.clone();
		if (_auxinf != null)
			clone._auxinf = (AuxInfo) _auxinf.clone();
		return clone;
	}

	private AuxInfo initAuxInfoForInputElement() {
		if (_auxinf == null)
			_auxinf = new AuxInfo();
		return _auxinf;
	}

	private static class AuxInfo implements java.io.Serializable, Cloneable {
		/** The error message. Not null if users entered a wrong data (and
		 * not correct it yet).
		 */
		private String errmsg;
		private String name;
		private int maxlength;
		/** Whether to send onChange as soon as possible */
		private boolean instant;
		private Constraint constr;
		/** Whether the validation is caused by {@link #isValid}. */
		private transient boolean checkOnly;
		private String errorboxSclass;
		private String errorboxIconSclass;

		public Object clone() {
			try {
				return super.clone();
			} catch (CloneNotSupportedException e) {
				throw new InternalError();
			}
		}
	}
}
