/* AfterCompose.java

	Purpose:
		
	Description:
		
	History:
		Jun 20, 2012, Created by Ian YT Tsai(Zanyking)

Copyright (C) 2012 Potix Corporation. All Rights Reserved.

*/
package org.zkoss.bind.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks the view model method that the binder calls after the view component and its children
 * are composed and their bindings are created. Use it for work that needs the composed
 * components, such as wiring them or setting them up. The bindings are not loaded yet; the binder loads
 * them into the components after the method returns, so a value the method sets on a component with a
 * {@code @load} binding is overwritten.
 * <p>The method receives the binding arguments of the {@code @init} annotation of the view, like the
 * {@link Init} method does, through {@link BindingParam}; {@link ContextParam} and the other parameter
 * annotations listed below are supported as well.
 * <p>A class can carry at most one {@code @AfterCompose}, either on one method or on the class itself;
 * the binder throws a {@link org.zkoss.zk.ui.UiException} if it finds more.
 * <p><b>Inheritance:</b> the binder starts with the class of the view model and, as long as the
 * {@code @AfterCompose} found there has {@link #superclass()} set to {@code true}, continues with the
 * superclass; it stops at the first class with no {@code @AfterCompose} or with {@code superclass} set to
 * {@code false}. The methods found are called superclass first. A class that has no such method of its own
 * can still have its superclass's called by carrying {@code @AfterCompose(superclass = true)} on the class.
 * <p>Given {@code D extends C extends B extends A}, where A has
 * {@code @AfterCompose}, B has {@code @AfterCompose(superclass = true)}, C has none and D has
 * {@code @AfterCompose}:
 * <ul>
 * <li>D as the view model: only D's method is called.</li>
 * <li>C as the view model: no method is called.</li>
 * <li>B as the view model: A's method, then B's.</li>
 * <li>A as the view model: A's method.</li>
 * </ul>
 * <p>If a method found this way overrides the {@code @AfterCompose} method of a superclass that is also
 * found, the binder logs a warning; since Java dispatches both calls to the overriding method, that
 * method is called twice.
 * <p>Example: the view passes {@code label} to the view model, which wires a component and sets it.
 * <pre>{@code
 * <window viewModel="@id('vm') @init('com.example.HeaderVM', label='This is a label')">
 *     <label id="headerLb"/>
 * </window>
 * }</pre>
 * <pre><code>
 * public class HeaderVM {
 *     &#64;Wire
 *     private Label headerLb;
 *
 *     &#64;AfterCompose
 *     public void afterCompose(&#64;BindingParam("label") String label,
 *             &#64;ContextParam(ContextType.VIEW) Component view) {
 *         Selectors.wireComponents(view, this, false);
 *         headerLb.setValue(label);
 *     }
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
 *
 * @see Init
 *
 * @author Ian Y.T Tsai(zanyking)
 * @since 6.0.2
 */
@Target({ ElementType.METHOD, ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
public @interface AfterCompose {
	/**
	 * Whether the binder also calls the {@code @AfterCompose} method of the superclass, before this one.
	 * <p>Default: {@code false}.
	 * @return {@code true} to continue with the superclass
	 */
	boolean superclass() default false;
}
