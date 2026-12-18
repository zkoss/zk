/** NotifyCommand.java.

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
 * Makes the binder post commands when the value of an expression changes. Whenever the binder loads
 * the {@link #onChange()} expression, once when the view is loaded and again each time a change
 * notification reloads it, it posts each command of {@link #value()} with the value of the expression
 * as the only argument.
 * <p>Unlike other commands, a command posted this way needs no method in the view model, so it can
 * serve the client only: list it in {@link ToClientCommand} to pass the value to the client-side
 * callbacks registered with {@code zkbind.$(...).after()}.
 * <p>Example: each change of {@code message} is passed to the client.
 * <pre><code>
 * &#64;NotifyCommand(value = "toClient", onChange = "_vm_.message")
 * &#64;ToClientCommand("toClient")
 * public class MessageVM {
 *     private String message;
 *
 *     public String getMessage() { return message; }
 *
 *     // a command that sets message and notifies its change triggers "toClient"
 * }
 * </code></pre>
 * <pre>{@code
 * zkbind.$('$win').after('toClient', function (msg) {
 *     zk.log(msg);
 * });
 * }</pre>
 * <p>{@code '$win'} selects the component with ID {@code win}; the binder is that of the first
 * component, from it upward, that declares the view model.
 * @author jumperchen
 * @since 8.0.0
 * @see NotifyCommands
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface NotifyCommand {
	/**
	 * The names of the commands to post.
	 * <p>Default: empty, which posts nothing.
	 * @return the command names
	 */
	String[] value() default {};

	/**
	 * The expression whose value is watched, such as {@code "_vm_.message"}; {@code _vm_} stands for
	 * the ID of the view model, as given by {@code @id} in ZUL.
	 * <p>Default: {@code "null"}, an expression whose value never changes after the view is loaded.
	 * @return the expression
	 */
	String onChange() default "null"; // cannot put empty string here.
}
