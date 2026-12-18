/* DefaultCommand.java

	Purpose:
		
	Description:
		
	History:
		Oct 23, 2012 , Created by dennis

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks the public view model method that handles a command no other method of the view model
 * handles, for example to report unknown commands. For a command, the binder calls the
 * {@link Command} method of that name if there is one, else a public method named after the command
 * with as many parameters as the command has arguments, and the {@code @DefaultCommand} method only
 * if it finds neither. A view model can have at most one {@code @DefaultCommand} method; the binder
 * throws a {@link org.zkoss.zk.ui.UiException} if it finds more. The parameters can be bound like
 * those of a {@code @Command} method, and {@code @ContextParam(ContextType.COMMAND_NAME)} gives the
 * name of the command.
 * <p>Example:
 * <pre><code>
 * &#64;DefaultCommand
 * public void unknownCommand(&#64;ContextParam(ContextType.COMMAND_NAME) String cmdName) {
 *     Clients.log(String.format("Command [%s] unknown!", cmdName));
 * }
 * </code></pre>
 *
 * @see Command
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
 * @since 6.5.1
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface DefaultCommand {
}
