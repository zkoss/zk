/* BindingParam.java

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
 * Binds a parameter of a view model method to a binding argument: a named argument of the
 * {@code @command}, {@code @global-command} or {@code @init} annotation in ZUL, or of
 * {@link org.zkoss.bind.BindUtils#postGlobalCommand(String, String, String, java.util.Map)}.
 * The binder converts the argument to the type of the parameter; if the argument is missing or
 * {@code null}, the parameter is {@code null} unless a positional or name-matched binding argument, or {@link Default}, supplies a value;
 * a primitive parameter must have one, or the call fails.
 * <p>Example:
 * <pre>{@code
 * <button label="Greeting" onClick="@command('greeting', firstName='John', lastName='Smith')"/>
 * }</pre>
 * <pre><code>
 * &#64;Command
 * public void greeting(&#64;BindingParam("firstName") String firstName,
 *         &#64;BindingParam("lastName") String lastName) {
 *     Clients.log(String.format("Greetings, %s %s!", firstName, lastName));
 * }
 * </code></pre>
 *
 * @see Init
 * @see Command
 * @see BindingParams
 * @author dennis
 * @since 6.0.0
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface BindingParam {
	/**
	 * The name of the binding argument. If empty, the name of the annotated parameter is used
	 * (since 9.5.0); the class must then be compiled with {@code -parameters} or {@code -g},
	 * otherwise the binder throws a {@link org.zkoss.zk.ui.UiException}.
	 * <p>Default: {@code ""}.
	 * @return the name of the binding argument, or {@code ""} to use the parameter name
	 */
	String value() default "";
}
