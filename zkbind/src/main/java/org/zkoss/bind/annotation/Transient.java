/** Transient.java.

	Purpose:
		
	Description:
		
	History:
		12:31:04 PM May 18, 2015, Created by jumperchen

Copyright (C) 2015 Potix Corporation. All Rights Reserved.
 */
package org.zkoss.bind.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a method that the binder's proxies leave out of their own handling.
 * <ul>
 * <li>Form binding edits a proxy of the bean, which intercepts its getters and setters to keep the
 * edited values until the form is saved. A {@code @Transient} method, and the setter of a
 * {@code @Transient} getter, are not intercepted and run as declared on the proxy object instead: a
 * value they set is neither kept as a form change nor saved to the bean, and a field they read or
 * write directly is the proxy's own, not the original bean's.</li>
 * <li>With {@link AutoNotifyChange}, the view model proxy passes a {@code @Transient} method straight
 * to the original object, so the setters it calls post no automatic notification.</li>
 * </ul>
 *
 * @author jumperchen
 * @since 8.0.0
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Inherited
public @interface Transient {
}
