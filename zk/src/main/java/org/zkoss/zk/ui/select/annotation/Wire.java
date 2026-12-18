/* Wire.java

		Purpose:
				
		Description:
				
		History:
				Tue Oct 04 11:19:39 CST 2011, Created by simonpai

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.zk.ui.select.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.zkoss.zk.ui.select.SelectorComposer;

/**
 * Wires the components that a selector matches into the annotated field or setter of a
 * {@link SelectorComposer}.
 *
 * <p>A field can have any visibility; a setter must be public and take one parameter.
 * Neither may be static. A member whose type is an array or a {@link java.util.Collection}
 * receives every matched component of its element type; any other member receives the
 * first matched component of its type, and such a field is set to null if none matches.
 * Without a selector, a field receives the fellow whose ID equals the field name.
 *
 * <p>The components are wired when the composer's {@link SelectorComposer#doAfterCompose}
 * is called, so they can be used after {@code super.doAfterCompose(comp)} returns. Just
 * before the applied component processes {@code onCreate}, the setters, and the fields
 * that are still null or hold an empty collection, are wired again. A
 * {@link org.zkoss.zk.ui.HtmlMacroComponent} also wires its own {@code @Wire} members.
 *
 * <p>For example, a window holds a spinner and a button:
 * <pre>{@code
 * <window id="win" apply="com.foo.MyComposer">
 *     <spinner id="colspan" value="1" constraint="no empty,min 1 max 12"/>
 *     <button id="add" label="Add child"/>
 * </window>
 * }</pre>
 * <p>The composer wires them by selectors:
 * <pre><code>
 * public class MyComposer extends SelectorComposer&lt;Window&gt; {
 *     &#64;Wire("#win")
 *     private Window win;
 *     &#64;Wire("#colspan")
 *     private Spinner colspan;
 *     &#64;Wire("#add")
 *     private Button add;
 * }
 * </code></pre>
 * <p>See {@link SelectorComposer} for the selector syntax.
 *
 * @see <a href="https://docs.zkoss.org/zk_dev_ref/mvc/wire_components">Wire Components</a>
 * @since 6.0.0
 * @author simonpai
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.FIELD, ElementType.METHOD })
public @interface Wire {

	/**
	 * The selector of the components to wire, matched among the applied component and its
	 * descendants. If empty, a field receives the fellow whose ID equals the field name.
	 * <p>Default: {@code ""}.
	 * @return the selector, or an empty string if none
	 */
	String value() default "";

	/**
	 * Whether to wire the member again after the session is activated, for example, after
	 * the composer is deserialized in a clustering environment.
	 * <p>Default: false.
	 * @return true to wire the member again after activation
	 */
	boolean rewireOnActivate() default false;

}
