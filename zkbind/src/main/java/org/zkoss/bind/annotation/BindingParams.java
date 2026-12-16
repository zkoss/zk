/* BindingParams.java

	Purpose:
		
	Description:
		
	History:
		Fri Mar 09 11:46:49 CST 2020, Created by rudyhuang

Copyright (C) 2020 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Binds a parameter of a view model method to a new bean filled from the binding arguments.
 * The binder creates the bean with the no-argument constructor of the parameter type and, for each
 * bean property whose name matches a binding argument, calls its setter with the argument converted to
 * the property type; properties with no matching argument keep their initial values.
 * <p>Example:
 * <pre>{@code
 * <button label="Greeting" onClick="@command('greeting-bean', firstName='John', lastName='Smith', age=47)"/>
 * }</pre>
 * <pre><code>
 * public class Person {
 *     private String firstName;
 *     private String lastName;
 *     private int age;
 *     // getters and setters omitted
 * }
 *
 * public class GreetingVM {
 *     &#64;Command("greeting-bean")
 *     public void greetingBean(&#64;BindingParams Person person) {
 *         Clients.log(String.format("Greetings, %s %s!", person.getFirstName(), person.getLastName()));
 *     }
 * }
 * </code></pre>
 *
 * @see Init
 * @see Command
 * @see BindingParam
 * @author rudyhuang
 * @since 9.5.0
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface BindingParams {
}
