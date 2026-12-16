/** ImmutableElements.java.

	Purpose:
		
	Description:
		
	History:
		9:45:00 AM Apr 30, 2015, Created by jumperchen

Copyright (C) 2015 Potix Corporation. All Rights Reserved.
*/
package org.zkoss.bind.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.zkoss.bind.proxy.FormProxyObject;

/**
 * Marks a getter returning a collection or map, so that form binding wraps the returned collection or
 * map in a proxy but not its elements. The collection itself is a {@link FormProxyObject}, so adding
 * or removing elements stays in the form until it is saved, while the elements are used as they are.
 * Without this annotation each element is wrapped in a proxy as well, unless it is immutable.
 *
 * @author jumperchen
 * @since 8.0.0
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Inherited
public @interface ImmutableElements {

}
