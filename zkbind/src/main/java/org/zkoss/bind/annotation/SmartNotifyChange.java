/** SmartNotifyChange.java.

	Purpose:
		
	Description:
		
	History:
		5:05:31 PM Jan 7, 2015, Created by jumperchen

Copyright (C) 2015 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Like {@link NotifyChange}, lists the properties to notify after a command method returns, but
 * notifies only those whose value changed: the binder reads each listed property before the method
 * runs and, after it returns, notifies only those whose value is no longer equal to the one read
 * before. Bindings whose value stays the same are not reloaded. A command method is one the binder
 * calls for a command, a global command, a {@link MatchMedia} query or a {@link HistoryPopState}
 * event, such as a {@link Command}, {@link GlobalCommand} or {@link DefaultCommand} method; on an
 * {@link Init}, {@link AfterCompose} or {@link Destroy} method this annotation has no effect. On a
 * setter, the listed properties are always notified, in addition to the property of the setter.
 * <p>A method cannot carry both this annotation and {@link NotifyChangeDisabled}; the binder throws a
 * {@link org.zkoss.zk.ui.UiException} if it does.
 * <p>Example: clicking "reload" does not reload the include, while "reload2" does.
 * <pre>{@code
 * <include src="@load(vm.url)"/>
 * <button label="reload" onClick="@command('reload')"/>
 * <button label="reload2" onClick="@command('reload2')"/>
 * }</pre>
 * <pre><code>
 * &#64;Command
 * &#64;SmartNotifyChange("url")
 * public void reload() {
 * }
 *
 * &#64;Command
 * &#64;SmartNotifyChange("url")
 * public void reload2() {
 *     url = "./include.zul?" + System.currentTimeMillis();
 * }
 * </code></pre>
 * @author jumperchen
 * @since 8.0.0
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface SmartNotifyChange {
	/**
	 * The names of the properties to check and notify.
	 * <p>Default: empty; on a setter, the property of the setter is notified either way, and on a command nothing is.
	 * @return the property names
	 */
	String[] value() default {};
}
