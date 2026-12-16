/* Immutable.java

	Purpose:
		
	Description:
		
	History:
		Jan 7, 2012 12:22:59 AM, Created by henrichen

Copyright (C) 2012 Potix Corporation. All Rights Reserved.
*/

package org.zkoss.bind.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a class whose instances the binder treats as immutable values, like strings and numbers,
 * or a getter of a form bean whose returned value form binding does not wrap in a proxy. Use it for
 * objects that are not changed after creation.
 * <ul>
 * <li>On a class (subclasses inherit it): the binder does not track instances, or the objects reached
 * through their properties, by identity. A change notification posted on such an object, such as
 * {@code BindUtils.postNotifyChange(item, ".")}, therefore reloads no binding that reaches it through
 * the instance; notify the property that holds the instance instead. Form binding uses an instance as
 * it is, not wrapped in a proxy, when it reaches it through a property of a form bean or as an element
 * of a collection held there; an instance bound as the bean of a form itself is still wrapped.</li>
 * <li>On a getter of a bean edited through form binding: the returned value is used as it is, not
 * wrapped in a proxy.</li>
 * </ul>
 * @author henrichen
 * @author dennis
 * @since 6.0.0
 */
@Target(value = { ElementType.TYPE, ElementType.METHOD })
@Retention(RetentionPolicy.RUNTIME)
@Inherited
public @interface Immutable {
}
