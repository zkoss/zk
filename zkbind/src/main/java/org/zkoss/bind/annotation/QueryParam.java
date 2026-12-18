/* QueryParam.java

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
 * Binds a parameter of a view model method to a parameter of the current request
 * ({@link org.zkoss.zk.ui.Execution#getParameter(String)}), such as one in the query string of the URL.
 * The binder converts the value to the type of the parameter; the parameter is {@code null} if there
 * is no such request parameter, unless a positional or name-matched binding argument, or {@link Default}, supplies a value;
 * a primitive parameter must have one, or the call fails.
 *
 * @see Init
 * @see Command
 * @author dennis
 * @since 6.0.0
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface QueryParam {
	/**
	 * The name of the request parameter. If empty, the name of the annotated parameter is used
	 * (since 9.5.0); the class must then be compiled with {@code -parameters} or {@code -g},
	 * otherwise the binder throws a {@link org.zkoss.zk.ui.UiException}.
	 * <p>Default: {@code ""}.
	 * @return the name of the request parameter, or {@code ""} to use the parameter name
	 */
	String value() default "";
}
