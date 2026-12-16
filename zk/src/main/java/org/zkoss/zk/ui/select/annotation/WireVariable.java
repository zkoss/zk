/* WireVariable.java

{{IS_NOTE
 Purpose:
  
 Description:
  
 History:
  Dec 13, 2011 4:42:38 PM , Created by simonpai
}}IS_NOTE

Copyright (C) 2011 Potix Corporation. All Rights Reserved.

{{IS_RIGHT
}}IS_RIGHT
*/
package org.zkoss.zk.ui.select.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.zkoss.zk.ui.select.SelectorComposer;

/**
 * Wires a variable into the annotated field or setter of a {@link SelectorComposer}: a
 * variable from the page's variable resolvers, from the resolvers that
 * {@link VariableResolver &#64;VariableResolver} lists, or an implicit object.
 *
 * <p>A field can have any visibility; a setter must be public and take one parameter.
 * Neither may be static. The name to resolve is {@link #value()}. If it is empty and the
 * member's type is exactly {@link org.zkoss.zk.ui.Execution},
 * {@link org.zkoss.zk.ui.Page}, {@link org.zkoss.zk.ui.Desktop},
 * {@link org.zkoss.zk.ui.Session}, {@link org.zkoss.zk.ui.WebApp} or
 * {@code org.slf4j.Logger}, the name is {@code execution}, {@code page}, {@code desktop},
 * {@code session}, {@code application} or {@code log} respectively; otherwise, it is the
 * field name or the setter's property name. The value is the first of these that is
 * assignable to the member's type: the first non-null value that the variable resolvers
 * of the page return ({@link org.zkoss.zk.ui.Page#addVariableResolver}), the value of each
 * {@code @VariableResolver} resolver in turn, and the implicit object. If nothing is
 * found, a field is left unchanged.
 *
 * <p>The variables are wired when the composer's {@link SelectorComposer#doBeforeCompose}
 * is called, before the applied component is created. A
 * {@link org.zkoss.zk.ui.HtmlMacroComponent} and the view model of
 * {@code org.zkoss.bind.BindComposer} wire their own {@code @WireVariable} members too.
 *
 * <p>For example:
 * <pre><code>
 * &#64;VariableResolver(MyComposer.MyResolver.class)
 * public class MyComposer extends SelectorComposer&lt;Component&gt; {
 *     &#64;WireVariable
 *     private Desktop desktop; // by type: the implicit object "desktop"
 *     &#64;WireVariable("desktopScope")
 *     private Map&lt;String, Object&gt; desktopScope; // by name: an implicit object
 *     &#64;WireVariable
 *     private String var; // by field name: "var", from MyResolver
 *
 *     public static class MyResolver implements org.zkoss.xel.VariableResolver {
 *         public Object resolveVariable(String name) {
 *             return "var".equals(name) ? "Resolver1" : null;
 *         }
 *     }
 * }
 * </code></pre>
 *
 * @see <a href="https://docs.zkoss.org/zk_dev_ref/mvc/wire_variables">Wire Variables</a>
 * @since 6.0.0
 * @author simonpai
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.FIELD, ElementType.METHOD })
public @interface WireVariable {

	/**
	 * The name of the variable to wire. If empty, the name is guessed from the member's
	 * type or name, as the class description explains.
	 * <p>Default: {@code ""}.
	 * @return the variable name, or an empty string to guess it
	 */
	String value() default "";

	/**
	 * Whether to wire the member again after the session is activated, for example, after
	 * the composer is deserialized in a clustering environment. Members of type
	 * {@link org.zkoss.zk.ui.Session} or {@link org.zkoss.zk.ui.WebApp} are always wired
	 * again.
	 * <p>Default: false.
	 * @return true to wire the member again after activation
	 */
	boolean rewireOnActivate() default false;

}
