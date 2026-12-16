/* Command.java

	Purpose:
		
	Description:
		
	History:
		Jul 5, 2011 2:56:03 PM, Created by henrichen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a public view model method as the handler of one or more commands, which an event binding
 * such as {@code onClick="@command('save')"} or client-side {@code zkbind} code fires when {@link ToServerCommand} lists the command.
 * <p>The method handles the commands named in {@link #value()}, or the command named after the method
 * if the value is empty. A command name can be handled by only one method of a view model; the binder
 * throws a {@link org.zkoss.zk.ui.UiException} if it finds a duplicate. A command that no
 * {@code @Command} method handles goes to a public method named after the command with as many
 * parameters as the command has arguments, if there is one, and otherwise to the
 * {@link DefaultCommand} method; if there is none either, the binder normally throws a
 * {@link org.zkoss.zk.ui.UiException}.
 * <p>The parameters of the method can be bound with {@link BindingParam} and the other parameter
 * annotations listed below; {@link Default} supplies a value for an argument that is {@code null}.
 * Add {@link NotifyChange} or {@link SmartNotifyChange} to reload the properties the command changes.
 * <p>Example:
 * <pre>{@code
 * <div viewModel="@id('vm') @init('com.example.CommandVM')">
 *     <button label="command 1" onClick="@command('command1')"/>
 *     <button label="command 2" onClick="@command('command2')"/>
 *     <button label="command 3" onClick="@command('command3')"/>
 * </div>
 * }</pre>
 * <pre><code>
 * public class CommandVM {
 *     &#64;Command // handles "command1"
 *     public void command1() { }
 *
 *     &#64;Command("command2")
 *     public void commandTwo() { }
 *
 *     &#64;Command({"command3", "command4"})
 *     public void command3And4(&#64;ContextParam(ContextType.TRIGGER_EVENT) MouseEvent event) { }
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
 * @see ToServerCommand
 * @author henrichen
 * @author dennischen
 * @since 6.0.0
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Command {
	/**
	 * The names of the commands this method handles.
	 * <p>Default: empty, which means the name of the method.
	 * @return the command names
	 */
	String[] value() default {};
}
