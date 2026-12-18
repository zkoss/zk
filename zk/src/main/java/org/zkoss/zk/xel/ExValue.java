/* ExValue.java

	Purpose:
		
	Description:
		
	History:
		Fri Aug 31 10:19:38     2007, Created by tomyeh

Copyright (C) 2007 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.xel;

import org.zkoss.lang.Classes;
import org.zkoss.lang.Objects;
import org.zkoss.xel.Expression;
import org.zkoss.xel.Expressions;
import org.zkoss.xel.XelException;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Page;

/**
 * Used to represent a string value that might contain an expression.
 * It is serializable and the expression is parsed by demand: the first
 * {@link #getValue(Evaluator, Page)} (or the one with a component) parses it
 * with the given evaluator, and the parsed expression is cached and
 * discarded when the raw value changes (or the expected type changes, for a
 * real expression); a converted plain value is converted again when either
 * changes.
 * A value that doesn't contain <code>${</code> is not an expression and is
 * simply converted to the expected type.
 *
 * @author tomyeh
 * @since 3.0.0
 */
public class ExValue implements java.io.Serializable {
	private String _value;
	private Class _expected;
	/** Coerced value. Used only if _expr is DUMMY_EXPRESSION. */
	private transient Object _coercedVal = Objects.UNKNOWN;
	private transient Expression _expr;

	/** Constructor.
	 * @param value the value. It can be null.
	 * @param expectedType the expected type of the result after evaluation
	 * (never null)
	 * @throws IllegalArgumentException if expectedType is null
	 */
	public ExValue(String value, Class expectedType) {
		if (expectedType == null)
			throw new IllegalArgumentException();
		_value = value;
		_expected = expectedType;
	}

	/** Tests whether it is an expression.
	 * Note: it is a wild guess. In other words, it returns false
	 * only if 100% not an expression.
	 * @return false if the value is known not to be an expression
	 */
	public boolean isExpression() {
		return _expr == null ? _value != null && _value.indexOf("${") >= 0 : _expr != Expressions.DUMMY_EXPRESSION;
	}

	/** Returns the raw value.
	 * The raw value is the value passed to the constructor
	 * or {@link #setRawValue}.
	 * That is, it might contain EL expressions.
	 * @return the raw value, or null
	 */
	public final String getRawValue() {
		return _value;
	}

	/** Sets the raw value.
	 * The cached expression and the converted value are discarded if the value
	 * is different from the current one.
	 * @param value the value. It can be null.
	 * @see #getRawValue
	 */
	public void setRawValue(String value) {
		if (!Objects.equals(value, _value)) {
			_value = value;
			_expr = null;
			_coercedVal = Objects.UNKNOWN;
		}
	}

	/** Returns the expected type.
	 * @return the expected type (never null)
	 */
	public final Class getExpectedType() {
		return _expected;
	}

	/** Sets the expected type.
	 * @param expectedType the expected type (never null)
	 * @throws IllegalArgumentException if expectedType is null
	 * @see #getExpectedType
	 */
	public final void setExpectedType(Class expectedType) {
		if (expectedType == null)
			throw new IllegalArgumentException();

		if (_expected != expectedType) {
			_expected = expectedType;
			if (_expr != Expressions.DUMMY_EXPRESSION)
				_expr = null; //re-parse
			_coercedVal = Objects.UNKNOWN;
		}
	}

	/** Returns the value after evaluation.
	 * If the raw value is not an expression, it is converted to the expected
	 * type once and the result is reused.
	 * @param eval the evaluator to parse (if not parsed yet) and evaluate the
	 * expression
	 * @param page the page to evaluate the expression against, or null to ignore
	 * @return the result of the evaluation
	 * @throws XelException if failed to parse or evaluate the expression
	 * @throws ClassCastException if the raw value is not an expression and has
	 * no conversion to the expected type (a malformed number string makes the
	 * conversion throw NumberFormatException instead)
	 */
	public Object getValue(Evaluator eval, Page page) throws XelException {
		if (_expr == null)
			init(eval);
		return _expr == Expressions.DUMMY_EXPRESSION ? coerce() : eval.evaluate(page, _expr);
	}

	/** Returns the value after evaluation.
	 * If the raw value is not an expression, it is converted to the expected
	 * type once and the result is reused.
	 * @param eval the evaluator to parse (if not parsed yet) and evaluate the
	 * expression
	 * @param comp the component to evaluate the expression against, or null to
	 * ignore
	 * @return the result of the evaluation
	 * @throws XelException if failed to parse or evaluate the expression
	 * @throws ClassCastException if the raw value is not an expression and has
	 * no conversion to the expected type (a malformed number string makes the
	 * conversion throw NumberFormatException instead)
	 */
	public Object getValue(Evaluator eval, Component comp) throws XelException {
		if (_expr == null)
			init(eval);
		return _expr == Expressions.DUMMY_EXPRESSION ? coerce() : eval.evaluate(comp, _expr);
	}

	private Object coerce() {
		if (_coercedVal == Objects.UNKNOWN)
			_coercedVal = Classes.coerce(_expected, _value);
		return _coercedVal;
	}

	private void init(Evaluator eval) throws XelException {
		if (_value != null && _value.indexOf("${") >= 0) {
			_expr = eval.parseExpression(_value, _expected);
		} else {
			_expr = Expressions.DUMMY_EXPRESSION; //to denote not-an-expr
		}
	}

	private void readObject(java.io.ObjectInputStream s) throws java.io.IOException, ClassNotFoundException {
		s.defaultReadObject();
		_coercedVal = Objects.UNKNOWN;
	}

	public String toString() {
		return _value;
	}

	public int hashCode() {
		return Objects.hashCode(_value);
	}

	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o instanceof ExValue) {
			final ExValue val = (ExValue) o;
			return Objects.equals(val._value, _value) && Objects.equals(val._expected, _expected);
		}
		return false;
	}
}
