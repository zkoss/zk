/* ContextParam.java

	Purpose:
		
	Description:
		
	History:
		2011/12/15 Created by Dennis Chen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Binds a parameter of a view model method to a context object of the binder, such as the event that
 * fired the command, the binder or the current execution, chosen by {@link #value()}. See
 * {@link ContextType} for each object and its type; the binder converts the object to the type of the
 * parameter.
 * <p>Example:
 * <pre><code>
 * &#64;Init
 * public void init(&#64;ContextParam(ContextType.EXECUTION) Execution execution) {
 *     execution.setAttribute("test", "test");
 * }
 *
 * &#64;Command
 * public void command5(&#64;ContextParam(ContextType.TRIGGER_EVENT) MouseEvent event) {
 *     Clients.log("command5: " + event);
 * }
 * </code></pre>
 *
 * @see Command
 * @see Default
 * @author dennis
 * @since 6.0.0
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface ContextParam {
	/**
	 * The context object to pass.
	 * @return the type of the context object
	 */
	ContextType value();
}
