/* ExecutionArgParam.java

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
 * Binds a parameter of a view model method to an entry of the arguments of the current execution
 * ({@link org.zkoss.zk.ui.Execution#getArg()}), such as the map passed to
 * {@link org.zkoss.zk.ui.Executions#createComponents(String, org.zkoss.zk.ui.Component, java.util.Map)}.
 * The binder converts the value to the type of the parameter; the parameter is {@code null} if there
 * is no such entry, unless a positional or name-matched binding argument, or {@link Default}, supplies a value;
 * a primitive parameter must have one, or the call fails.
 *
 * @see Init
 * @see Command
 * @author dennis
 * @since 6.0.0
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface ExecutionArgParam {
	/**
	 * The name of the argument. If empty, the name of the annotated parameter is used
	 * (since 9.5.0); the class must then be compiled with {@code -parameters} or {@code -g},
	 * otherwise the binder throws a {@link org.zkoss.zk.ui.UiException}.
	 * <p>Default: {@code ""}.
	 * @return the name of the argument, or {@code ""} to use the parameter name
	 */
	String value() default "";
}
