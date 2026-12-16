/* Default.java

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
 * Supplies a default value for a parameter of a view model method. When the parameter resolves to
 * {@code null}, for example because the binding argument named by its {@link BindingParam} is missing,
 * the binder converts {@link #value()} to the type of the parameter and passes it instead.
 * A positional command argument at the same index, or a binding argument named like the Java parameter
 * (only when the class is compiled with parameter names, {@code -parameters} or {@code -g}), still replaces it.
 * <p>Example: {@code test2} is {@code "test2"} when the request has no {@code x-non-exist} header.
 * <pre><code>
 * &#64;Init
 * public void init(&#64;HeaderParam("x-non-exist") &#64;Default("test2") String test2) {
 * }
 * </code></pre>
 *
 * @see Init
 * @see Command
 * @author dennis
 * @since 6.0.0
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface Default {
	/**
	 * The default value, written as a string and converted to the type of the parameter, such as
	 * {@code "10"} for an {@code int} parameter.
	 * @return the default value
	 */
	String value();
}
