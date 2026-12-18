/* Command.java

	Purpose:
		
	Description:
		
	History:
		2:12 PM 7/15/15, Created by jumperchen

Copyright (C) 2015 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zk.ui.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a public method of a composer as a command that client-side JavaScript can call
 * with {@code zkservice}. It applies to {@link org.zkoss.zk.ui.select.SelectorComposer},
 * {@link org.zkoss.zk.ui.util.GenericComposer} and their subclasses, which wire the
 * commands of the component they are applied to.
 *
 * <p>For example, a button calls a command of the composer applied to its window:
 * <pre>{@code
 * <window id="win" apply="com.foo.MyComposer">
 *     <button label="Click Me" xmlns:w="client"
 *         w:onClick="zkservice.$('$win').command('clientCommand', [{foo: 'Foo'}, {bar: 'Bar'}]);"/>
 * </window>
 * }</pre>
 * <pre><code>
 * public class MyComposer extends SelectorComposer&lt;Window&gt; {
 *     &#64;Command
 *     public void clientCommand(MyFoo foo, MyBar bar) {
 *         Clients.log(foo.getFoo() + " " + bar.getBar());
 *     }
 * }
 * </code></pre>
 *
 * <p>The method must not be static, and the client must pass as many arguments as the
 * method has parameters. Each argument is passed as decoded from JSON, unless the library
 * property {@code org.zkoss.zk.ui.jsonServiceParamConverter.class} names a
 * {@link org.zkoss.util.Converter} that converts it to the parameter's type. ZK EE sets
 * that property; the example above relies on it to create {@code MyFoo} and {@code MyBar}.
 * @author jumperchen
 * @since 8.0.0
 * @see org.zkoss.zk.ui.util.ConventionWires#wireServiceCommand(org.zkoss.zk.ui.Component, Object)
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Command {
	/**
	 * Additional names by which the client can call the command; the method name is
	 * always accepted.
	 * <p>Default: none.
	 * @return the additional command names, each accepted besides the method name
	 */
	String[] value() default {};
}
