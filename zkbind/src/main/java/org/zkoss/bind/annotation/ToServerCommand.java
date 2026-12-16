/** ToServerCommand.java.

	Purpose:
		
	Description:
		
	History:
		2:04:36 PM May 20, 2015, Created by jumperchen

Copyright (C) 2015 Potix Corporation. All Rights Reserved.
 */
package org.zkoss.bind.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Lists the commands that client-side code may fire on the view model with
 * {@code zkbind.$(...).command()}, {@code globalCommand()} or {@code upload()}. The binder executes a
 * command sent from the client only if it is listed, or if it is a {@link MatchMedia} query, and
 * ignores the others; {@code "*"} lists every command.
 * <p>Example:
 * <pre><code>
 * &#64;ToServerCommand("toServer")
 * public class MessageVM {
 *     &#64;Command
 *     &#64;NotifyChange("message")
 *     public void toServer(&#64;BindingParam("foo") String foo) {
 *         message = foo;
 *     }
 * }
 * </code></pre>
 * <pre>{@code
 * zkbind.$('$win').command('toServer', {foo: 'Hello'});
 * }</pre>
 * <p>{@code '$win'} selects the component with ID {@code win}; the binder is that of the first
 * component, from it upward, that declares the view model.
 *
 * @author jumperchen
 * @since 8.0.0
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ToServerCommand {
	/**
	 * The names of the commands the client may fire, or {@code "*"} for every command.
	 * <p>Default: empty, which allows none.
	 * @return the command names
	 */
	String[] value() default {};
}
