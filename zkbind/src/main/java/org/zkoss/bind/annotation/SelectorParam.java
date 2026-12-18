/* SelectorParam.java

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
import java.util.Collection;

import org.zkoss.zk.ui.select.Selectors;

/**
 * Binds a parameter of a view model method to the components that a selector finds from the view
 * component of the binder, with {@link Selectors#find(org.zkoss.zk.ui.Component, String)}. If the
 * parameter type is a {@link Collection}, it receives all the components found; otherwise it receives
 * the first one, or {@code null} if none is found.
 * <p>Example:
 * <pre><code>
 * &#64;AfterCompose
 * public void init(&#64;SelectorParam("#title") Label title,
 *         &#64;SelectorParam("label") List&lt;Label&gt; labels) {
 * }
 * </code></pre>
 *
 * @see AfterCompose
 * @see Init
 * @see Command
 * @see Selectors#find(org.zkoss.zk.ui.Component, String)
 * @author dennis
 * @since 6.0.0
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface SelectorParam {
	/**
	 * The selector that finds the components. If empty, the name of the annotated parameter is used as
	 * the selector (since 9.5.0), such as {@code div} for a parameter named {@code div}; the class must
	 * then be compiled with {@code -parameters} or {@code -g}, otherwise the binder throws a
	 * {@link org.zkoss.zk.ui.UiException}.
	 * <p>Default: {@code ""}.
	 * @return the selector, or {@code ""} to use the parameter name
	 */
	String value() default "";
}
