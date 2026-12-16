/** ToClientCommand.java.

	Purpose:
		
	Description:
		
	History:
		3:54:38 PM Mar 17, 2015, Created by jumperchen

Copyright (C) 2015 Potix Corporation. All Rights Reserved.
 */
package org.zkoss.bind.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Lists the commands of the view model whose execution the binder reports to the client. After the
 * server executes a listed command, the client-side callbacks registered for it with
 * {@code zkbind.$(...).after(command, callback)} are called with the arguments of the command
 * converted to JSON; a command with a single argument passes that argument alone. {@code "*"} lists
 * every command.
 * <p>Example:
 * <pre><code>
 * &#64;ToClientCommand("toClient")
 * public class MessageVM { }
 * </code></pre>
 * <pre>{@code
 * zkbind.$('$win').after('toClient', function (msg) {
 *     zk.log(msg);
 * });
 * }</pre>
 * <p>{@code '$win'} selects the component with ID {@code win}; the binder is that of the first
 * component, from it upward, that declares the view model.
 *
 * @author jumperchen
 * @since 8.0.0
 * @see NotifyCommand
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ToClientCommand {
	/**
	 * The names of the commands to report, or {@code "*"} for every command.
	 * <p>Default: empty, which reports none.
	 * @return the command names
	 */
	String[] value() default {};
}
