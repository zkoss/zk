/* GlobalCommand.java

	Purpose:
		
	Description:
		
	History:
		Jan 30, 2012 2:56:03 PM, Created by dennis chen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a public view model method as the handler of one or more global commands. A global command,
 * fired by {@code @global-command('name')} in ZUL or by
 * {@link org.zkoss.bind.BindUtils#postGlobalCommand(String, String, String, java.util.Map)}, goes to
 * every binder that subscribes to the same event queue (by default, every binder of the desktop), so
 * view models can communicate without referring to each other. Each view model with a handler for the
 * name runs it; one without ignores the command, or passes it to its {@link DefaultGlobalCommand}
 * method.
 * <p>The method handles the global commands named in {@link #value()}, or the one named after the
 * method if the value is empty; a name can be handled by only one method of a view model, otherwise
 * the binder throws a {@link org.zkoss.zk.ui.UiException}. The parameters can be bound with
 * {@link BindingParam} and the other parameter annotations listed below.
 * <p>Example: clicking the button runs both {@code clean()} and {@code command1()}.
 * <pre>{@code
 * <div viewModel="@id('outer') @init('com.example.GlobalCommandVM')">
 *     <div viewModel="@id('inner') @init('com.example.LocalCommandVM')">
 *         <button label="Do clean" onClick="@global-command('clean')"/>
 *     </div>
 * </div>
 * }</pre>
 * <pre><code>
 * public class GlobalCommandVM {
 *     &#64;GlobalCommand
 *     public void clean() { }
 * }
 *
 * public class LocalCommandVM {
 *     &#64;Command
 *     &#64;GlobalCommand("clean")
 *     public void command1() { }
 * }
 * </code></pre>
 *
 * @see BindingParam
 * @see ExecutionParam
 * @see ExecutionArgParam
 * @see HeaderParam
 * @see CookieParam
 * @see QueryParam
 * @see ScopeParam
 * @see ContextParam
 * @see Default
 * @author dennischen
 * @since 6.0.0
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface GlobalCommand {
	/**
	 * The names of the global commands this method handles.
	 * <p>Default: empty, which means the name of the method.
	 * @return the global command names
	 */
	String[] value() default {};
}
