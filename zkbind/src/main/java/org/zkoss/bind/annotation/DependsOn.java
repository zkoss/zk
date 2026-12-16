/* DependsOn.java

	Purpose:
		
	Description:
		
	History:
		2011/12/15 Created by henrichen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Declares the properties that the value of a getter is computed from, so that a binding that loads
 * the getter's property is reloaded whenever one of them is notified as changed. Each value is the
 * name of a property of the bean that declares the getter.
 * <p>Example: editing either textbox saves its property and notifies its change, which also
 * reloads the label.
 * <pre>{@code
 * <textbox value="@bind(vm.firstname)"/>
 * <textbox value="@bind(vm.lastname)"/>
 * <label value="@load(vm.fullname)"/>
 * }</pre>
 * <pre><code>
 * &#64;DependsOn({"firstname", "lastname"})
 * public String getFullname() {
 *     return String.format("%s %s", firstname, lastname);
 * }
 * </code></pre>
 * @author henrichen
 * @since 6.0.0
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface DependsOn {
	/**
	 * The names of the properties the getter depends on.
	 * @return the property names
	 */
	String[] value();
}
