/* Init.java

	Purpose:
		
	Description:
		
	History:
		2011/11/30 Created by Dennis Chen

Copyright (C) 2011 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks the view model method that the binder calls to initialize the view model, when the binder
 * is created and before the children of the view component are composed; those components are not
 * available yet, so use {@link AfterCompose} for work that needs them.
 * <p>The method receives the binding arguments of the {@code @init} annotation of the view through
 * {@link BindingParam}; {@link ContextParam} and the other parameter annotations listed below are
 * supported as well.
 * <p>A class can carry at most one {@code @Init}, either on one method or on the class itself;
 * the binder throws a {@link org.zkoss.zk.ui.UiException} if it finds more.
 * <p><b>Inheritance:</b> the binder starts with the class of the view model and, as long as the
 * {@code @Init} found there has {@link #superclass()} set to {@code true}, continues with the
 * superclass; it stops at the first class with no {@code @Init} or with {@code superclass} set to
 * {@code false}. The methods found are called superclass first. A class that has no such method of its own
 * can still have its superclass's called by carrying {@code @Init(superclass = true)} on the class.
 * <p>Given {@code D extends C extends B extends A}, where A has {@code @Init},
 * B has {@code @Init(superclass = true)}, C has none and D has {@code @Init}:
 * <ul>
 * <li>D as the view model: only D's method is called.</li>
 * <li>C as the view model: no method is called.</li>
 * <li>B as the view model: A's method, then B's.</li>
 * <li>A as the view model: A's method.</li>
 * </ul>
 * <p>If a method found this way overrides the {@code @Init} method of a superclass that is also
 * found, the binder logs a warning; since Java dispatches both calls to the overriding method, that
 * method is called twice.
 * <p>Example:
 * <pre>{@code
 * <window viewModel="@id('vm') @init('com.example.InitParamVM', val='foo')">
 *     <label value="@load(vm.value)"/>
 * </window>
 * }</pre>
 * <pre><code>
 * public class InitParamVM {
 *     private String value;
 *
 *     &#64;Init
 *     public void init(&#64;BindingParam("val") String value) {
 *         this.value = value;
 *     }
 *
 *     public String getValue() {
 *         return value;
 *     }
 * }
 * </code></pre>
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
 * @see AfterCompose
 *
 * @author dennis
 * @since 6.0.0
 */
@Target({ ElementType.METHOD, ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
public @interface Init {
	/**
	 * Whether the binder also calls the {@code @Init} method of the superclass, before this one.
	 * <p>Default: {@code false}.
	 * @return {@code true} to continue with the superclass
	 */
	boolean superclass() default false;
}
