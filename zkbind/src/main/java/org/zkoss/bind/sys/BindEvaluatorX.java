/* BindEvaluatorX.java

	Purpose:
		
	Description:
		
	History:
		Jul 29, 2011 9:11:31 AM, Created by henrichen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/

package org.zkoss.bind.sys;

import org.zkoss.bind.BindContext;
import org.zkoss.xel.ExpressionX;
import org.zkoss.xel.ValueReference;
import org.zkoss.xel.XelException;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.xel.Evaluator;

/**
 * An extension of {@link Evaluator} to have more control to handle Binding via EL.
 *
 * <p>With {@link BindEvaluatorX}, you are allow to parse a Method expression or set value into property
 * resolved by the provided expression.</p>
 * @author henrichen
 * @since 6.0.0
 */
public interface BindEvaluatorX extends Evaluator {
	/**
	 * Prepares the expressionX.
	 *
	 * @param ctx the bind context used to resolve the component and the binding
	 * of the expression, or null if none
	 * @param expression the expression to be prepared for being evaluated
	 * later.
	 * @param expectedType the expected type of the result of the evaluation
	 * @return the parsed expression
	 * @throws XelException if the expression cannot be parsed
	 */
	public ExpressionX parseExpressionX(BindContext ctx, String expression, Class<?> expectedType) throws XelException;

	/**
	 * Sets the specified value to the property resolved from the specified expression.
	 *
	 * @param ctx the scoped bind context of this operation 
	 * @param comp the scoped component context of this operation
	 * @param expression the expression that will resolve a property
	 * @param value the value to be set into the resolved property
	 * @throws XelException if the value cannot be set, e.g. the property is not
	 * found or is read-only
	 */
	public void setValue(BindContext ctx, Component comp, ExpressionX expression, Object value) throws XelException;

	/**
	 * Returns the value of the specified expression.
	 *
	 * @param ctx the scoped bind context of this operation
	 * @param comp the scoped component context of this operation
	 * @param expression the expression to evaluate
	 * @return the value of the expression
	 * @throws XelException if the evaluation fails
	 */
	public Object getValue(BindContext ctx, Component comp, ExpressionX expression) throws XelException;

	/**
	 * Returns the result type of the specified expression.
	 *
	 * @param ctx BindContext
	 * @param comp evaluation context
	 * @param expression the expression that will resolve a property
	 * @return the result type of the expression
	 * @throws XelException if the type cannot be resolved
	 */
	public Class<?> getType(BindContext ctx, Component comp, ExpressionX expression) throws XelException;

	/**
	 * Returns the result reference of the specified expression.
	 *
	 * @param ctx BindContext
	 * @param comp evaluation context
	 * @param expression the expression that will resolve a property
	 * @return the reference to the base object and property that the expression
	 * resolves to; null if it does not resolve to a property, e.g. a simple
	 * expression such as {@code ${vm}}
	 * @throws XelException if the reference cannot be resolved
	 */
	public ValueReference getValueReference(BindContext ctx, Component comp, ExpressionX expression)
			throws XelException;

	/**
	 * Returns whether the specified expression is a read only expression.
	 * @param ctx BindContext
	 * @param comp evaluation context
	 * @param expression the expression that will resolve a property
	 * @return whether the specified expression is a read only expression.
	 * @throws XelException if the evaluation fails
	 */
	public boolean isReadOnly(BindContext ctx, Component comp, ExpressionX expression) throws XelException;
}
