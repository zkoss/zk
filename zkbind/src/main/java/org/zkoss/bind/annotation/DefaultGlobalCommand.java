/* DefaultGlobalCommand.java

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
 * Marks the public view model method that handles every global command that no
 * {@link GlobalCommand} method of the view model handles. A view model can have at most one
 * {@code @DefaultGlobalCommand} method; the binder throws a {@link org.zkoss.zk.ui.UiException} if it
 * finds more. The parameters can be bound like those of a {@code @GlobalCommand} method, and
 * {@code @ContextParam(ContextType.COMMAND_NAME)} gives the name of the global command.
 * <p>Example:
 * <pre><code>
 * &#64;DefaultGlobalCommand
 * public void unknownGlobalCommand(&#64;ContextParam(ContextType.COMMAND_NAME) String cmdName) {
 *     Clients.log(String.format("GlobalCommand [%s] unknown!", cmdName));
 * }
 * </code></pre>
 *
 * @see GlobalCommand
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
public @interface DefaultGlobalCommand {
}
