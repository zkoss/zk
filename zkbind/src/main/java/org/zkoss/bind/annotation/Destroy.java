/* Destroy.java

        Purpose:
                
        Description:
                
        History:
                Fri Mar 16 3:21 PM:13 CST 2018, Created by klyve

Copyright (C) 2018 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks the view model method that the binder calls when its view goes away: before the view
 * component, or one of its ancestors, is detached, or before the page or desktop that contains it is
 * destroyed. A method called on detach can still update components; one called because the page or
 * desktop is destroyed must not touch the UI.
 * <p>A class can carry at most one {@code @Destroy}, either on one method or on the class itself;
 * the binder throws a {@link org.zkoss.zk.ui.UiException} if it finds more.
 * <p><b>Inheritance:</b> the binder starts with the class of the view model and, as long as the
 * {@code @Destroy} found there has {@link #superclass()} set to {@code true}, continues with the
 * superclass; it stops at the first class with no {@code @Destroy} or with {@code superclass} set to
 * {@code false}. The methods found are called subclass first, so the superclass's method is called
 * last. A class that has no such method of its own can still have its superclass's called by
 * carrying {@code @Destroy(superclass = true)} on the class.
 * <p>Given {@code D extends C extends B extends A}, where A has {@code @Destroy}, B has none,
 * C has {@code @Destroy(superclass = true)} and D has {@code @Destroy}:
 * <ul>
 * <li>D as the view model: only D's method is called.</li>
 * <li>C as the view model: only C's method is called, since B has no {@code @Destroy}.</li>
 * <li>B as the view model: no method is called.</li>
 * <li>A as the view model: A's method.</li>
 * </ul>
 * <p>If a method found this way overrides the {@code @Destroy} method of a superclass that is also
 * found, the binder logs a warning; since Java dispatches both calls to the overriding method, that
 * method is called twice.
 * <p>Example:
 * <pre><code>
 * &#64;Destroy
 * public void cleanup() {
 *     // release what the view model holds
 * }
 * </code></pre>
 *
 * @author klyve
 * @since 8.5.2
 */

@Target ({ ElementType.METHOD, ElementType.TYPE })
@Retention (RetentionPolicy.RUNTIME)
public @interface Destroy {
	/**
	 * Whether the binder also calls the {@code @Destroy} method of the superclass, after this one.
	 * <p>Default: {@code false}.
	 * @return {@code true} to continue with the superclass
	 */
	boolean superclass() default false;
}
