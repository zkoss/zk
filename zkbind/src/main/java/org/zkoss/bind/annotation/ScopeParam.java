/* ScopeParam.java

	Purpose:
		
	Description:
		
	History:
		2011/12/16 Created by Dennis Chen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Binds a parameter of a view model method to an attribute looked up by name in the scopes of
 * {@link #scopes()}. With the default {@link Scope#AUTO}, the binder searches the execution, the
 * component and its ancestors, the page, the desktop, the session and the web application in turn;
 * with explicit scopes, it searches them in the given order. The first value found is converted to the
 * type of the parameter; the parameter is {@code null} if none is found,
 * unless a positional or name-matched binding argument, or {@link Default}, supplies a value;
 * a primitive parameter must have one, or the call fails.
 * <p>Example:
 * <pre><code>
 * &#64;Command
 * public void cmd(&#64;ScopeParam("sessionScopeVar") String fromAnyScope,
 *         &#64;ScopeParam(value = "applicationScopeVar", scopes = Scope.APPLICATION) String fromApp) {
 * }
 * </code></pre>
 *
 * @see Init
 * @see Command
 * @see Scope
 * @author dennis
 * @since 6.0.0
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface ScopeParam {
	/**
	 * The name of the attribute. If empty, the name of the annotated parameter is used
	 * (since 9.5.0); the class must then be compiled with {@code -parameters} or {@code -g},
	 * otherwise the binder throws a {@link org.zkoss.zk.ui.UiException}.
	 * <p>Default: {@code ""}.
	 * @return the name of the attribute, or {@code ""} to use the parameter name
	 */
	String value() default "";

	/**
	 * The scopes to search, in order. {@link Scope#AUTO} cannot be combined with other scopes; the
	 * binder throws a {@link org.zkoss.zk.ui.UiException} if it is.
	 * <p>Default: {@link Scope#AUTO}.
	 * @return the scopes
	 */
	Scope[] scopes() default { Scope.AUTO };
}
