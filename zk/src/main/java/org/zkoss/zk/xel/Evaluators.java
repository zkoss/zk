/* Evaluators.java

	Purpose:
		
	Description:
		
	History:
		Mon Aug 25 14:06:17     2008, Created by tomyeh

Copyright (C) 2008 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
	This program is distributed under LGPL Version 2.1 in the hope that
	it will be useful, but WITHOUT ANY WARRANTY.
}}IS_RIGHT
*/
package org.zkoss.zk.xel;

import org.zkoss.lang.Classes;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.Page;

/**
 * Utilities of evaluation.
 *
 * @author tomyeh
 * @since 3.5.0
 */
public class Evaluators {
	/** Evaluates the specified expression (which might or might not
	 * contain ${).
	 * If the expression doesn't contain <code>${</code>, it is not parsed
	 * and is simply converted to the expected class.
	 *
	 * @param eval the evaluator to parse and evaluate the expression
	 * @param comp the component to represent the self variable
	 * @param expr the expression, or null
	 * @param expectedClass the expected class of the result
	 * @return the result of the evaluation, or the coerced expr if it is not
	 * an expression
	 * @throws org.zkoss.xel.XelException if failed to parse or evaluate
	 * the expression
	 * @throws ClassCastException if expr is not an expression and has no
	 * conversion to expectedClass (a malformed number string makes the
	 * conversion throw NumberFormatException instead)
	 */
	public static Object evaluate(Evaluator eval, Component comp, String expr, Class<?> expectedClass) {
		if (expr != null && expr.indexOf("${") >= 0) {
			return eval.evaluate(comp, eval.parseExpression(expr, expectedClass));
		} else {
			return Classes.coerce(expectedClass, expr);
		}
	}

	/** Evaluates the specified expression (which might or might not
	 * contain ${).
	 * If the expression doesn't contain <code>${</code>, it is not parsed
	 * and is simply converted to the expected class.
	 *
	 * @param eval the evaluator to parse and evaluate the expression
	 * @param page the page to represent the self variable
	 * @param expr the expression, or null
	 * @param expectedClass the expected class of the result
	 * @return the result of the evaluation, or the coerced expr if it is not
	 * an expression
	 * @throws org.zkoss.xel.XelException if failed to parse or evaluate
	 * the expression
	 * @throws ClassCastException if expr is not an expression and has no
	 * conversion to expectedClass (a malformed number string makes the
	 * conversion throw NumberFormatException instead)
	 */
	public static Object evaluate(Evaluator eval, Page page, String expr, Class<?> expectedClass) {
		if (expr != null && expr.indexOf("${") >= 0) {
			return eval.evaluate(page, eval.parseExpression(expr, expectedClass));
		} else {
			return Classes.coerce(expectedClass, expr);
		}
	}
}
