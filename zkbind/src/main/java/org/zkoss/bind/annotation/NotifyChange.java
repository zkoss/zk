/* NotifyChange.java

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
 * Lists the properties whose bindings the binder reloads after the annotated method is called.
 * <ul>
 * <li>On a command method, such as a {@link Command} or {@link GlobalCommand} method: the listed
 * properties of the view model are notified after the command returns.</li>
 * <li>On a setter: when a binding saves a property through its setter, the binder notifies that
 * property by default. {@code @NotifyChange} with a value replaces this default with the listed
 * properties, so list the property itself to keep it notified; {@link NotifyChangeDisabled} turns the
 * default off.</li>
 * </ul>
 * <p>Besides property names, {@code "*"} notifies every property of the bean and {@code "."} the bean
 * itself. A method cannot carry both {@code @NotifyChange} and {@link NotifyChangeDisabled}; the binder
 * throws a {@link org.zkoss.zk.ui.UiException} if it does.
 * <p>Example:
 * <pre>{@code
 * <textbox value="@load(vm.name)"/>
 * <textbox value="@load(vm.city)"/>
 * <button label="Reset" onClick="@command('reset')"/>
 * }</pre>
 * <pre><code>
 * &#64;Command
 * &#64;NotifyChange({"name", "city"})
 * public void reset() {
 *     name = "";
 *     city = "";
 * }
 *
 * &#64;NotifyChange({"lastname", "fullname"}) // a setter that also reloads getFullname()
 * public void setLastname(String lastname) {
 *     this.lastname = lastname;
 * }
 * </code></pre>
 *
 * @author henrichen
 * @see NotifyChangeDisabled
 * @see SmartNotifyChange
 * @since 6.0.0
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface NotifyChange {
	/**
	 * The names of the properties to notify, {@code "*"} for every property of the bean or {@code "."}
	 * for the bean itself.
	 * <p>Default: empty, which notifies the property of a setter and nothing for a command.
	 * @return the property names
	 */
	String[] value() default {};
}
